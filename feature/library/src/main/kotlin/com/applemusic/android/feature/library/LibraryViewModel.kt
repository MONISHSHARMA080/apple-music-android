package com.applemusic.android.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applemusic.android.core.data.MusicCatalogRepository
import com.applemusic.android.core.data.UserPreferencesRepository
import com.applemusic.android.core.model.Album
import com.applemusic.android.core.model.Playlist
import com.applemusic.android.core.model.Song
import com.applemusic.android.core.playback.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PinnedItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val metadata: String,
)

data class LibraryUiState(
    val playlists: List<Playlist> = emptyList(),
    val recentlyAdded: List<Album> = emptyList(),
    val pinnedItems: List<PinnedItem> = emptyList(),
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val catalogRepository: MusicCatalogRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val playbackController: PlaybackController,
) : ViewModel() {

    private val loadedPlaylists = MutableStateFlow<List<Playlist>>(emptyList())
    private val loadedAlbums = MutableStateFlow<List<Album>>(emptyList())

    val uiState: StateFlow<LibraryUiState> = combine(
        loadedPlaylists,
        loadedAlbums,
        preferencesRepository.pinnedIds,
    ) { playlists, albums, pinnedIds ->
        val pinnedFromPlaylists = playlists.filter { it.id in pinnedIds }.map {
            PinnedItem(it.id, it.name, it.curatorName ?: "Pinned Playlist", "PINNED PLAYLIST")
        }
        val pinnedFromAlbums = albums.filter { it.id in pinnedIds }.map {
            PinnedItem(it.id, it.title, it.artistName, "ALBUM · ${it.releaseYear ?: 2026}")
        }
        LibraryUiState(
            playlists = playlists,
            recentlyAdded = albums,
            pinnedItems = (pinnedFromPlaylists + pinnedFromAlbums).distinctBy { it.id },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LibraryUiState(),
    )

    init {
        viewModelScope.launch {
            loadedPlaylists.value = catalogRepository.loadLibraryPlaylists()
            loadedAlbums.value = catalogRepository.loadLibraryAlbums()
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
