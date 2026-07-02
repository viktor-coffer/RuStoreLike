package com.viktor.rustorelike.domain.repositories

import com.viktor.rustorelike.domain.models.InstallState
import kotlinx.coroutines.flow.Flow
import java.nio.file.Path

interface InstallRepository {
    fun observeInstall(packageName: String): Flow<InstallState>
    suspend fun install(packageName: String, apkPath: Path)
    fun cancel(packageName: String)
    suspend fun uninstall(packageName: String)
}