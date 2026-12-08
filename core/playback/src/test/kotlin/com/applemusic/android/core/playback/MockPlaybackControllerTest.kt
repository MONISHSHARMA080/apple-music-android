package com.applemusic.android.core.playback

import com.applemusic.android.core.model.AudioQuality
import com.applemusic.android.core.model.AutoMixEffectStyle
import com.applemusic.android.core.model.PlaybackStatus
import com.applemusic.android.core.model.RepeatMode
import com.applemusic.android.core.model.Song
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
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
        assertTrue(controller.snapshot.value.isAutoMixEffectivelyActive)

        controller.skipToNext()
        assertEquals(song2, controller.snapshot.value.currentSong)

        controller.togglePlayPause()
        assertEquals(PlaybackStatus.Paused, controller.snapshot.value.status)
    }

    @Test
    fun shuffleSkipAvoidsRepeatingCurrentTrack() {
        val controller = MockPlaybackController()
        val tracks = listOf(
            Song("s1", "One", "Artist", "Album", 180_000L),
            Song("s2", "Two", "Artist", "Album", 180_000L),
            Song("s3", "Three", "Artist", "Album", 180_000L),
        )
        controller.playQueue(tracks, startIndex = 0)
        controller.toggleShuffle()
        controller.skipToNext()

        assertNotEquals("s1", controller.snapshot.value.currentSong?.id)
    }

    @Test
    fun albumPlaybackDisablesAutoMixByDefaultPerIos27() {
        val controller = MockPlaybackController()
        val song = Song("alb-1", "Track 1", "Luna", "Glass Horizon", 210_000L)

        controller.playQueue(listOf(song), startIndex = 0, isAlbumPlayback = true)
        assertTrue(controller.snapshot.value.isAlbumPlayback)
        assertFalse(controller.snapshot.value.isAutoMixEffectivelyActive)

        controller.setAutoMixEffectStyle(AutoMixEffectStyle.LoopAndReverb)
        assertEquals(AutoMixEffectStyle.LoopAndReverb, controller.snapshot.value.autoMixEffectStyle)
    }

    @Test
    fun playNextAndPlayLastMutateQueueInOrder() {
        val controller = MockPlaybackController()
        val song1 = Song("q1", "First", "Artist", "Album", 180_000L)
        val song2 = Song("q2", "Second", "Artist", "Album", 180_000L)
        val nextSong = Song("q-next", "Up Next", "Artist", "Album", 180_000L)
        val lastSong = Song("q-last", "At End", "Artist", "Album", 180_000L)

        controller.playQueue(listOf(song1, song2), startIndex = 0)
        controller.playNext(nextSong)
        controller.playLast(lastSong)

        assertEquals(listOf("q1", "q-next", "q2", "q-last"), controller.snapshot.value.queue.map { it.id })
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
