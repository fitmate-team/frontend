package com.fitmate.data.di

import android.content.Context
import com.fitmate.data.local.watch.WatchLocalDao
import com.fitmate.data.local.watch.WatchLocalDatabase
import com.fitmate.data.repository.WatchRepositoryImpl
import com.fitmate.domain.repository.WatchRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// 갤럭시 워치 연동 (워치 데이터 로컬 DB)
@Module
@InstallIn(SingletonComponent::class)
object WatchDatabaseModule {

    @Provides
    @Singleton
    fun provideWatchLocalDatabase(@ApplicationContext context: Context): WatchLocalDatabase =
        WatchLocalDatabase.create(context)

    @Provides
    fun provideWatchLocalDao(database: WatchLocalDatabase): WatchLocalDao = database.dao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class WatchRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindWatchRepository(impl: WatchRepositoryImpl): WatchRepository
}
