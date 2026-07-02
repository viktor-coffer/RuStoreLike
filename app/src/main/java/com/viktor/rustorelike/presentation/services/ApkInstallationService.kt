@file:OptIn(FlowPreview::class)

package com.viktor.rustorelike.presentation.services

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.annotation.RequiresPermission
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.viktor.rustorelike.BuildConfig
import com.viktor.rustorelike.R
import com.viktor.rustorelike.domain.models.AppInstallationState
import com.viktor.rustorelike.domain.usecases.ObserveAppInstallationUseCase
import com.viktor.rustorelike.domain.usecases.StartAppInstallationUseCase
import com.viktor.rustorelike.presentation.utils.uiProgress
import dagger.hilt.android.AndroidEntryPoint
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.sample
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

@AndroidEntryPoint
class ApkInstallationService : LifecycleService() {

    @Inject
    lateinit var startAppInstallationUseCase: StartAppInstallationUseCase

    @Inject
    lateinit var observeAppInstallationUseCase: ObserveAppInstallationUseCase

    private lateinit var notificationManagerCompat: NotificationManagerCompat
    private var currentNotificationId: Int = 0

    override fun onCreate() {
        super.onCreate()
        notificationManagerCompat = NotificationManagerCompat.from(this)
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        val appId = intent?.getStringExtra(EXTRA_APP_ID) ?: run {
            stopSelf(startId)
            return START_NOT_STICKY
        }

        currentNotificationId = appId.hashCode()

        // Первичное уведомление, чтобы система не убила сервис за отсутствие startForeground
        val initialNotification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Preparing installation...")
            .setSmallIcon(R.drawable.rounded_download_24)
            .setProgress(0, 0, true) // Неопределенный прогресс (крутилка)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()

        try {
            ServiceCompat.startForeground(
                this,
                currentNotificationId,
                initialNotification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
            )
        } catch (e: Exception) {
            // На некоторых OEM или при отсутствии прав может быть SecurityException
            e.printStackTrace()
            stopSelf(startId)
            return START_NOT_STICKY
        }

        lifecycleScope.launch(Dispatchers.IO) {
            launch {
                logger.debug { "subscribing to observeAppInstallationUseCase at ${System.currentTimeMillis()}" }
                observeAppInstallationUseCase(appId)
                    .onEach { logger.debug { "collected state at ${System.currentTimeMillis()}: $it" } }
                    .conflate()
                    .collect { state -> updateNotification(state) }
            }
            logger.debug { "starting startAppInstallationUseCase at ${System.currentTimeMillis()}" }
            startAppInstallationUseCase(appId)
        }

//        lifecycleScope.launch(Dispatchers.IO) {
//            launch {
//                observeAppInstallationUseCase(appId)
//                    .conflate()
//                    .collect { state ->
//                        updateNotification(state)
//                        if (state.isTerminal()) {
//                            delay(3.seconds)
//                            stopSelf(startId)
//                            return@collect
//                        }
//                        delay(500.milliseconds)
//                    }
//            }
//            startAppInstallationUseCase(appId)
//        }

        return START_REDELIVER_INTENT
    }

    private fun updateNotification(state: AppInstallationState) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notification = buildNotification(state)
        // startForeground уже показал уведомление, здесь мы просто обновляем его
        notificationManagerCompat.notify(currentNotificationId, notification)
    }

    private fun buildNotification(state: AppInstallationState): Notification {
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.rounded_download_24)
            .setOnlyAlertOnce(true) // Чтобы уведомление не мигало/не звучало при каждом обновлении прогресса
            .setContentIntent(getLaunchPendingIntent())

        when (state) {
            AppInstallationState.Idle -> {
                builder.setContentTitle("Preparing...")
                    .setOngoing(true)
                    .setProgress(0, 0, true) // Крутилка
            }
            AppInstallationState.AwaitingConfirmation -> {
                builder.setContentTitle("Awaiting confirmation")
                    .setContentText("Please confirm installation in the system dialog")
                    .setOngoing(true) // Сервис всё ещё ждёт, не даём пользователю смахнуть
            }
            is AppInstallationState.Downloading -> {
                builder.setContentTitle("Downloading")
                    .setContentText("${state.uiProgress}%")
                    .setOngoing(true)
                    .setProgress(100, state.uiProgress, false) // РЕАЛЬНЫЙ прогресс-бар
            }
            is AppInstallationState.Installing -> {
                builder.setContentTitle("Installing")
                    .setContentText("${state.uiProgress}%")
                    .setOngoing(true)
                    .setProgress(100, state.uiProgress, false)
            }
            AppInstallationState.Uninstalling -> {
                builder.setContentTitle("Uninstalling")
                    .setOngoing(true)
                    .setProgress(0, 0, true) // Крутилка — реального прогресса удаления система не даёт
            }
            AppInstallationState.Installed -> {
                builder.setContentTitle("Installation complete")
                    .setContentText("App is ready to use")
                    .setOngoing(false) // Уведомление становится "сворачиваемым"
                    .setAutoCancel(true) // Исчезает при клике
            }
            is AppInstallationState.Failure -> {
                builder.setContentTitle("Installation failed")
                    .setContentText("Please try again")
                    .setOngoing(false)
                    .setAutoCancel(true)
            }
            AppInstallationState.Cancelled -> {
                builder.setContentTitle("Installation cancelled")
                    .setOngoing(false)
                    .setAutoCancel(true)
            }
        }

        return builder.build()
    }

    private fun getLaunchPendingIntent(): PendingIntent {
        // По клику на уведомление открываем главное окно приложения
        val intent = packageManager.getLaunchIntentForPackage(packageName) ?: Intent()
        return PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    // Расширение для проверки терминальных состояний
    private fun AppInstallationState.isTerminal(): Boolean = when (this) {
        is AppInstallationState.Installed,
        is AppInstallationState.Failure,
        is AppInstallationState.Cancelled,
            -> true
        else -> false
    }

    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return null
    }

    companion object {
        const val CHANNEL_ID = "app_installation_channel"
        const val EXTRA_APP_ID = "${BuildConfig.APPLICATION_ID}.EXTRA_APP_ID"

        private val logger = KotlinLogging.logger {}
    }
}