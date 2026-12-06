package com.applemusic.android.core.auth.di

import com.apple.android.sdk.authentication.TokenProvider
import com.applemusic.android.core.auth.MusicAuthRepository
import com.applemusic.android.core.auth.MusicKitAuthRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MusicKitAuthModule {
    @Binds
    @Singleton
    abstract fun bindMusicAuthRepository(impl: MusicKitAuthRepository): MusicAuthRepository

    @Binds
    @Singleton
    abstract fun bindTokenProvider(impl: MusicKitAuthRepository): TokenProvider
}
