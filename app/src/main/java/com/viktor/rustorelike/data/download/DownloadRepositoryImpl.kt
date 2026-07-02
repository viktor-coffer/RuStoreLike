package com.viktor.rustorelike.data.download

import com.viktor.rustorelike.domain.models.ApkResource
import com.viktor.rustorelike.domain.models.AppInfo
import com.viktor.rustorelike.domain.models.DownloadState
import com.viktor.rustorelike.domain.repositories.DownloadRepository
import com.viktor.rustorelike.utils.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.withContext
import java.nio.file.Path
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

// TODO: Сделать нормальный конкурентный доступ к данным
class DownloadRepositoryImpl @Inject constructor(
    private val localSource: AssetDataSource,
    private val localStorage: CacheDataSource,
    @ApplicationScope private val scope: CoroutineScope,
) : DownloadRepository {
    // Map of appId to download task, that is observed by anyone
    private val downloads = ConcurrentHashMap<String, DownloadTask>()

    override fun observeDownload(appId: String): Flow<DownloadState> {
        downloads[appId]?.let { return it.state }

        val stateFlow = createObservableFlow(appId)
        downloads[appId] = DownloadTask(stateFlow, null)

        return stateFlow.asStateFlow()
    }

    override suspend fun startDownload(app: AppInfo): Path {
        val pathDeferred: Deferred<Path>
        val curTask = downloads[app.id]
        if (curTask != null) {
            if (curTask.downloadJob?.isActive != true) {
                pathDeferred = downloadAndSave(app, curTask.state)
                downloads[app.id] = curTask.copy(downloadJob = pathDeferred)
            } else {
                pathDeferred = curTask.downloadJob
            }
        } else {
            val flow = createObservableFlow(app.id)
            pathDeferred = downloadAndSave(app, flow)
            downloads[app.id] = DownloadTask(flow, pathDeferred)
        }
        return pathDeferred.await()
    }

    override suspend fun clearDownload(appId: String) {
        val task = downloads[appId]
        task?.downloadJob?.takeIf { it.isActive }?.cancelAndJoin()

        withContext(Dispatchers.IO) {
            localStorage.deleteFile(appId)
        }

        task?.state?.emit(DownloadState.Idle) ?: run {
            // Никто не наблюдает — просто убеждаемся, что следующий observeDownload
            // не подхватит несуществующую задачу
            downloads.remove(appId)
        }
    }

    private fun downloadAndSave(
        app: AppInfo,
        flow: MutableStateFlow<DownloadState>,
    ): Deferred<Path> = scope.async(Dispatchers.IO) {
        when (val apk = app.apk) {
            is ApkResource.Local -> {
                downloadFromLocal(apk, flow, app)
            }
            is ApkResource.Remote -> TODO()
        }
    }

    private fun createObservableFlow(appId: String): MutableStateFlow<DownloadState> {
//        val curState = localStorage.getFile(appId)
//            ?.let { DownloadState.Success(it) } ?: DownloadState.Idle
        // Пока что будем в любом случае начинать загрузку с нуля
        val curState = DownloadState.Idle

        val stateFlow = MutableStateFlow<DownloadState>(curState)

        var isCollectStarted = false
        stateFlow.subscriptionCount
            .map { count -> count > 0 }
            .distinctUntilChanged()
            .onEach { isActive ->
                if (isActive) {
                    isCollectStarted = true
                } else if (isCollectStarted) {
                    downloads.computeIfPresent(appId) { _, task ->
                        if (task.state === stateFlow) null else task // запись удаляется, если это ещё тот же flow
                    }
                }
            }
            .launchIn(scope)
        return stateFlow
    }

    private suspend fun downloadFromLocal(
        apk: ApkResource.Local,
        stateFlow: MutableStateFlow<DownloadState>,
        app: AppInfo,
    ): Path {
        val size: Float
        val inputFlow: Flow<ByteArray>
        var downloadedBytes = 0
        localSource.readFlow(apk.assetsPath).run {
            size = totalBytes.toFloat()
            inputFlow = dataFlow.onEach { bytes ->
                downloadedBytes += bytes.size
                stateFlow.emit(DownloadState.Downloading(downloadedBytes / size))
            }
        }
        localStorage.saveFile(app.id, inputFlow).also { filePath ->
            stateFlow.emit(DownloadState.Success(filePath))
            return filePath
        }
    }
}

private data class DownloadTask(
    val state: MutableStateFlow<DownloadState>,
    val downloadJob: Deferred<Path>?,
)