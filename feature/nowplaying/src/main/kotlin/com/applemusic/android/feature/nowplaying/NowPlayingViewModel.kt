package com.applemusic.android.feature.nowplaying

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applemusic.android.core.auth.MusicAuthRepository
import com.applemusic.android.core.auth.MusicAuthState
import com.applemusic.android.core.data.MusicCatalogRepository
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
    private val catalogRepository: MusicCatalogRepository,
) : ViewModel() {

    val playbackSnapshot: StateFlow<PlaybackSnapshot> = playbackController.snapshot

    private val _overlayMode = MutableStateFlow(NowPlayingOverlayMode.Artwork)
    val overlayMode: StateFlow<NowPlayingOverlayMode> = _overlayMode.asStateFlow()

    private val _upNext = MutableStateFlow<List<Song>>(emptyList())
    val upNext: StateFlow<List<Song>> = _upNext.asStateFlow()

    val sampleLyrics: List<LyricLine> = listOf(
        LyricLine(0L, "Refracting light across the midnight glass"),
        LyricLine(24_000L, "Every frequency echoes in spatial sound"),
        LyricLine(48_000L, "City silhouettes dissolve into the bassline"),
        LyricLine(76_000L, "Hold the rhythm while the horizon glows"),
        LyricLine(108_000L, "Lossless clarity in every quiet breath"),
        LyricLine(142_000L, "Drift into the afterglow until dawn"),
    )

    init {
        viewModelScope.launch {
            _upNext.value = catalogRepository.loadNewTabFeed().topSongs
        }
    }

    fun toggleMode(target: NowPlayingOverlayMode) {
        _overlayMode.value = if (_overlayMode.value == target) {
            NowPlayingOverlayMode.Artwork
        } else {
            target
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

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
        }
    }
}
