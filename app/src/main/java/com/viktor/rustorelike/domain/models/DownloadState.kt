package com.viktor.rustorelike.domain.models

import java.nio.file.Path

sealed interface DownloadState {
    data object Idle : DownloadState
    data class Downloading(val progress: Float) : DownloadState
    data class Success(val filePath: Path) : DownloadState
    data object Cancelled : DownloadState
    data class Failure(val message: String, val code: Int) : DownloadState
}