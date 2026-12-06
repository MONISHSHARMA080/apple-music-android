package com.applemusic.android.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applemusic.android.core.data.HomeFeed
import com.applemusic.android.core.data.MusicCatalogRepository
import com.applemusic.android.core.model.Song
import com.applemusic.android.core.playback.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val feed: HomeFeed = HomeFeed(emptyList(), emptyList(), emptyList()),
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val catalogRepository: MusicCatalogRepository,
    private val playbackController: PlaybackController,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val feed = catalogRepository.loadHomeFeed()
            _uiState.value = HomeUiState(isLoading = false, feed = feed)
        }
    }

    fun playQuickSample(id: String, title: String, subtitle: String) {
        playbackController.playSong(
            Song(
                id = id,
                title = title,
                artistName = subtitle,
                albumName = title,
                durationMs = 212_000L,
                supportsLossless = true,
                supportsDolbyAtmos = true,
            ),
        )
    }
}
