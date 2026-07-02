package com.viktor.rustorelike.presentation.screens.details

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import coil3.compose.AsyncImage
import com.viktor.rustorelike.R
import com.viktor.rustorelike.domain.models.AppInfo
import com.viktor.rustorelike.domain.models.AppInstallationState
import com.viktor.rustorelike.presentation.components.ErrorScreen
import com.viktor.rustorelike.presentation.components.LoadingScreen
import com.viktor.rustorelike.presentation.utils.PreviewData
import com.viktor.rustorelike.presentation.utils.RuStoreLikePreviewLightDark
import com.viktor.rustorelike.presentation.utils.uiProgress

@Composable
fun AppDetailsScreen(
    viewModel: AppDetailsViewModel,
    onInstallClick: (appId: String) -> Unit,
    onOpenClick: (String) -> Unit,
    onBack: () -> Unit,
    onScreenshotClick: (index: Int) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val lifecycle = LocalLifecycleOwner.current
    LaunchedEffect(viewModel.uiEventFlow) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.uiEventFlow.collect { event ->
                when (event) {
                    AppDetailsUiEvent.RefreshFailed -> {
                        snackbarHostState.showSnackbar("Не удалось обновить данные")
                    }
                }
            }
        }
    }

    AppDetailsScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onInstallClick = onInstallClick,
        onBack = onBack,
        onRefresh = viewModel::refresh,
        onRetryLoadClick = viewModel::load,
        onScreenshotClick = onScreenshotClick,
        onUninstallClick = { viewModel.onUninstallClick() },
        onOpenClick = onOpenClick,
    )
}

@Composable
private fun AppDetailsScreen(
    uiState: AppDetailsUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onInstallClick: (appId: String) -> Unit,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onRetryLoadClick: () -> Unit = {},
    onScreenshotClick: (index: Int) -> Unit,
    onUninstallClick: (String) -> Unit,
    onOpenClick: (String) -> Unit,
) {
    when (uiState) {
        is AppDetailsUiState.Loading -> {
            LoadingScreen()
        }
        is AppDetailsUiState.Success -> {
            AppDetailsContent(
                app = uiState.app,
                snackbarHostState = snackbarHostState,
                installationState = uiState.installationState,
                isRefreshing = uiState.isRefreshing,
                onInstallClick = onInstallClick,
                onBack = onBack,
                onRefresh = onRefresh,
                onScreenshotClick = onScreenshotClick,
                onUninstallClick = onUninstallClick,
                onOpenClick = onOpenClick,
            )
        }
        is AppDetailsUiState.Error -> {
            ErrorScreen(
                message = uiState.message ?: "Не удалось загрузить данные",
                onRetry = onRetryLoadClick,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppDetailsContent(
    app: AppInfo,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    installationState: AppInstallationState = AppInstallationState.Idle,
    isRefreshing: Boolean = false,
    onInstallClick: (appId: String) -> Unit = {},
    onBack: () -> Unit = {},
    onRefresh: () -> Unit = {},
    onScreenshotClick: (index: Int) -> Unit = {},
    onUninstallClick: (String) -> Unit = {},
    onOpenClick: (String) -> Unit = {},
) {
    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
                    .padding(4.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.wrapContentWidth(),
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.onBackground,
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
                ) {
                    Icon(
                        painterResource(R.drawable.rounded_arrow_back_24),
                        contentDescription = "Назад",
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.padding(padding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 4.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AsyncImage(
                        model = app.iconUrl,
                        contentDescription = app.name,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = app.name,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = app.developer,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                Text(
                                    text = app.category.title,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = app.ageRating,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Install Button
                InstallActionButton(
                    app = app,
                    installationState = installationState,
                    onInstallClick = onInstallClick,
                    onUninstallClick = onUninstallClick,
                    onOpenClick = onOpenClick,
                )
                if (installationState == AppInstallationState.Installed) {
                    TextButton(
                        onClick = { onUninstallClick(app.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(48.dp),
                    ) {
                        Text("Удалить")
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Screenshots Horizontal List
                if (app.screenshotUrls.isNotEmpty()) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        itemsIndexed(app.screenshotUrls) { index, screenshotUrl ->
                            // TODO: Подумать, что делать если картинка странного размера
                            AsyncImage(
                                model = screenshotUrl,
                                contentDescription = "Скриншот ${index + 1}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(200.dp)
                                    .height(300.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { onScreenshotClick(index) },
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }

                // Full Description
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "О приложении",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    // TODO: Подумать, что делать если описание слишком длинное
                    Text(
                        text = app.fullDescription,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun InstallActionButton(
    app: AppInfo,
    installationState: AppInstallationState,
    onInstallClick: (String) -> Unit,
    onUninstallClick: (String) -> Unit,
    onOpenClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isBusy = installationState is AppInstallationState.Downloading ||
            installationState is AppInstallationState.Installing ||
            installationState == AppInstallationState.AwaitingConfirmation ||
            installationState == AppInstallationState.Uninstalling ||
            installationState == AppInstallationState.Cancelled

    Button(
        onClick = {
            when (installationState) {
                AppInstallationState.Idle,
                AppInstallationState.Cancelled,
                is AppInstallationState.Failure,
                    -> onInstallClick(app.id)

                AppInstallationState.Installed -> onOpenClick(app.apk.packageName)

                else -> Unit // busy states — клик игнорируется
            }
        },
        enabled = !isBusy,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(48.dp),
        shape = RoundedCornerShape(12.dp),
    ) {
        val buttonText = when (installationState) {
            AppInstallationState.Idle -> "Установить"
            AppInstallationState.AwaitingConfirmation -> "Ожидание подтверждения"
            AppInstallationState.Cancelled -> "Отменяется..."
            is AppInstallationState.Downloading -> "Загрузка: ${installationState.uiProgress}%"
            is AppInstallationState.Failure -> "Ошибка"
            is AppInstallationState.Installing -> "Установка: ${installationState.uiProgress}%"
            AppInstallationState.Installed -> "Открыть"
            AppInstallationState.Uninstalling -> "Удаление..."
        }
        Text(text = buttonText, style = MaterialTheme.typography.titleLarge)
    }
}

@RuStoreLikePreviewLightDark
@Composable
fun AppDetailsContentPreview() {
    AppDetailsContent(
        app = PreviewData.apps[0],
    )
}


