package com.applemusic.android.feature.nowplaying

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applemusic.android.core.auth.MusicAuthRepository
import com.applemusic.android.core.auth.MusicAuthState
import com.applemusic.android.core.data.MusicCatalogRepository
import com.applemusic.android.core.data.UserPreferencesRepository
import com.applemusic.android.core.model.AudioQuality
import com.applemusic.android.core.model.AutoMixEffectStyle
import com.applemusic.android.core.model.LiquidGlassConfig
import com.applemusic.android.core.model.LyricLine
import com.applemusic.android.core.model.PlaybackSnapshot
import com.applemusic.android.core.model.Song
import com.applemusic.android.core.model.UiThemeStyle
import com.applemusic.android.core.playback.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class NowPlayingOverlayMode {
    Artwork,
    Lyrics,
    UpNext,
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class NowPlayingViewModel @Inject constructor(
    private val playbackController: PlaybackController,
    private val catalogRepository: MusicCatalogRepository,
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

    val lyrics: StateFlow<List<LyricLine>> = playbackController.snapshot
        .map { it.currentSong?.id.orEmpty() }
        .distinctUntilChanged()
        .mapLatest { songId ->
            if (songId.isBlank()) emptyList() else catalogRepository.loadSongLyrics(songId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val favoriteIds: StateFlow<Set<String>> = preferencesRepository.favoriteIds
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptySet(),
        )

    private val _overlayMode = MutableStateFlow(NowPlayingOverlayMode.Artwork)
    val overlayMode: StateFlow<NowPlayingOverlayMode> = _overlayMode.asStateFlow()

    fun toggleMode(target: NowPlayingOverlayMode) {
        _overlayMode.value = if (_overlayMode.value == target) {
            NowPlayingOverlayMode.Artwork
        } else {
            target
        }
    }

    fun toggleFavorite(songId: String) {
        viewModelScope.launch {
            val willFavorite = songId !in favoriteIds.value
            preferencesRepository.toggleFavorite(songId)
            catalogRepository.syncFavoriteRating(songId, willFavorite)
        }
    }

    fun togglePlayPause() = playbackController.togglePlayPause()
    fun skipToNext() = playbackController.skipToNext()
    fun skipToPrevious() = playbackController.skipToPrevious()
    fun seekTo(positionMs: Long) = playbackController.seekTo(positionMs)
    fun toggleShuffle() = playbackController.toggleShuffle()
    fun cycleRepeatMode() = playbackController.cycleRepeatMode()
    fun toggleAutoMix() = playbackController.toggleAutoMix()
    fun setAutoMixEffectStyle(style: AutoMixEffectStyle) = playbackController.setAutoMixEffectStyle(style)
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

    val liquidGlassConfig: StateFlow<LiquidGlassConfig> =
        preferencesRepository.liquidGlassConfig.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LiquidGlassConfig(),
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

    fun selectAudioQuality(quality: AudioQuality) {
        viewModelScope.launch {
            preferencesRepository.setPreferredAudioQuality(quality)
            playbackController.setPreferredAudioQuality(quality)
        }
    }

    fun setLiquidGlassTintLevel(level: Float) {
        viewModelScope.launch { preferencesRepository.setLiquidGlassTintLevel(level) }
    }

    fun setReduceTransparencyEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setReduceTransparencyEnabled(enabled) }
    }

    fun setIncreaseContrastEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setIncreaseContrastEnabled(enabled) }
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
