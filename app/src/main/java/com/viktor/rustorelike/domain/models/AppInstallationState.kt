package com.viktor.rustorelike.domain.models

sealed interface AppInstallationState {
    data object Idle : AppInstallationState
    data class Downloading(val progress: Float) : AppInstallationState
    data class Installing(val progress: Float) : AppInstallationState
    data object AwaitingConfirmation : AppInstallationState
    data object Installed : AppInstallationState
    data object Cancelled : AppInstallationState
    data class Failure(val message: String, val code: Int) : AppInstallationState
    data object Uninstalling: AppInstallationState
}