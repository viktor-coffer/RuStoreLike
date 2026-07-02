package com.viktor.rustorelike.presentation.screens.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viktor.rustorelike.domain.models.AppCategory
import com.viktor.rustorelike.domain.repositories.AppRepository
import com.viktor.rustorelike.presentation.utils.setIf
import com.viktor.rustorelike.presentation.utils.updateIfIs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    val appRepository: AppRepository,
) : ViewModel() {

    val uiState: StateFlow<CategoriesUiState>
        field = MutableStateFlow<CategoriesUiState>(CategoriesUiState.Loading)

    val uiEventFlow: SharedFlow<CategoriesUiEvent>
        field = MutableSharedFlow<CategoriesUiEvent>()

    init {
        load()
    }

    fun load() {
        uiState.value = CategoriesUiState.Loading

        viewModelScope.launch {
            val newState = try {
                val stats = appRepository.getCategoryStats().toList()
                CategoriesUiState.Success(stats)
            } catch (_: Exception) {
                CategoriesUiState.Error("Ошибка загрузки данных")
            }
            uiState.setIf(newState) { it is CategoriesUiState.Loading }
        }
    }

    fun refresh() {
        uiState.updateIfIs<CategoriesUiState.Success> { it.copy(isRefreshing = true) } ?: return

        viewModelScope.launch {
            try {
                val stats = appRepository.getCategoryStats().toList()
                uiState.updateIfIs<CategoriesUiState.Success> {
                    it.copy(
                        stats = stats,
                        isRefreshing = false,
                    )
                } ?: return@launch
            } catch (_: Exception) {
                // TODO: Добавить логгер
                uiState.updateIfIs<CategoriesUiState.Success> { it.copy(isRefreshing = false) }
                    ?: return@launch
                uiEventFlow.emit(CategoriesUiEvent.RefreshFailed)
            }
        }
    }
}

sealed interface CategoriesUiState {
    data object Loading : CategoriesUiState

    data class Success(
        val stats: List<Pair<AppCategory, Int>>,
        val isRefreshing: Boolean = false,
    ) : CategoriesUiState

    data class Error(val message: String? = null) : CategoriesUiState
}

sealed interface CategoriesUiEvent {
    data object RefreshFailed: CategoriesUiEvent
}
