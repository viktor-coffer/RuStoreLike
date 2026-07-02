package com.viktor.rustorelike.presentation.screens.showcase

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viktor.rustorelike.domain.models.AppCategory
import com.viktor.rustorelike.domain.models.AppInfo
import com.viktor.rustorelike.domain.repositories.AppRepository
import com.viktor.rustorelike.presentation.screens.details.AppDetailsUiEvent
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

private val logger = KotlinLogging.logger { }

@HiltViewModel(assistedFactory = ShowcaseViewModel.Factory::class)
class ShowcaseViewModel @AssistedInject constructor(
    @Assisted private val categoryFilter: AppCategory?,
    private val appRepository: AppRepository,
) : ViewModel() {

    val uiState: StateFlow<ShowcaseUiState>
        field = MutableStateFlow<ShowcaseUiState>(ShowcaseUiState.Loading)

    val uiEventFlow: SharedFlow<ShowcaseUiEvent>
        field = MutableSharedFlow<ShowcaseUiEvent>()

    init {
        load()
    }

    fun load() {
        uiState.value = ShowcaseUiState.Loading

        viewModelScope.launch {
            val newState = try {
                val apps = appRepository.getAppsByCategory(categoryFilter)
                ShowcaseUiState.Success(categoryFilter, apps)
            } catch (_: Exception) {
                ShowcaseUiState.Error("Ошибка загрузки данных")
            }
            uiState.setIf(newState) { it is ShowcaseUiState.Loading }
        }
    }

    fun refresh() {
        uiState.updateIfIs<ShowcaseUiState.Success> { it.copy(isRefreshing = true) } ?: return

        viewModelScope.launch {
            val apps = try {
                appRepository.getAppsByCategory(categoryFilter)
            } catch (e: Exception) {
                logger.error { "Refresh failed. Can not fetch apps by filter=$categoryFilter, error=${e.message}" }
                null
            }

            val isStateStillSuccess = uiState.updateIfIs<ShowcaseUiState.Success> {
                it.copy(
                    apps = apps ?: it.apps,
                    isRefreshing = false,
                )
            } != null

            if (isStateStillSuccess && apps == null) {
                uiEventFlow.emit(ShowcaseUiEvent.RefreshFailed)
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(categoryFilter: AppCategory?): ShowcaseViewModel
    }
}

sealed interface ShowcaseUiState {
    data object Loading : ShowcaseUiState

    data class Success(
        val categoryFilter: AppCategory?,
        val apps: List<AppInfo>,
        val isRefreshing: Boolean = false,
    ) : ShowcaseUiState

    data class Error(val message: String? = null) : ShowcaseUiState
}

sealed interface ShowcaseUiEvent {
    data object RefreshFailed : ShowcaseUiEvent
}