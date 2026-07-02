package com.viktor.rustorelike.presentation.navigation

import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.viktor.rustorelike.presentation.screens.categories.CategoriesScreen
import com.viktor.rustorelike.presentation.screens.details.AppDetailsScreen
import com.viktor.rustorelike.presentation.screens.details.AppDetailsViewModel
import com.viktor.rustorelike.presentation.screens.onboarding.OnboardingScreen
import com.viktor.rustorelike.presentation.screens.screenshots.ScreenshotsScreen
import com.viktor.rustorelike.presentation.screens.screenshots.ScreenshotsViewModel
import com.viktor.rustorelike.presentation.screens.search.SearchScreen
import com.viktor.rustorelike.presentation.screens.showcase.ShowcaseScreen
import com.viktor.rustorelike.presentation.screens.showcase.ShowcaseViewModel

@Composable
fun NavigatedApp(
    mainViewModel: MainViewModel = hiltViewModel(),
    onDownloadClick: (appId: String) -> Unit,
    onOpenClick: (String) -> Unit,
) {
    val firstLaunchState by mainViewModel.isFirstLaunchFlow.collectAsStateWithLifecycle()

    if (firstLaunchState == null) return

    val backStack = rememberRSLNavBackStack(
        if (firstLaunchState == true) RSLNavKey.Onboarding else RSLNavKey.Showcase(hasBackButton = false),
    )

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        transitionSpec = {
            slideInHorizontally(initialOffsetX = { it }) + fadeIn() togetherWith
                    slideOutHorizontally(targetOffsetX = { -it }) + fadeOut() using SizeTransform(
                clip = false,
            )
        },
        popTransitionSpec = {
            slideInHorizontally(initialOffsetX = { -it }) + fadeIn() togetherWith
                    slideOutHorizontally(targetOffsetX = { it }) + fadeOut() using SizeTransform(
                clip = false,
            )
        },
        entryProvider = entryProvider {
            entry<RSLNavKey.Onboarding> {
                OnboardingScreen(
                    onNavigateToMain = {
                        mainViewModel.setFirstLaunchDone()
                        backStack.add(RSLNavKey.Showcase(hasBackButton = false))
                        backStack.removeAt(backStack.lastIndex - 1)
                    },
                )
            }
            entry<RSLNavKey.Showcase> { key ->
                ShowcaseScreen(
                    viewModel = hiltViewModel { factory: ShowcaseViewModel.Factory ->
                        factory.create(key.categoryFilter)
                    },
                    onAppClick = { appId -> backStack.add(RSLNavKey.AppDetails(appId)) },
                    onAllCategoriesClick = { backStack.add(RSLNavKey.Categories) },
                    onSearchClick = { backStack.add(RSLNavKey.Search) },
                    onBackClick = if (key.hasBackButton) {
                        { backStack.removeLastOrNull() }
                    } else null,
                )
            }
            entry<RSLNavKey.AppDetails> { key ->
                AppDetailsScreen(
                    viewModel = hiltViewModel { factory: AppDetailsViewModel.Factory ->
                        factory.create(key.appId)
                    },
                    onInstallClick = onDownloadClick,
                    onScreenshotClick = { index ->
                        backStack.add(RSLNavKey.FullscreenScreenshots(key.appId, index))
                    },
                    onBack = { backStack.removeLastOrNull() },
                    onOpenClick = onOpenClick,
                )
            }
            entry<RSLNavKey.FullscreenScreenshots> { key ->
                ScreenshotsScreen(
                    viewModel = hiltViewModel { factory: ScreenshotsViewModel.Factory ->
                        factory.create(key.appId)
                    },
                    initialPage = key.initialPage,
                    onBack = { backStack.removeLastOrNull() },
                )
            }
            entry<RSLNavKey.Categories> {
                CategoriesScreen(
                    viewModel = hiltViewModel(),
                    onCategoryClick = { category ->
                        backStack.add(RSLNavKey.Showcase(category))
                    },
                    onBack = { backStack.removeLastOrNull() },
                )
            }
            entry<RSLNavKey.Search> {
                SearchScreen(
                    viewModel = hiltViewModel(),
                    onAppClick = { appId ->
                        backStack.add(RSLNavKey.AppDetails(appId))
                    },
                    onBack = { backStack.removeLastOrNull() },
                )
            }
        },
    )
}