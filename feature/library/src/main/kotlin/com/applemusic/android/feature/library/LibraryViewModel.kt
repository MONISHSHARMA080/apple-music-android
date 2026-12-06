package com.applemusic.android.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applemusic.android.core.data.MusicCatalogRepository
import com.applemusic.android.core.model.Album
import com.applemusic.android.core.model.Playlist
import com.applemusic.android.core.model.Song
import com.applemusic.android.core.playback.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LibraryUiState(
    val playlists: List<Playlist> = emptyList(),
    val recentlyAdded: List<Album> = emptyList(),
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val catalogRepository: MusicCatalogRepository,
    private val playbackController: PlaybackController,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.value = LibraryUiState(
                playlists = catalogRepository.loadLibraryPlaylists(),
                recentlyAdded = catalogRepository.loadLibraryAlbums(),
            )
        }
    }

    fun playAlbum(album: Album) {
        playbackController.playSong(
            Song(
                id = album.id,
                title = album.title,
                artistName = album.artistName,
                albumName = album.title,
                durationMs = 215_000L,
                supportsLossless = true,
            ),
        )
    }
}
