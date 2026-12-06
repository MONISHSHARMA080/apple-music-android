package com.applemusic.android.core.playback

import com.applemusic.android.core.model.AudioQuality
import com.applemusic.android.core.model.PlaybackStatus
import com.applemusic.android.core.model.Song
import org.junit.Assert.assertEquals
import org.junit.Test

class MockPlaybackControllerTest {

    @Test
    fun playSongUpdatesSnapshotAndTogglesPlayPause() {
        val controller = MockPlaybackController()
        val song = Song(
            id = "test-1",
            title = "Midnight Resonance",
            artistName = "Luna & The Waves",
            albumName = "Glass Horizon",
            durationMs = 200_000L,
        )

        controller.playSong(song)
        assertEquals(PlaybackStatus.Playing, controller.snapshot.value.status)
        assertEquals(song, controller.snapshot.value.currentSong)

        controller.togglePlayPause()
        assertEquals(PlaybackStatus.Paused, controller.snapshot.value.status)
    }

    @Test
    fun seekToClampsWithinDurationAndQualityUpdates() {
        val controller = MockPlaybackController()
        controller.seekTo(999_999L)
        assertEquals(controller.snapshot.value.durationMs, controller.snapshot.value.positionMs)

        controller.seekTo(-50L)
        assertEquals(0L, controller.snapshot.value.positionMs)

        controller.setPreferredAudioQuality(AudioQuality.DolbyAtmos)
        assertEquals(AudioQuality.DolbyAtmos, controller.snapshot.value.activeAudioQuality)
    }
}
