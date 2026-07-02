package com.viktor.rustorelike.domain.usecases

import com.viktor.rustorelike.domain.models.InstallState
import com.viktor.rustorelike.domain.repositories.AppRepository
import com.viktor.rustorelike.domain.repositories.DownloadRepository
import com.viktor.rustorelike.domain.repositories.InstallRepository
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class StartAppUninstallationUseCase @Inject constructor(
    private val appRepository: AppRepository,
    private val downloadRepository: DownloadRepository,
    private val installRepository: InstallRepository,
) {
    suspend operator fun invoke(appId: String) {
        val app = requireNotNull(appRepository.getApp(appId)) { "No such application id=$appId" }

        // Подписываемся ДО вызова uninstall, чтобы гарантированно поймать первый терминальный статус после него
        val installFlow = installRepository.observeInstall(app.apk.packageName)
            .drop(1) // пропускаем текущее replay-значение (то, что было до uninstall)

        installRepository.uninstall(app.apk.packageName)

        val finalState = installFlow.first { it == InstallState.Idle || it is InstallState.Failure }

        if (finalState == InstallState.Idle) {
            downloadRepository.clearDownload(appId)
        }
    }
}