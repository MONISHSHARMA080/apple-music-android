package com.applemusic.android.core.playback.di

import com.applemusic.android.core.playback.MusicKitPlaybackController
import com.applemusic.android.core.playback.PlaybackController
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MusicKitPlaybackModule {
    @Binds
    @Singleton
    abstract fun bindPlaybackController(impl: MusicKitPlaybackController): PlaybackController
}
