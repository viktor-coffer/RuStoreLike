package com.viktor.rustorelike.data.installation

import com.viktor.rustorelike.domain.repositories.InstallRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class InstallModule {

    @Binds
    @Singleton
    abstract fun bindInstallRepository(impl: InstallRepositoryImpl): InstallRepository

    @Binds
    @Singleton
    abstract fun bindInstallStatusCallback(impl: InstallRepositoryImpl): InstallStatusCallback

    @Binds
    @Singleton
    abstract fun bindUninstallStatusCallback(impl: InstallRepositoryImpl): UninstallStatusCallback
}