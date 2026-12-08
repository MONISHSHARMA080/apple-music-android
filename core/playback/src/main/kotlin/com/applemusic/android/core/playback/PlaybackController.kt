package com.applemusic.android.core.playback

import com.applemusic.android.core.model.AudioQuality
import com.applemusic.android.core.model.AutoMixEffectStyle
import com.applemusic.android.core.model.PlaybackSnapshot
import com.applemusic.android.core.model.Song
import kotlinx.coroutines.flow.StateFlow

interface PlaybackController {
    val snapshot: StateFlow<PlaybackSnapshot>

    fun playSong(song: Song)
    fun playQueue(songs: List<Song>, startIndex: Int = 0, isAlbumPlayback: Boolean = false)
    fun playNext(song: Song)
    fun playLast(song: Song)
    fun togglePlayPause()
    fun skipToNext()
    fun skipToPrevious()
    fun seekTo(positionMs: Long)
    fun setPreferredAudioQuality(quality: AudioQuality)
    fun toggleShuffle()
    fun cycleRepeatMode()
    fun toggleAutoMix()
    fun setAutoMixEffectStyle(style: AutoMixEffectStyle)
    fun setVolume(volume: Float)
}
