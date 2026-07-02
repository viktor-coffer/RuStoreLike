package com.viktor.rustorelike.domain.models

sealed interface InstallState {
    /** Приложение не установлено, установка не запущена. */
    data object Idle : InstallState

    /** Приложение установлено (начальное состояние при холодном старте, либо после успешной установки). */
    data object Installed : InstallState

    /** Идёт запись APK в сессию PackageInstaller. [progress] — 0f..1f. */
    data class Writing(val progress: Float) : InstallState

    /** APK записан, ожидаем колбэка от системы. */
    data object Committing : InstallState

    /** PackageInstaller ждёт подтверждения от пользователя (install или uninstall). */
    data object AwaitingConfirmation : InstallState

    data object Cancelled : InstallState
    data class Failure(val message: String, val code: Int) : InstallState

    data object Uninstalling : InstallState
}