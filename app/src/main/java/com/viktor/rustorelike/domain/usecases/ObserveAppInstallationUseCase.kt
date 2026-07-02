package com.viktor.rustorelike.domain.usecases

import com.viktor.rustorelike.domain.models.AppInstallationState
import com.viktor.rustorelike.domain.models.DownloadState
import com.viktor.rustorelike.domain.models.InstallState
import com.viktor.rustorelike.domain.repositories.AppRepository
import com.viktor.rustorelike.domain.repositories.DownloadRepository
import com.viktor.rustorelike.domain.repositories.InstallRepository
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

private val logger = KotlinLogging.logger { }

class ObserveAppInstallationUseCase @Inject constructor(
    private val appRepository: AppRepository,
    private val downloadRepository: DownloadRepository,
    private val installRepository: InstallRepository,
) {
    suspend operator fun invoke(appId: String): Flow<AppInstallationState> {
        val app = requireNotNull(appRepository.getApp(appId)) { "No such application id=$appId" }
        val state = combine(
            downloadRepository.observeDownload(appId),
            installRepository.observeInstall(app.apk.packageName),
        ) { downloadState, installState ->
            logger.debug { "combine $downloadState and $installState" }
            // Install state всегда приоритетнее — это поздняя фаза пайплайна.
            // Когда install Idle — смотрим на download.
            when {
                installState !is InstallState.Idle -> installState.toAppState()
                else -> downloadState.toAppState()
            }.also {
                logger.debug { "emitted state $it" }
            }
        }
        return state
    }
}

private fun InstallState.toAppState(): AppInstallationState = when (this) {
    is InstallState.Idle -> AppInstallationState.Idle
    is InstallState.Writing -> AppInstallationState.Installing(progress)
    is InstallState.Committing -> AppInstallationState.Installing(1f)
    is InstallState.AwaitingConfirmation -> AppInstallationState.AwaitingConfirmation
    is InstallState.Installed -> AppInstallationState.Installed
    is InstallState.Cancelled -> AppInstallationState.Cancelled
    is InstallState.Failure -> AppInstallationState.Failure(message, code)
    is InstallState.Uninstalling -> AppInstallationState.Uninstalling
}

private fun DownloadState.toAppState(): AppInstallationState = when (this) {
    is DownloadState.Idle -> AppInstallationState.Idle
    is DownloadState.Downloading -> AppInstallationState.Downloading(progress)
    is DownloadState.Success -> AppInstallationState.Downloading(1f)
    is DownloadState.Cancelled -> AppInstallationState.Cancelled
    is DownloadState.Failure -> AppInstallationState.Failure(message, code)
}