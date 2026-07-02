package com.viktor.rustorelike.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.viktor.rustorelike.domain.models.AppCategory
import kotlinx.serialization.Serializable
import kotlinx.serialization.serializer

@Serializable
sealed class RSLNavKey : NavKey {
    @Serializable
    object Onboarding : RSLNavKey()

    @Serializable
    data class Showcase(val categoryFilter: AppCategory? = null, val hasBackButton: Boolean = true) : RSLNavKey()

    @Serializable
    data class AppDetails(val appId: String) : RSLNavKey()

    @Serializable
    data class FullscreenScreenshots(val appId: String, val initialPage: Int) : RSLNavKey()

    @Serializable
    object Categories : RSLNavKey()

    @Serializable
    object Search : RSLNavKey()
}

@Composable
fun rememberRSLNavBackStack(vararg elements: RSLNavKey): NavBackStack<RSLNavKey> {
    return rememberSerializable(serializer = serializer()) {
        NavBackStack(*elements)
    }
}

