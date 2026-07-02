package com.viktor.rustorelike.domain.models

sealed interface DownloadStatus {
    data object NotDownloaded : DownloadStatus
    data class Downloading(val progress: Int) : DownloadStatus
    data object Installing : DownloadStatus
    data object Installed : DownloadStatus
}

