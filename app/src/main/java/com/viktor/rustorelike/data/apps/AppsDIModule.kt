package com.viktor.rustorelike.data.apps

import com.viktor.rustorelike.domain.repositories.AppRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface AppsDIModule {
    @Binds
    @Singleton
    fun bindsAppRepository(repository: AppRepositoryImpl): AppRepository
}