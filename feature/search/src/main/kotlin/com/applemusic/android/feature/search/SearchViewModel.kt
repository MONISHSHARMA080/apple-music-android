package com.applemusic.android.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applemusic.android.core.data.MusicCatalogRepository
import com.applemusic.android.core.data.SearchResults
import com.applemusic.android.core.model.Song
import com.applemusic.android.core.playback.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SearchScope(val label: String) {
    AppleMusic("Apple Music"),
    Library("Your Library"),
}

data class SearchUiState(
    val query: String = "",
    val scope: SearchScope = SearchScope.AppleMusic,
    val isSearching: Boolean = false,
    val recentSearches: List<String> = listOf("Spatial Audio", "Glass Horizon", "Luna"),
    val results: SearchResults = SearchResults(emptyList(), emptyList(), emptyList()),
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val catalogRepository: MusicCatalogRepository,
    private val playbackController: PlaybackController,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChanged(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        triggerSearch(newQuery, _uiState.value.scope)
    }

    fun onScopeSelected(newScope: SearchScope) {
        if (_uiState.value.scope == newScope) return
        _uiState.update { it.copy(scope = newScope) }
        triggerSearch(_uiState.value.query, newScope)
    }

    fun clearRecentSearches() {
        _uiState.update { it.copy(recentSearches = emptyList()) }
    }

    fun playSong(song: Song) = playbackController.playSong(song)

    private fun triggerSearch(query: String, scope: SearchScope) {
        searchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            _uiState.update {
                it.copy(isSearching = false, results = SearchResults(emptyList(), emptyList(), emptyList()))
            }
            return
        }
        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true) }
            delay(250)
            val results = when (scope) {
                SearchScope.AppleMusic -> catalogRepository.search(trimmed)
                SearchScope.Library -> catalogRepository.searchLibrary(trimmed)
            }
            _uiState.update { current ->
                val updatedRecents = (listOf(trimmed) + current.recentSearches)
                    .distinct()
                    .take(6)
                current.copy(
                    isSearching = false,
                    recentSearches = updatedRecents,
                    results = results,
                )
            }
        }
    }
}
