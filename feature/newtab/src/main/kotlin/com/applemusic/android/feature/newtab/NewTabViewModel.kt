package com.applemusic.android.feature.newtab

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applemusic.android.core.data.MusicCatalogRepository
import com.applemusic.android.core.data.NewTabFeed
import com.applemusic.android.core.model.Song
import com.applemusic.android.core.playback.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class NewTabUiState(
    val isLoading: Boolean = true,
    val feed: NewTabFeed = NewTabFeed(emptyList(), emptyList(), emptyList()),
)

@HiltViewModel
class NewTabViewModel @Inject constructor(
    private val catalogRepository: MusicCatalogRepository,
    private val playbackController: PlaybackController,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NewTabUiState())
    val uiState: StateFlow<NewTabUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.value = NewTabUiState(
                isLoading = false,
                feed = catalogRepository.loadNewTabFeed(),
            )
        }
    }

    fun playSong(song: Song) = playbackController.playSong(song)
}
