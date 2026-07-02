package com.viktor.rustorelike.presentation.screens.screenshots

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.viktor.rustorelike.R
import com.viktor.rustorelike.presentation.components.ErrorScreen
import com.viktor.rustorelike.presentation.components.LoadingScreen
import com.viktor.rustorelike.presentation.utils.RuStoreLikePreviewLightDark

@Composable
fun ScreenshotsScreen(
    viewModel: ScreenshotsViewModel,
    initialPage: Int,
    onBack: () -> Unit,
) {
    // TODO: Подумать, возможно initialPage надо получать из uiState
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ScreenshotsScreen(
        uiState = uiState,
        initialPage = initialPage,
        onBack = onBack,
        onRetryLoadClick = viewModel::load,
    )
}

@Composable
fun ScreenshotsScreen(
    uiState: ScreenshotsUiState,
    initialPage: Int,
    onBack: () -> Unit,
    onRetryLoadClick: () -> Unit,
) {
    when (uiState) {
        ScreenshotsUiState.Loading -> LoadingScreen()
        is ScreenshotsUiState.Success -> ScreenshotsContent(
            screenshots = uiState.screenshotUrls,
            initialPage = initialPage,
            onBack = onBack,
        )
        is ScreenshotsUiState.Error -> ErrorScreen(
            message = uiState.message ?: "Возникла ошибка при загрузке скриншотов",
            onRetry = onRetryLoadClick,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenshotsContent(
    screenshots: List<String>,
    initialPage: Int,
    onBack: () -> Unit,
) {
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { screenshots.size },
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "${pagerState.currentPage + 1} из ${screenshots.size}",
                        color = Color.White,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color.Black,
                            contentColor = Color.White,
                        ),
                    ) {
                        Icon(
                            painterResource(R.drawable.rounded_arrow_back_24),
                            contentDescription = "Назад",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black,
                ),
            )
        },
        containerColor = Color.Black,
    ) { padding ->
        // TODO: Добавить сайп вверх чтобы вернуться на предыдущий экран (опционально)
        HorizontalPager(
            state = pagerState,
//            contentPadding = PaddingValues(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) { page ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = screenshots[page],
                    contentDescription = "Скриншот ${page + 1}",
                    modifier = Modifier
                        .fillMaxWidth(),
                    contentScale = ContentScale.Fit,
                )
            }
        }
    }
}

@RuStoreLikePreviewLightDark
@Composable
fun ScreenshotsContentPreview() {
    ScreenshotsContent(
        screenshots = List(5) { "" },
        initialPage = 0,
        onBack = {},
    )
}
