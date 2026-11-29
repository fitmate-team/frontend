package com.fitmate.data.di

import com.fitmate.data.repository.IntegrationSettingsRepositoryImpl
import com.fitmate.domain.repository.IntegrationSettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class IntegrationSettingsModule {

    @Binds
    @Singleton
    abstract fun bindIntegrationSettingsRepository(
        impl: IntegrationSettingsRepositoryImpl
    ): IntegrationSettingsRepository
}