package com.viktor.rustorelike.data.download

import com.viktor.rustorelike.domain.repositories.DownloadRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface DownloadDiModule {
    @Binds
    @Singleton
    fun bindsDownloadRepository(repository: DownloadRepositoryImpl): DownloadRepository
}
