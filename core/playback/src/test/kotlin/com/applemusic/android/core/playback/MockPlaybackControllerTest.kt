package com.applemusic.android.core.playback

import com.applemusic.android.core.model.AudioQuality
import com.applemusic.android.core.model.PlaybackStatus
import com.applemusic.android.core.model.RepeatMode
import com.applemusic.android.core.model.Song
import org.junit.Assert.assertEquals
import org.junit.Test

class MockPlaybackControllerTest {

    @Test
    fun playQueueAndSkipNextPreviousWorkCorrectly() {
        val controller = MockPlaybackController()
        val tracks = listOf(
            Song("t1", "Track One", "Artist A", "Album A", 200_000L),
            Song("t2", "Track Two", "Artist A", "Album A", 180_000L),
            Song("t3", "Track Three", "Artist A", "Album A", 210_000L),
        )

        controller.playQueue(tracks, startIndex = 0)
        assertEquals("t1", controller.snapshot.value.currentSong?.id)
        assertEquals(PlaybackStatus.Playing, controller.snapshot.value.status)

        controller.skipToNext()
        assertEquals("t2", controller.snapshot.value.currentSong?.id)

        controller.skipToPrevious()
        assertEquals("t1", controller.snapshot.value.currentSong?.id)

        controller.togglePlayPause()
        assertEquals(PlaybackStatus.Paused, controller.snapshot.value.status)
    }

    @Test
    fun repeatOneKeepsCurrentTrackAndSeekClamps() {
        val controller = MockPlaybackController()
        controller.cycleRepeatMode() // All
        controller.cycleRepeatMode() // One
        assertEquals(RepeatMode.One, controller.snapshot.value.repeatMode)

        val currentId = controller.snapshot.value.currentSong?.id
        controller.skipToNext()
        assertEquals(currentId, controller.snapshot.value.currentSong?.id)

        controller.seekTo(999_999L)
        assertEquals(controller.snapshot.value.durationMs, controller.snapshot.value.positionMs)

        controller.seekTo(-50L)
        assertEquals(0L, controller.snapshot.value.positionMs)

        controller.setPreferredAudioQuality(AudioQuality.DolbyAtmos)
        assertEquals(AudioQuality.DolbyAtmos, controller.snapshot.value.activeAudioQuality)
    }
}
