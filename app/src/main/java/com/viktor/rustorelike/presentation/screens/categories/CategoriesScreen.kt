package com.viktor.rustorelike.presentation.screens.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.viktor.rustorelike.R
import com.viktor.rustorelike.domain.models.AppCategory
import com.viktor.rustorelike.presentation.components.ErrorScreen
import com.viktor.rustorelike.presentation.components.LoadingScreen
import com.viktor.rustorelike.presentation.utils.RuStoreLikePreviewProvider

@Composable
fun CategoriesScreen(
    viewModel: CategoriesViewModel,
    onCategoryClick: (AppCategory) -> Unit,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val lifecycle = LocalLifecycleOwner.current
    LaunchedEffect(viewModel.uiEventFlow) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.uiEventFlow.collect { event ->
                when (event) {
                    CategoriesUiEvent.RefreshFailed -> {
                        snackbarHostState.showSnackbar("Ошибка при обновлении категорий")
                    }
                }
            }
        }
    }

    CategoriesScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onCategoryClick = onCategoryClick,
        onRefresh = viewModel::refresh,
        onRetryLoadClick = viewModel::load,
        onBack = onBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoriesScreen(
    uiState: CategoriesUiState,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onCategoryClick: (AppCategory) -> Unit = {},
    onRefresh: () -> Unit = {},
    onRetryLoadClick: () -> Unit = {},
    onBack: () -> Unit = {},
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Категории") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painterResource(R.drawable.rounded_arrow_back_24),
                            contentDescription = "Назад",
                        )
                    }
                },
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        modifier = modifier,
    ) { padding ->
        when (uiState) {
            is CategoriesUiState.Success -> {
                CategoriesContent(
                    stats = uiState.stats,
                    modifier = Modifier.padding(padding),
                    isRefreshing = uiState.isRefreshing,
                    onCategoryClick = onCategoryClick,
                    onRefresh = onRefresh,
                )
            }
            is CategoriesUiState.Loading -> {
                LoadingScreen(modifier = Modifier.padding(padding))
            }
            is CategoriesUiState.Error -> {
                ErrorScreen(
                    message = uiState.message ?: "Возникла ошибка при загрузке категорий",
                    onRetry = onRetryLoadClick,
                )
            }
        }
    }
}

@Composable
private fun CategoriesContent(
    stats: List<Pair<AppCategory, Int>>,
    modifier: Modifier = Modifier,
    isRefreshing: Boolean = false,
    onCategoryClick: (AppCategory) -> Unit,
    onRefresh: () -> Unit,
) {
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(stats, key = { it.first }) { (category, count) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable { onCategoryClick(category) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = "$count приложений",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@PreviewWrapper(RuStoreLikePreviewProvider::class)
@PreviewLightDark
@Composable
fun CategoriesScreenPreview() {
    CategoriesScreen(
        uiState = CategoriesUiState.Success(
            stats = listOf(
                AppCategory.GAMES to 10,
                AppCategory.TOOLS to 5,
                AppCategory.GOVERNMENT to 3,
                AppCategory.TRANSPORT to 2,
                AppCategory.FINANCE to 1,
            ),
        ),
    )
}

@PreviewWrapper(RuStoreLikePreviewProvider::class)
@Preview(uiMode = UI_MODE_NIGHT_YES)
@Composable
fun CategoriesScreenPreview_Loading() {
    CategoriesScreen(
        uiState = CategoriesUiState.Loading,
    )
}

