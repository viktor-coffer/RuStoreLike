package com.viktor.rustorelike.data.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PreferenceRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : PreferenceRepository {
    override val isFirstLaunchFlow = dataStore.data
        .map { it[IS_FIRST_LAUNCH] ?: true }

    override suspend fun setFirstLaunchDone() {
        dataStore.edit { preferences -> preferences[IS_FIRST_LAUNCH] = false }
    }
    companion object {
        private val IS_FIRST_LAUNCH = booleanPreferencesKey("is_first_launch")
    }
}