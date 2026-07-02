package com.viktor.rustorelike.data.apps

import com.viktor.rustorelike.domain.models.AppCategory
import com.viktor.rustorelike.domain.models.AppInfo
import com.viktor.rustorelike.domain.repositories.AppRepository
import com.viktor.rustorelike.utils.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AppRepositoryImpl @Inject constructor(
    private val localSource: AppLocalDataSource,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
) : AppRepository {
    override suspend fun getApp(id: String): AppInfo? = withContext(dispatcher) {
        localSource.getApp(id)
    }

    override suspend fun getAppsByCategory(category: AppCategory?): List<AppInfo> =
        withContext(dispatcher) {
            localSource.getAppsByCategory(category)
        }

    override suspend fun getCategoryStats(): Map<AppCategory, Int> = withContext(dispatcher) {
        localSource.getCategoryStats()
    }

    override suspend fun searchApps(query: String): List<AppInfo> = withContext(dispatcher) {
        localSource.searchApps(query)
    }

    override suspend fun getPopularApps(): List<AppInfo> = withContext(dispatcher) {
        localSource.getPopularApps()
    }

    override suspend fun getSuggestions(query: String): List<String> = withContext(dispatcher) {
        localSource.getSuggestions(query)
    }
}