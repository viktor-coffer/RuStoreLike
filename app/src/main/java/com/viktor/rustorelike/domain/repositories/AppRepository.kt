package com.viktor.rustorelike.domain.repositories

import com.viktor.rustorelike.domain.models.AppCategory
import com.viktor.rustorelike.domain.models.AppInfo

// TODO: Распотрошить этот интерфейс на несколько
interface AppRepository {
    // TODO: Сделать пагинацию (опционально)
    suspend fun getApp(id: String): AppInfo?
    suspend fun getAppsByCategory(category: AppCategory?): List<AppInfo>
    suspend fun getCategoryStats(): Map<AppCategory, Int>
    suspend fun searchApps(query: String): List<AppInfo>
    suspend fun getPopularApps(): List<AppInfo>
    suspend fun getSuggestions(query: String): List<String>
}
