package com.applemusic.android.core.playback

import com.applemusic.android.core.model.AudioQuality
import com.applemusic.android.core.model.PlaybackSnapshot
import com.applemusic.android.core.model.PlaybackStatus
import com.applemusic.android.core.model.Song
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Singleton
class MockPlaybackController @Inject constructor() : PlaybackController {
    private val _snapshot = MutableStateFlow(
        PlaybackSnapshot(
            currentSong = Song(
                id = "mock-1",
                title = "Not Playing",
                artistName = "Apple Music",
                albumName = "Liquid Glass Preview",
                durationMs = 214_000L,
                supportsLossless = true,
                supportsDolbyAtmos = true,
            ),
            status = PlaybackStatus.Paused,
            positionMs = 42_000L,
            durationMs = 214_000L,
            activeAudioQuality = AudioQuality.Lossless,
        ),
    )

    override val snapshot: StateFlow<PlaybackSnapshot> = _snapshot.asStateFlow()

    override fun playSong(song: Song) {
        _snapshot.update {
            it.copy(
                currentSong = song,
                status = PlaybackStatus.Playing,
                positionMs = 0L,
                durationMs = song.durationMs,
            )
        }
    }

    override fun togglePlayPause() {
        _snapshot.update { current ->
            val nextStatus = if (current.status == PlaybackStatus.Playing) {
                PlaybackStatus.Paused
            } else {
                PlaybackStatus.Playing
            }
            current.copy(status = nextStatus)
        }
    }

    override fun skipToNext() = Unit
    override fun skipToPrevious() = Unit

    override fun seekTo(positionMs: Long) {
        _snapshot.update { it.copy(positionMs = positionMs.coerceIn(0L, it.durationMs)) }
    }

    override fun setPreferredAudioQuality(quality: AudioQuality) {
        _snapshot.update { it.copy(activeAudioQuality = quality) }
    }
}
