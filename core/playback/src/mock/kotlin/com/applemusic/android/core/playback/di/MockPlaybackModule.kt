package com.applemusic.android.core.playback.di

import com.applemusic.android.core.playback.MockPlaybackController
import com.applemusic.android.core.playback.PlaybackController
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MockPlaybackModule {
    @Binds
    @Singleton
    abstract fun bindPlaybackController(impl: MockPlaybackController): PlaybackController
}
