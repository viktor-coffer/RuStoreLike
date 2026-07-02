@file:OptIn(ExperimentalCoroutinesApi::class, ExperimentalAtomicApi::class, FlowPreview::class)

package com.viktor.rustorelike.presentation.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viktor.rustorelike.domain.models.AppInfo
import com.viktor.rustorelike.domain.repositories.AppRepository
import com.viktor.rustorelike.presentation.utils.updateIfIs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: AppRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")

    val uiState: StateFlow<SearchUiState>
        field = MutableStateFlow<SearchUiState>(SearchUiState.Main)

    private var requestJob: Job? = null
    private var suggestionsJob: Job? = null

    fun onQueryChanged(newQuery: String) {
        query.value = newQuery
        requestJob?.cancel()
        suggestionsJob?.cancel()

        uiState.value = if (newQuery.isBlank()) {
            SearchUiState.Main
        } else {
            SearchUiState.Search(newQuery, emptyList(), null)
        }

        if (newQuery.isNotBlank()) {
            suggestionsJob = viewModelScope.launch {
                delay(300.milliseconds)
                val suggestions = repository.getSuggestions(newQuery)
                uiState.updateIfIs<SearchUiState.Search> { it.copy(suggestions = suggestions) }
            }
        }
    }

    fun selectSuggestion(suggestion: String) {
        suggestionsJob?.cancel()
        query.value = suggestion

        uiState.value = SearchUiState.Search(suggestion, emptyList(), null)
        makeRequest(suggestion)
    }

    fun makeRequest() = makeRequest(query.value.trim())

    private fun makeRequest(q: String) {
        if (q.isBlank()) return
        if (requestJob?.isActive == true) return

        requestJob = viewModelScope.launch {
            uiState.update { old ->
                if (old is SearchUiState.Search) old.copy(request = SearchRequestUiState.Loading) else old
            }

            val response = repository.searchApps(q)

            val request = if (response.isEmpty()) {
                SearchRequestUiState.Empty(repository.getPopularApps())
            } else {
                SearchRequestUiState.Results(response)
            }

            uiState.update { old ->
                if (old is SearchUiState.Search) old.copy(request = request) else old
            }
        }
    }
}
sealed interface SearchUiState {
    val query: String

    // Показывается, пока пользователь ничего не ввел
    data object Main : SearchUiState {
        override val query: String = ""
    }

    data class Search(
        override val query: String,
        val suggestions: List<String>,
        val request: SearchRequestUiState?,
    ) : SearchUiState
}

sealed interface SearchRequestUiState {
    data object Loading : SearchRequestUiState

    data class Results(
        val apps: List<AppInfo>,
    ) : SearchRequestUiState

    data class Empty(
        val popular: List<AppInfo>,
    ) : SearchRequestUiState
}