package com.viktor.rustorelike.presentation.screens.search

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.viktor.rustorelike.R
import com.viktor.rustorelike.domain.models.AppInfo
import com.viktor.rustorelike.presentation.components.AppItem
import com.viktor.rustorelike.presentation.components.LoadingScreen
import com.viktor.rustorelike.presentation.screens.search.components.SearchBar
import com.viktor.rustorelike.presentation.utils.PreviewData
import com.viktor.rustorelike.presentation.utils.RuStoreLikePreviewProvider

@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onAppClick: (String) -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var panelState by remember { mutableStateOf(PanelState.Suggestions) }

    SearchScreen(
        state = state,
        panelState = panelState,
        onQueryChange = viewModel::onQueryChanged,
        onSuggestionSelect = viewModel::selectSuggestion,
        onSearch = viewModel::makeRequest,
        onAppClick = onAppClick,
        onPanelStateChange = { panelState = it },
        onBack = onBack,
    )
}

private enum class PanelState { Suggestions, Results }

@Composable
private fun SearchScreen(
    state: SearchUiState,
    panelState: PanelState = PanelState.Suggestions,
    onQueryChange: (String) -> Unit = {},
    onSuggestionSelect: (String) -> Unit = {},
    onSearch: () -> Unit = {},
    onAppClick: (String) -> Unit = {},
    onPanelStateChange: (PanelState) -> Unit = {},
    onBack: () -> Unit = {},
) {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Scaffold(
        topBar = {
            SearchBar(
                query = state.query,
                onQueryChange = onQueryChange,
                onSearch = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                    onSearch()
                    onPanelStateChange(PanelState.Results)
                },
                focusRequester = focusRequester,
                onFocusChanged = { focusState ->
                    if (focusState.isFocused) onPanelStateChange(PanelState.Suggestions)
                },
                onBack = onBack,
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
        ) {
            // AnimatedContent сглаживает переключение между main/suggestions/results —
            // без него контент просто "прыгает", с ним — воспринимается как единый экран
            AnimatedContent(
                targetState = state to panelState,
                transitionSpec = {
                    (fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 8 })
                        .togetherWith(fadeOut(tween(120)))
                },
                label = "search_content",
            ) { (targetState, targetPanel) ->
                when (targetState) {
                    is SearchUiState.Main -> {
                        SearchEmptyState(
                            icon = painterResource(R.drawable.search_24),
                            title = "Найди своё приложение",
                            subtitle = "Начни вводить название — покажем подходящие варианты",
                        )
                    }
                    is SearchUiState.Search -> when (targetPanel) {
                        PanelState.Suggestions -> {
                            SuggestionList(
                                suggestions = targetState.suggestions,
                                onSuggestionClick = { suggestion ->
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    onSuggestionSelect(suggestion)
                                    onPanelStateChange(PanelState.Results)
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                        PanelState.Results -> {
                            if (targetState.request == null) {
                                SearchEmptyState(
                                    icon = painterResource(R.drawable.travel_explore_24),
                                    title = "Ожидаю запрос",
                                    subtitle = "Результаты появятся здесь после поиска",
                                )
                            } else {
                                SearchResultList(
                                    request = targetState.request,
                                    onAppClick = onAppClick,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchEmptyState(
    icon: Painter,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(72.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(32.dp),
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun SuggestionList(
    suggestions: List<String>,
    modifier: Modifier = Modifier,
    onSuggestionClick: (String) -> Unit = {},
) {
    if (suggestions.isEmpty()) {
        // Раньше тут просто ничего не отображалось — пустой Column,
        // человек видит белый экран и не понимает, баг это или норма
        SuggestionsEmptyState(modifier = modifier)
        return
    }

    LazyColumn(modifier = modifier) {
        items(
            items = suggestions,
            key = { it },
        ) { suggestion ->
            SuggestionItem(
                suggestion = suggestion,
                onClick = { onSuggestionClick(suggestion) },
            )
        }
    }
}

@Composable
private fun SuggestionItem(
    suggestion: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp), // было 12 — почти не влезал в 48dp таргет
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.search_24),
            contentDescription = null,
            // раньше без tint — иконка спорила с текстом за внимание,
            // приглушаем её, т.к. это подсказка, а не результат
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(16.dp))
        Text(
            text = suggestion,
            // labelMedium — стиль для чипов/кнопок, для читаемого текста списка мелковат
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun SuggestionsEmptyState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Начните вводить запрос",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 32.dp),
        )
    }
}

@Composable
private fun SearchResultList(
    request: SearchRequestUiState,
    onAppClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        when (request) {
            SearchRequestUiState.Loading -> {
                LoadingScreen()
            }
            is SearchRequestUiState.Empty, is SearchRequestUiState.Results -> {
                val listToShow: List<AppInfo> = when (request) {
                    is SearchRequestUiState.Empty -> request.popular
                    is SearchRequestUiState.Results -> request.apps
                }

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.Top,
                ) {
                    if (request is SearchRequestUiState.Empty) {
                        // Блок "Ничего не найдено"
                        item {
                            EmptySearchHeader()
                        }

                        // Блок "Популярные приложения"
                        item {
                            PopularAppsHeader()
                        }
                    }

                    // Сам список (когда состояние Empty, здесь будут популярные приложения)
                    items(
                        items = listToShow,
                        key = { it.id }
                    ) { app ->
                        AppItem(app = app, onClick = { onAppClick(app.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptySearchHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painterResource(R.drawable.search_24),
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Ничего не найдено",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Попробуйте изменить запрос или проверьте правописание",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}

@Composable
private fun PopularAppsHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, top = 24.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painterResource(R.drawable.round_star_24),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = "Популярные приложения",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@PreviewWrapper(RuStoreLikePreviewProvider::class)
@Preview(uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun SearchScreenPreview() {
    SearchScreen(
        state = SearchUiState.Search(
            "Browser",
            PreviewData.suggestions.take(5),
            SearchRequestUiState.Empty(PreviewData.apps),
        ),
    )
}

@PreviewWrapper(RuStoreLikePreviewProvider::class)
@Preview(uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun SuggestionListPreview() {
    SuggestionList(PreviewData.suggestions.take(5))
}

//private data class PreviewParam(val state: SearchUiState, val isQueryFocused: Boolean)
//private class SearchScreenPreviewParameterProvider : PreviewParameterProvider<PreviewParam> {
//    private val states = listOf(
//        SearchUiState(
//            query = "",
//            suggestions = emptyList(),
//            request = SearchRequestUiState.Results(apps = PreviewData.apps.takeLast(3)),
//        ),
////        SearchUiState(
////            query = "",
////            suggestions = emptyList(),
////            request = SearchRequestUiState.Idle(popular = PreviewData.apps.takeLast(3)),
////        ),
//        SearchUiState(
//            query = "Browser",
//            suggestions = listOf(
//                "Browser Onion",
//                "Google Chrome",
//                "Opera",
//                "Mozilla Firefox",
//                "Edge",
//                "Opera GX",
//                "Opera Neon",
//                "Opera Mini",
//                "Opera Touch",
//                "Opera Speed Dial",
//                "Opera Mobile",
//                "Brave",
//            ),
//            request = SearchRequestUiState.Empty(popular = PreviewData.apps.takeLast(3)),
//        ),
//    )
//    private val isFocused = listOf(true, false)
//
//    override val values = isFocused.flatMap { isQueryFocused ->
//        states.map { state ->
//            PreviewParam(
//                state,
//                isQueryFocused,
//            )
//        }
//    }.asSequence()
//
//    override fun getDisplayName(index: Int): String {
//        return values.elementAt(index)
//            .let { param -> "$index. ${param.state.request?.let { it::class.simpleName }}, ${param.isQueryFocused}" }
//    }
//}
//
//@PreviewLightDark
//@Composable
//private fun SearchScreenPreview(
//    @PreviewParameter(SearchScreenPreviewParameterProvider::class) param: PreviewParam,
//) {
//    RuStoreTheme {
//        CoilPreviewPlaceholder {
//            SearchScreen(
//                state = param.state,
//                isQueryFocused = param.isQueryFocused,
//            )
//        }
//    }
//}


