package com.viktor.rustorelike.presentation.screens.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viktor.rustorelike.domain.models.AppInfo
import com.viktor.rustorelike.domain.models.AppInstallationState
import com.viktor.rustorelike.domain.models.DownloadStatus
import com.viktor.rustorelike.domain.repositories.AppRepository
import com.viktor.rustorelike.domain.repositories.DownloadRepository
import com.viktor.rustorelike.domain.usecases.ObserveAppInstallationUseCase
import com.viktor.rustorelike.domain.usecases.StartAppUninstallationUseCase
import com.viktor.rustorelike.presentation.utils.setIf
import com.viktor.rustorelike.presentation.utils.updateIfIs
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

private val logger = KotlinLogging.logger {}

@HiltViewModel(assistedFactory = AppDetailsViewModel.Factory::class)
class AppDetailsViewModel @AssistedInject constructor(
    @Assisted private val appId: String,
    private val appRepository: AppRepository,
    private val observeAppInstallationUseCase: ObserveAppInstallationUseCase,
    private val startAppUninstallationUseCase: StartAppUninstallationUseCase,
) : ViewModel() {
    val uiState: StateFlow<AppDetailsUiState>
        field = MutableStateFlow<AppDetailsUiState>(AppDetailsUiState.Loading)

    val uiEventFlow: SharedFlow<AppDetailsUiEvent>
        field = MutableSharedFlow<AppDetailsUiEvent>()

    init {
        load()
    }

    fun load() {
        uiState.value = AppDetailsUiState.Loading

        viewModelScope.launch {
            try {
                val appInfo = appRepository.getApp(appId)

                if (appInfo != null) {
                    observeAppInstallationUseCase(appId).collect { installationState ->
                        val newState = AppDetailsUiState.Success(appInfo, installationState)
                        uiState.setIf(newState) {
                            it is AppDetailsUiState.Loading
                                    || it is AppDetailsUiState.Success
                        }
                    }
                } else {
                    // TODO: Подумать, возможно это не ошибка
                    val newState = AppDetailsUiState.Error("Приложение не найдено")
                    uiState.setIf(newState) { it is AppDetailsUiState.Loading }
                }
            } catch (e: Exception) {
                logger.error(e) { "Error loading details for $appId" }
                val newState = AppDetailsUiState.Error("Ошибка загрузки данных")
                uiState.setIf(newState) { it is AppDetailsUiState.Loading }
            }

        }
    }

    fun refresh() {
        uiState.updateIfIs<AppDetailsUiState.Success> { it.copy(isRefreshing = true) } ?: return

        viewModelScope.launch {
            val appInfo = try {
                appRepository.getApp(appId)
            } catch (e: Exception) {
                logger.error { "Refresh failed. Can not fetch info about app with id=$appId, error=${e.message}" }
                null
            }

            val isStateStillSuccess = uiState.updateIfIs<AppDetailsUiState.Success> {
                it.copy(
                    app = appInfo ?: it.app,
                    isRefreshing = false,
                )
            } != null

            if (isStateStillSuccess && appInfo == null) {
                uiEventFlow.emit(AppDetailsUiEvent.RefreshFailed)
            }
        }
    }

    fun onUninstallClick() {
        viewModelScope.launch {
            startAppUninstallationUseCase(appId)
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(appId: String): AppDetailsViewModel
    }
}

sealed interface AppDetailsUiState {
    data object Loading : AppDetailsUiState

    data class Success(
        val app: AppInfo,
        val installationState: AppInstallationState,
        val isRefreshing: Boolean = false,
    ) : AppDetailsUiState

    data class Error(val message: String? = null) : AppDetailsUiState
}

sealed interface AppDetailsUiEvent {
    data object RefreshFailed : AppDetailsUiEvent
}