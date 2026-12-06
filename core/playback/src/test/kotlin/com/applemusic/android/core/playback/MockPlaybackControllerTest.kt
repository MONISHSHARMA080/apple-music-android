package com.applemusic.android.core.playback

import com.applemusic.android.core.model.AudioQuality
import com.applemusic.android.core.model.PlaybackStatus
import com.applemusic.android.core.model.RepeatMode
import com.applemusic.android.core.model.Song
import org.junit.Assert.assertEquals
import org.junit.Test

class MockPlaybackControllerTest {

    @Test
    fun playQueueUpdatesSnapshotAndSkipsTracks() {
        val controller = MockPlaybackController()
        val song1 = Song("test-1", "Midnight Resonance", "Luna & The Waves", "Glass Horizon", 200_000L)
        val song2 = Song("test-2", "Velvet Skyline", "Kairo Vance", "Afterglow", 190_000L)

        controller.playQueue(listOf(song1, song2), startIndex = 0)
        assertEquals(PlaybackStatus.Playing, controller.snapshot.value.status)
        assertEquals(song1, controller.snapshot.value.currentSong)

        controller.skipToNext()
        assertEquals(song2, controller.snapshot.value.currentSong)

        controller.togglePlayPause()
        assertEquals(PlaybackStatus.Paused, controller.snapshot.value.status)
    }

    @Test
    fun seekToClampsAndModesToggleCleanly() {
        val controller = MockPlaybackController()
        controller.seekTo(999_999L)
        assertEquals(controller.snapshot.value.durationMs, controller.snapshot.value.positionMs)

        controller.seekTo(-50L)
        assertEquals(0L, controller.snapshot.value.positionMs)

        controller.setPreferredAudioQuality(AudioQuality.DolbyAtmos)
        assertEquals(AudioQuality.DolbyAtmos, controller.snapshot.value.activeAudioQuality)

        controller.cycleRepeatMode()
        assertEquals(RepeatMode.All, controller.snapshot.value.repeatMode)
        controller.cycleRepeatMode()
        assertEquals(RepeatMode.One, controller.snapshot.value.repeatMode)
    }
}
