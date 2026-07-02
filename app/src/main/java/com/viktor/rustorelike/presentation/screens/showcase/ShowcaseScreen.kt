package com.viktor.rustorelike.presentation.screens.showcase

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.viktor.rustorelike.R
import com.viktor.rustorelike.domain.models.AppCategory
import com.viktor.rustorelike.domain.models.AppInfo
import com.viktor.rustorelike.presentation.components.AppItem
import com.viktor.rustorelike.presentation.components.ErrorScreen
import com.viktor.rustorelike.presentation.components.LoadingScreen
import com.viktor.rustorelike.presentation.screens.details.AppDetailsUiEvent
import com.viktor.rustorelike.presentation.theme.RuStoreTheme
import com.viktor.rustorelike.presentation.utils.CoilPreviewColorPlaceholder
import com.viktor.rustorelike.presentation.utils.PreviewData

@Composable
fun ShowcaseScreen(
    viewModel: ShowcaseViewModel,
    onAppClick: (String) -> Unit,
    onAllCategoriesClick: () -> Unit,
    onSearchClick: () -> Unit,
    onBackClick: (() -> Unit)?,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    val lifecycle = LocalLifecycleOwner.current
    LaunchedEffect(viewModel.uiEventFlow) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.uiEventFlow.collect { event ->
                when (event) {
                    ShowcaseUiEvent.RefreshFailed -> {
                        snackbarHostState.showSnackbar("Не удалось обновить данные")
                    }
                }
            }
        }
    }
    ShowcaseScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onAppClick = onAppClick,
        onAllCategoriesClick = onAllCategoriesClick,
        onSearchClick = onSearchClick,
        onRetryLoadClick = viewModel::load,
        onRefreshClick = viewModel::refresh,
        onBackClick = onBackClick,
    )
}

@Composable
fun ShowcaseScreen(
    uiState: ShowcaseUiState,
    snackbarHostState: SnackbarHostState,
    onAppClick: (String) -> Unit,
    onAllCategoriesClick: () -> Unit,
    onSearchClick: () -> Unit,
    onRetryLoadClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onBackClick: (() -> Unit)?,
) {
    when (uiState) {
        ShowcaseUiState.Loading -> LoadingScreen()
        is ShowcaseUiState.Success -> ShowcaseContent(
            categoryFilter = uiState.categoryFilter,
            apps = uiState.apps,
            isRefreshing = uiState.isRefreshing,
            snackbarHostState = snackbarHostState,
            onAppClick = onAppClick,
            onAllCategoriesClick = onAllCategoriesClick,
            onSearchClick = onSearchClick,
            onRefreshClick = onRefreshClick,
            onBackClick = onBackClick,
        )

        is ShowcaseUiState.Error -> ErrorScreen(
            uiState.message ?: "Возникла ошибка",
            onRetry = onRetryLoadClick,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShowcaseContent(
    categoryFilter: AppCategory? = null,
    apps: List<AppInfo>,
    isRefreshing: Boolean = false,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onAppClick: (String) -> Unit = {},
    onAllCategoriesClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onRefreshClick: () -> Unit = {},
    onBackClick: (() -> Unit)? = {},
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = categoryFilter?.title ?: "Витрина",
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    if (onBackClick != null) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                painterResource(R.drawable.rounded_arrow_back_24),
                                contentDescription = "Назад",
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onSearchClick) {
                        Icon(painterResource(R.drawable.search_24), contentDescription = "Поиск")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefreshClick,
            modifier = Modifier
                .padding(padding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
            ) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    items(apps) { app ->
                        AppItem(app = app, onClick = { onAppClick(app.id) })
                    }
                }

                if (categoryFilter == null) {
                    Button(
                        onClick = onAllCategoriesClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                        ),
                    ) {
                        Text("Все категории", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
fun ShowcaseContentPreview() {
    RuStoreTheme {
        CoilPreviewColorPlaceholder {
            ShowcaseContent(
                apps = PreviewData.apps.take(10),
                categoryFilter = null,
            )
        }
    }
}

