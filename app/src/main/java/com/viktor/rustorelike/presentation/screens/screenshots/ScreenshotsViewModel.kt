package com.viktor.rustorelike.presentation.screens.screenshots

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viktor.rustorelike.domain.repositories.AppRepository
import com.viktor.rustorelike.presentation.utils.setIf
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = ScreenshotsViewModel.Factory::class)
class ScreenshotsViewModel @AssistedInject constructor(
    @Assisted val appId: String,
    val appRepository: AppRepository,
) : ViewModel() {

    val uiState: StateFlow<ScreenshotsUiState>
        field = MutableStateFlow<ScreenshotsUiState>(ScreenshotsUiState.Loading)

    init {
        load()
    }

    fun load() {
        uiState.value = ScreenshotsUiState.Loading

        viewModelScope.launch {
            val newState = try {
                val screenshotUrls = appRepository.getApp(appId)?.screenshotUrls

                if (screenshotUrls != null) {
                    ScreenshotsUiState.Success(screenshotUrls)
                } else {
                    // TODO: Подумать, возможно это не ошибка
                    ScreenshotsUiState.Error("Приложение не найдено")
                }
            } catch (_: Exception) {
                ScreenshotsUiState.Error("Ошибка загрузки данных")
            }
            uiState.setIf(newState) { it is ScreenshotsUiState.Loading }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(appId: String): ScreenshotsViewModel
    }
}

sealed interface ScreenshotsUiState {
    data object Loading : ScreenshotsUiState
    data class Success(val screenshotUrls: List<String>) : ScreenshotsUiState

    // TODO: По хорошему возвращать тип ошибки, а не сообщение, чтобы его можно было локализовать
    data class Error(val message: String? = null) : ScreenshotsUiState
}
