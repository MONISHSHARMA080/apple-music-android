package com.applemusic.android.feature.radio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applemusic.android.core.data.MusicCatalogRepository
import com.applemusic.android.core.model.RadioStation
import com.applemusic.android.core.model.Song
import com.applemusic.android.core.playback.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class RadioViewModel @Inject constructor(
    private val catalogRepository: MusicCatalogRepository,
    private val playbackController: PlaybackController,
) : ViewModel() {

    private val _stations = MutableStateFlow<List<RadioStation>>(emptyList())
    val stations: StateFlow<List<RadioStation>> = _stations.asStateFlow()

    init {
        viewModelScope.launch {
            _stations.value = catalogRepository.loadRadioStations()
        }
    }

    fun playStation(station: RadioStation) {
        playbackController.playSong(
            Song(
                id = station.id,
                title = station.name,
                artistName = "Live Broadcast",
                albumName = station.subtitle.orEmpty(),
                durationMs = 0L,
            ),
        )
    }
}
