package com.applemusic.android.core.data.di

import com.applemusic.android.core.data.DefaultMusicCatalogRepository
import com.applemusic.android.core.data.MusicCatalogRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds
    @Singleton
    abstract fun bindMusicCatalogRepository(
        impl: DefaultMusicCatalogRepository,
    ): MusicCatalogRepository
}
