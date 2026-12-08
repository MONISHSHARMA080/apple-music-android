package com.applemusic.android.core.playback

import com.applemusic.android.core.model.AudioQuality
import com.applemusic.android.core.model.AutoMixEffectStyle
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

    private val defaultQueue = listOf(
        Song("mock-1", "Midnight Resonance", "Luna & The Waves", "Glass Horizon", 214_000L, supportsLossless = true, supportsDolbyAtmos = true),
        Song("mock-2", "Velvet Skyline", "Kairo Vance", "Afterglow", 194_000L, supportsLossless = true, supportsDolbyAtmos = true),
        Song("mock-3", "Neon Rain (Spatial Mix)", "Sora Takahashi", "Tokyo Nocturne", 242_000L, supportsLossless = true, supportsDolbyAtmos = true),
    )

    private val _snapshot = MutableStateFlow(
        PlaybackSnapshot(
            currentSong = defaultQueue.first(),
            queue = defaultQueue,
            currentIndex = 0,
            status = PlaybackStatus.Paused,
            positionMs = 42_000L,
            durationMs = defaultQueue.first().durationMs,
            activeAudioQuality = AudioQuality.Lossless,
            isAutoMixEnabled = true,
        ),
    )

    override val snapshot: StateFlow<PlaybackSnapshot> = _snapshot.asStateFlow()

    override fun playSong(song: Song) {
        val existingIndex = _snapshot.value.queue.indexOfFirst { it.id == song.id }
        if (existingIndex >= 0) {
            playQueue(_snapshot.value.queue, existingIndex, isAlbumPlayback = false)
        } else {
            val updatedQueue = listOf(song) + _snapshot.value.queue
            playQueue(updatedQueue, 0, isAlbumPlayback = false)
        }
    }

    override fun playQueue(songs: List<Song>, startIndex: Int, isAlbumPlayback: Boolean) {
        if (songs.isEmpty()) return
        val safeIndex = startIndex.coerceIn(0, songs.lastIndex)
        val song = songs[safeIndex]
        _snapshot.update {
            it.copy(
                currentSong = song,
                queue = songs,
                currentIndex = safeIndex,
                status = PlaybackStatus.Playing,
                positionMs = 0L,
                durationMs = song.durationMs,
                isAlbumPlayback = isAlbumPlayback,
            )
        }
        startTicker()
    }

    override fun playNext(song: Song) {
        _snapshot.update { current ->
            val mutable = current.queue.toMutableList()
            val insertIndex = (current.currentIndex + 1).coerceIn(0, mutable.size)
            mutable.add(insertIndex, song)
            current.copy(queue = mutable)
        }
    }

    override fun playLast(song: Song) {
        _snapshot.update { current ->
            current.copy(queue = current.queue + song)
        }
    }

    override fun togglePlayPause() {
        val nextPlaying = _snapshot.value.status != PlaybackStatus.Playing
        _snapshot.update { current ->
            current.copy(status = if (nextPlaying) PlaybackStatus.Playing else PlaybackStatus.Paused)
        }
        if (nextPlaying) startTicker() else stopTicker()
    }

    override fun skipToNext() {
        val current = _snapshot.value
        if (current.queue.isEmpty()) return
        val nextIndex = when {
            current.isShuffleEnabled && current.queue.size > 1 ->
                (current.queue.indices - current.currentIndex).random()
            current.currentIndex + 1 < current.queue.size ->
                current.currentIndex + 1
            else -> 0
        }
        val nextSong = current.queue[nextIndex]
        _snapshot.update {
            it.copy(
                currentSong = nextSong,
                currentIndex = nextIndex,
                positionMs = 0L,
                durationMs = nextSong.durationMs,
            )
        }
    }

    override fun skipToPrevious() {
        val current = _snapshot.value
        if (current.positionMs > 3_000L || current.queue.isEmpty()) {
            _snapshot.update { it.copy(positionMs = 0L) }
            return
        }
        val prevIndex = if (current.currentIndex > 0) current.currentIndex - 1 else current.queue.lastIndex
        val prevSong = current.queue[prevIndex]
        _snapshot.update {
            it.copy(
                currentSong = prevSong,
                currentIndex = prevIndex,
                positionMs = 0L,
                durationMs = prevSong.durationMs,
            )
        }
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

    override fun setAutoMixEffectStyle(style: AutoMixEffectStyle) {
        _snapshot.update { it.copy(autoMixEffectStyle = style) }
    }

    override fun setVolume(volume: Float) {
        _snapshot.update { it.copy(volume = volume.coerceIn(0f, 1f)) }
    }

    private fun startTicker() {
        if (tickerJob?.isActive == true) return
        tickerJob = scope.launch {
            while (isActive) {
                delay(1_000L)
                val current = _snapshot.value
                if (current.status != PlaybackStatus.Playing) break
                val nextPos = current.positionMs + 1_000L
                if (current.durationMs > 0L && nextPos >= current.durationMs) {
                    if (current.repeatMode == RepeatMode.One) {
                        _snapshot.update { it.copy(positionMs = 0L) }
                    } else {
                        skipToNext()
                    }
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
}
