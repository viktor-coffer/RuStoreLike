@file:SuppressLint("RequestInstallPackagesPolicy")

package com.viktor.rustorelike.data.installation

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import com.viktor.rustorelike.domain.models.InstallState
import com.viktor.rustorelike.domain.repositories.InstallRepository
import com.viktor.rustorelike.utils.ApplicationScope
import com.viktor.rustorelike.utils.IoDispatcher
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

@Singleton
class InstallRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    @ApplicationScope private val appScope: CoroutineScope,
) : InstallRepository, InstallStatusCallback, UninstallStatusCallback {

    private val packageInstaller: PackageInstaller =
        context.packageManager.packageInstaller

    /** packageName → поток состояний */
    private val stateFlows = ConcurrentHashMap<String, MutableSharedFlow<InstallState>>()

    /** sessionId → packageName (для разрешения install-колбэков) */
    private val sessionToPackage = ConcurrentHashMap<Int, String>()

    /** packageName → sessionId (для cancel) */
    private val packageToSession = ConcurrentHashMap<String, Int>()

    /** packageName → активный Job записи (для cancel) */
    private val writeJobs = ConcurrentHashMap<String, Job>()

    // ── Public API ──────────────────────────────────────────────────────────

    override fun observeInstall(packageName: String): Flow<InstallState> =
        getOrCreateFlow(packageName)

    override suspend fun install(packageName: String, apkPath: Path) {
        val flow = getOrCreateFlow(packageName)

        if (flow.replayCache.lastOrNull().isActive()) return

        val params =
            PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
                setAppPackageName(packageName)
                setInstallReason(PackageManager.INSTALL_REASON_USER)
            }

        val sessionId = try {
            withContext(ioDispatcher) { packageInstaller.createSession(params) }
        } catch (e: Exception) {
            flow.emit(InstallState.Failure(e.message ?: "Failed to create session", -1))
            return
        }

        sessionToPackage[sessionId] = packageName
        packageToSession[packageName] = sessionId

        val job = appScope.launch(ioDispatcher) {
            val session = try {
                packageInstaller.openSession(sessionId)
            } catch (e: Exception) {
                flow.emit(InstallState.Failure(e.message ?: "Failed to open session", -1))
                scheduleCleanup(packageName, sessionId, flow)
                return@launch
            }

            try {
                writeApk(session, apkPath, flow)
                flow.emit(InstallState.Committing)
                session.commit(buildInstallStatusPendingIntent(sessionId).intentSender)
            } catch (e: CancellationException) {
                runCatching { session.abandon() }
                flow.emit(InstallState.Cancelled)
                scheduleCleanup(packageName, sessionId, flow)
                throw e  // корректное завершение Job
            } catch (e: Exception) {
                runCatching { session.abandon() }
                flow.emit(InstallState.Failure(e.message ?: "Write failed", -1))
                scheduleCleanup(packageName, sessionId, flow)
            } finally {
                runCatching { session.close() }  // no-op после commit/abandon, но явно безопаснее
            }
        }

        writeJobs[packageName] = job
    }

    override fun cancel(packageName: String) {
        // Отменяем Job фазы записи — CancellationException обработается внутри launch
        writeJobs.remove(packageName)?.cancel()
    }

    override suspend fun uninstall(packageName: String) {
        val flow = getOrCreateFlow(packageName)
        flow.emit(InstallState.Uninstalling)

        val intent = Intent(context, UninstallStatusReceiver::class.java).apply {
            action = UninstallStatusReceiver.ACTION
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            packageName.hashCode(), // уникальный requestCode на пакет
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
            // MUTABLE обязателен: система докладывает EXTRA_INTENT при STATUS_PENDING_USER_ACTION
        )

        try {
            withContext(ioDispatcher) {
                packageInstaller.uninstall(packageName, pendingIntent.intentSender)
            }
        } catch (e: Exception) {
            flow.emit(InstallState.Failure(e.message ?: "Failed to start uninstall", -1))
            scheduleCleanup(packageName, sessionId = null, flow)
        }
    }

    // ── InstallStatusCallback ───────────────────────────────────────────────

    override fun onInstallStatus(
        sessionId: Int,
        status: Int,
        message: String?,
        confirmIntent: Intent?,
    ) {
        logger.debug { "onInstallStatus: sessionId=$sessionId, status=$status, message=$message" }
        val packageName = sessionToPackage[sessionId] ?: return
        val flow = stateFlows[packageName] ?: return

        appScope.launch {
            when (status) {
                PackageInstaller.STATUS_SUCCESS -> {
                    flow.emit(InstallState.Installed)
                    scheduleCleanup(packageName, sessionId, flow)
                }
                PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                    flow.emit(InstallState.AwaitingConfirmation)
                    // Терминальное состояние не достигнуто — cleanup не планируем.
                    // После подтверждения придёт ещё один колбэк.
                    confirmIntent?.let(::startConfirmActivity)
                }
                else -> {
                    flow.emit(InstallState.Failure(message ?: "PackageInstaller error", status))
                    scheduleCleanup(packageName, sessionId, flow)
                }
            }
        }
    }

    // ── UninstallStatusCallback ─────────────────────────────────────────────

    override fun onUninstallStatus(
        packageName: String,
        status: Int,
        message: String?,
        confirmIntent: Intent?,
    ) {
        logger.debug { "onUninstallStatus: packageName=$packageName, status=$status, message=$message" }
        val flow = stateFlows[packageName] ?: return

        appScope.launch {
            when (status) {
                PackageInstaller.STATUS_SUCCESS -> {
                    flow.emit(InstallState.Idle)
                    scheduleCleanup(packageName, sessionId = null, flow)
                }
                PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                    // Терминальное состояние не достигнуто — cleanup не планируем.
                    confirmIntent?.let(::startConfirmActivity)
                }
                else -> {
                    flow.emit(InstallState.Failure(message ?: "Uninstall error", status))
                    scheduleCleanup(packageName, sessionId = null, flow)
                }
            }
        }
    }

    // ── Private helpers ─────────────────────────────────────────────────────

    private fun getOrCreateFlow(packageName: String): MutableSharedFlow<InstallState> {
        stateFlows[packageName]?.let { return it }

        val flow = MutableSharedFlow<InstallState>(
            replay = 1,
            onBufferOverflow = BufferOverflow.DROP_OLDEST,
        )
        val existing = stateFlows.putIfAbsent(packageName, flow)
        if (existing != null) return existing

        flow.tryEmit(resolveInitialState(packageName))
        return flow
    }

    private fun resolveInitialState(packageName: String): InstallState =
        try {
            context.packageManager.getPackageInfo(packageName, 0)
            InstallState.Installed
        } catch (e: PackageManager.NameNotFoundException) {
            InstallState.Idle
        }

    private suspend fun writeApk(
        session: PackageInstaller.Session,
        apkPath: Path,
        flow: MutableSharedFlow<InstallState>,
    ) = coroutineScope {
        val totalBytes = Files.size(apkPath)
        session.openWrite(APK_ENTRY_NAME, 0, totalBytes).use { output ->
            Files.newInputStream(apkPath).use { input ->
                val buffer = ByteArray(BUFFER_SIZE)
                var bytesWritten = 0L
                var read: Int
                while (input.read(buffer).also { read = it } != -1) {
                    ensureActive()
                    output.write(buffer, 0, read)
                    bytesWritten += read
                    val progress = (bytesWritten.toFloat() / totalBytes).coerceIn(0f, 1f)
                    flow.emit(InstallState.Writing(progress))
                    session.setStagingProgress(progress)
                }
            }
        }
    }

    private fun buildInstallStatusPendingIntent(sessionId: Int): PendingIntent {
        val intent = Intent(context, InstallStatusReceiver::class.java).apply {
            action = InstallStatusReceiver.ACTION
            putExtra(InstallStatusReceiver.EXTRA_SESSION_ID, sessionId)
        }
        return PendingIntent.getBroadcast(
            context,
            sessionId,  // уникальный requestCode исключает коллизии между сессиями
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
        )
    }

    private fun startConfirmActivity(confirmIntent: Intent) {
        context.startActivity(
            Intent(confirmIntent).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    /**
     * Ждёт пока у [flow] не останется подписчиков, затем удаляет
     * все связанные записи. Вызывается только при терминальном состоянии.
     * [sessionId] отсутствует для uninstall-веток (там сессий PackageInstaller нет).
     */
    private fun scheduleCleanup(
        packageName: String,
        sessionId: Int?,
        flow: MutableSharedFlow<InstallState>,
    ) {
        appScope.launch {
            flow.subscriptionCount.first { it == 0 }
            stateFlows.remove(packageName)
            sessionId?.let(sessionToPackage::remove)
            packageToSession.remove(packageName)
            writeJobs.remove(packageName)
        }
    }

    companion object {
        private const val BUFFER_SIZE = 65_536    // 64 KiB — баланс между памятью и throughput
        private const val APK_ENTRY_NAME = "base.apk"

        private val logger = KotlinLogging.logger { }
    }
}
private fun InstallState?.isActive() =
    this is InstallState.Writing ||
            this is InstallState.Committing ||
            this is InstallState.AwaitingConfirmation


