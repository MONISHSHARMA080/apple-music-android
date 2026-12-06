package com.applemusic.android.core.auth.di

import com.applemusic.android.core.auth.MockMusicAuthRepository
import com.applemusic.android.core.auth.MusicAuthRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MockAuthModule {
    @Binds
    @Singleton
    abstract fun bindMusicAuthRepository(impl: MockMusicAuthRepository): MusicAuthRepository
}
