package com.viktor.rustorelike.data.prefs

import kotlinx.coroutines.flow.Flow

interface PreferenceRepository {
    val isFirstLaunchFlow: Flow<Boolean>

    suspend fun setFirstLaunchDone(): Unit
}