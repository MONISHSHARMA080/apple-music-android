package com.applemusic.android.feature.nowplaying

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applemusic.android.core.auth.MusicAuthRepository
import com.applemusic.android.core.auth.MusicAuthState
import com.applemusic.android.core.data.UserPreferencesRepository
import com.applemusic.android.core.model.AudioQuality
import com.applemusic.android.core.model.LiquidGlassAppearance
import com.applemusic.android.core.model.PlaybackSnapshot
import com.applemusic.android.core.model.Song
import com.applemusic.android.core.model.UiThemeStyle
import com.applemusic.android.core.playback.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class NowPlayingOverlayMode {
    Artwork,
    Lyrics,
    UpNext,
}

data class LyricLine(
    val timestampMs: Long,
    val text: String,
)

@HiltViewModel
class NowPlayingViewModel @Inject constructor(
    private val playbackController: PlaybackController,
    private val preferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    val playbackSnapshot: StateFlow<PlaybackSnapshot> = playbackController.snapshot

    val upNext: StateFlow<List<Song>> = playbackController.snapshot
        .map { it.queue }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = playbackController.snapshot.value.queue,
        )

    val favoriteIds: StateFlow<Set<String>> = preferencesRepository.favoriteIds
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptySet(),
        )

    private val _overlayMode = MutableStateFlow(NowPlayingOverlayMode.Artwork)
    val overlayMode: StateFlow<NowPlayingOverlayMode> = _overlayMode.asStateFlow()

    val sampleLyrics: List<LyricLine> = listOf(
        LyricLine(0L, "Refracting light across the midnight glass"),
        LyricLine(24_000L, "Every frequency echoes in spatial sound"),
        LyricLine(48_000L, "City silhouettes dissolve into the bassline"),
        LyricLine(76_000L, "Hold the rhythm while the horizon glows"),
        LyricLine(108_000L, "Lossless clarity in every quiet breath"),
        LyricLine(142_000L, "Drift into the afterglow until dawn"),
    )

    fun toggleMode(target: NowPlayingOverlayMode) {
        _overlayMode.value = if (_overlayMode.value == target) {
            NowPlayingOverlayMode.Artwork
        } else {
            target
        }
    }

    fun toggleFavorite(songId: String) {
        viewModelScope.launch {
            preferencesRepository.toggleFavorite(songId)
        }
    }

    fun togglePlayPause() = playbackController.togglePlayPause()
    fun skipToNext() = playbackController.skipToNext()
    fun skipToPrevious() = playbackController.skipToPrevious()
    fun seekTo(positionMs: Long) = playbackController.seekTo(positionMs)
    fun toggleShuffle() = playbackController.toggleShuffle()
    fun cycleRepeatMode() = playbackController.cycleRepeatMode()
    fun toggleAutoMix() = playbackController.toggleAutoMix()
    fun setVolume(volume: Float) = playbackController.setVolume(volume)
    fun playFromQueue(song: Song) = playbackController.playSong(song)
}

@HiltViewModel
class AccountViewModel @Inject constructor(
    private val authRepository: MusicAuthRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val playbackController: PlaybackController,
) : ViewModel() {

    val authState: StateFlow<MusicAuthState> = authRepository.authState

    val preferredAudioQuality: StateFlow<AudioQuality> =
        preferencesRepository.preferredAudioQuality.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AudioQuality.Lossless,
        )

    val uiThemeStyle: StateFlow<UiThemeStyle> =
        preferencesRepository.uiThemeStyle.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiThemeStyle.LiquidGlass,
        )

    val liquidGlassAppearance: StateFlow<LiquidGlassAppearance> =
        preferencesRepository.liquidGlassAppearance.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LiquidGlassAppearance.Clear,
        )

    val soundCheckEnabled: StateFlow<Boolean> =
        preferencesRepository.soundCheckEnabled.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = true,
        )

    val animatedArtworkEnabled: StateFlow<Boolean> =
        preferencesRepository.animatedArtworkEnabled.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = true,
        )

    val reduceMotionEnabled: StateFlow<Boolean> =
        preferencesRepository.reduceMotionEnabled.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false,
        )

    fun selectAudioQuality(quality: AudioQuality) {
        viewModelScope.launch {
            preferencesRepository.setPreferredAudioQuality(quality)
            playbackController.setPreferredAudioQuality(quality)
        }
    }

    fun selectGlassAppearance(appearance: LiquidGlassAppearance) {
        viewModelScope.launch {
            preferencesRepository.setLiquidGlassAppearance(appearance)
        }
    }

    fun setSoundCheckEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setSoundCheckEnabled(enabled) }
    }

    fun setAnimatedArtworkEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setAnimatedArtworkEnabled(enabled) }
    }

    fun setReduceMotionEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setReduceMotionEnabled(enabled) }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
        }
    }
}
