package com.viktor.rustorelike.domain.repositories

import com.viktor.rustorelike.domain.models.AppInfo
import com.viktor.rustorelike.domain.models.DownloadState
import kotlinx.coroutines.flow.Flow
import java.nio.file.Path

interface DownloadRepository {
    fun observeDownload(appId: String): Flow<DownloadState>
    suspend fun startDownload(app: AppInfo): Path
    suspend fun clearDownload(appId: String)
}