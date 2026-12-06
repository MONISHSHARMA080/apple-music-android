package com.applemusic.android.di

import com.applemusic.android.BuildConfig
import com.applemusic.android.core.auth.MusicAuthRepository
import com.applemusic.android.core.auth.MusicAuthState
import com.applemusic.android.core.network.AppleMusicApiClient
import com.applemusic.android.core.network.AppleMusicTokenSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppBridgeModule {

    @Provides
    @Singleton
    @Named("apple_music_developer_token")
    fun provideDeveloperToken(): String = BuildConfig.APPLE_MUSIC_DEVELOPER_TOKEN

    @Provides
    @Singleton
    fun provideAppleMusicTokenSource(
        authRepository: MusicAuthRepository,
        @Named("apple_music_developer_token") developerToken: String,
    ): AppleMusicTokenSource = object : AppleMusicTokenSource {
        override suspend fun developerToken(): String? =
            (authRepository.authState.value as? MusicAuthState.Authorized)?.developerToken
                ?: developerToken.takeIf { it.isNotBlank() }

        override suspend fun musicUserToken(): String? =
            (authRepository.authState.value as? MusicAuthState.Authorized)?.musicUserToken
    }

    @Provides
    @Singleton
    fun provideAppleMusicApiClient(
        tokenSource: AppleMusicTokenSource,
    ): AppleMusicApiClient = AppleMusicApiClient(tokenSource)
}
