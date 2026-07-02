package com.viktor.rustorelike.domain.usecases

import com.viktor.rustorelike.domain.repositories.InstallRepository
import com.viktor.rustorelike.domain.repositories.AppRepository
import com.viktor.rustorelike.domain.repositories.DownloadRepository
import io.github.oshai.kotlinlogging.KotlinLogging
import javax.inject.Inject

private val logger = KotlinLogging.logger { }

class StartAppInstallationUseCase @Inject constructor(
    private val appRepository: AppRepository,
    private val downloadRepository: DownloadRepository,
    private val installRepository: InstallRepository,
) {
    /**
     * Стартует скачивание и автоматически цепляет установку по завершении.
     * Suspend возвращается сразу после старта скачивания — не блокирует Service.
     */
    suspend operator fun invoke(
        appId: String,
    ) {
        val app = requireNotNull(appRepository.getApp(appId)) { "No such application id=$appId" }
        val path = downloadRepository.startDownload(app)

        logger.debug { "Starting installation for $path" }
        installRepository.install(app.apk.packageName, path)
    }
}