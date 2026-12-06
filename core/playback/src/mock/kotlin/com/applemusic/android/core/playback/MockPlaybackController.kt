package com.applemusic.android.core.playback

import com.applemusic.android.core.model.AudioQuality
import com.applemusic.android.core.model.PlaybackSnapshot
import com.applemusic.android.core.model.PlaybackStatus
import com.applemusic.android.core.model.RepeatMode
import com.applemusic.android.core.model.Song
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@Singleton
class MockPlaybackController @Inject constructor() : PlaybackController {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tickerJob: Job? = null

    private val defaultSongs = listOf(
        Song("mock-1", "Midnight Resonance", "Luna & The Waves", "Glass Horizon", 214_000L, supportsLossless = true, supportsDolbyAtmos = true),
        Song("mock-2", "Velvet Skyline", "Kairo Vance", "Afterglow", 194_000L, supportsLossless = true, supportsDolbyAtmos = true),
        Song("mock-3", "Neon Rain (Spatial Mix)", "Sora Takahashi", "Tokyo Nocturne", 242_000L, supportsLossless = true, supportsDolbyAtmos = true),
    )

    private val _queue = MutableStateFlow(defaultSongs)
    override val queue: StateFlow<List<Song>> = _queue.asStateFlow()

    private var currentIndex: Int = 0

    private val _snapshot = MutableStateFlow(
        PlaybackSnapshot(
            currentSong = defaultSongs.first(),
            status = PlaybackStatus.Paused,
            positionMs = 42_000L,
            durationMs = defaultSongs.first().durationMs,
            activeAudioQuality = AudioQuality.Lossless,
            isAutoMixEnabled = true,
        ),
    )

    override val snapshot: StateFlow<PlaybackSnapshot> = _snapshot.asStateFlow()

    override fun playSong(song: Song) {
        val existingIndex = _queue.value.indexOfFirst { it.id == song.id }
        if (existingIndex >= 0) {
            currentIndex = existingIndex
        } else {
            _queue.update { listOf(song) + it }
            currentIndex = 0
        }
        startTrack(song)
    }

    override fun playQueue(songs: List<Song>, startIndex: Int) {
        if (songs.isEmpty()) return
        val safeIndex = startIndex.coerceIn(0, songs.lastIndex)
        _queue.value = songs
        currentIndex = safeIndex
        startTrack(songs[safeIndex])
    }

    override fun togglePlayPause() {
        val willPlay = _snapshot.value.status != PlaybackStatus.Playing
        _snapshot.update { current ->
            current.copy(status = if (willPlay) PlaybackStatus.Playing else PlaybackStatus.Paused)
        }
        if (willPlay) startTicker() else stopTicker()
    }

    override fun skipToNext() {
        val items = _queue.value
        if (items.isEmpty()) return
        val state = _snapshot.value
        val nextIndex = when {
            state.repeatMode == RepeatMode.One -> currentIndex
            state.isShuffleEnabled && items.size > 1 -> (items.indices - currentIndex).random()
            currentIndex + 1 < items.size -> currentIndex + 1
            state.repeatMode == RepeatMode.All -> 0
            else -> {
                stopTicker()
                _snapshot.update { it.copy(status = PlaybackStatus.Paused, positionMs = 0L) }
                return
            }
        }
        currentIndex = nextIndex
        startTrack(items[currentIndex])
    }

    override fun skipToPrevious() {
        val items = _queue.value
        if (items.isEmpty()) return
        if (_snapshot.value.positionMs > 3_000L) {
            seekTo(0L)
            return
        }
        currentIndex = if (currentIndex > 0) currentIndex - 1 else items.lastIndex
        startTrack(items[currentIndex])
    }

    override fun seekTo(positionMs: Long) {
        _snapshot.update { it.copy(positionMs = positionMs.coerceIn(0L, it.durationMs)) }
    }

    override fun setPreferredAudioQuality(quality: AudioQuality) {
        _snapshot.update { it.copy(activeAudioQuality = quality) }
    }

    override fun toggleShuffle() {
        _snapshot.update { it.copy(isShuffleEnabled = !it.isShuffleEnabled) }
    }

    override fun cycleRepeatMode() {
        _snapshot.update { current ->
            val next = when (current.repeatMode) {
                RepeatMode.Off -> RepeatMode.All
                RepeatMode.All -> RepeatMode.One
                RepeatMode.One -> RepeatMode.Off
            }
            current.copy(repeatMode = next)
        }
    }

    override fun toggleAutoMix() {
        _snapshot.update { it.copy(isAutoMixEnabled = !it.isAutoMixEnabled) }
    }

    override fun setVolume(volume: Float) {
        _snapshot.update { it.copy(volume = volume.coerceIn(0f, 1f)) }
    }

    private fun startTrack(song: Song) {
        _snapshot.update {
            it.copy(
                currentSong = song,
                status = PlaybackStatus.Playing,
                positionMs = 0L,
                durationMs = song.durationMs,
            )
        }
        startTicker()
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (isActive) {
                delay(TICK_INTERVAL_MS)
                val current = _snapshot.value
                if (current.status != PlaybackStatus.Playing) break
                val nextPos = current.positionMs + TICK_INTERVAL_MS
                if (current.durationMs > 0L && nextPos >= current.durationMs) {
                    skipToNext()
                } else {
                    _snapshot.update { it.copy(positionMs = nextPos) }
                }
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }

    private companion object {
        const val TICK_INTERVAL_MS = 500L
    }
}
