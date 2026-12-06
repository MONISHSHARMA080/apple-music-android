package com.applemusic.android.core.data

import com.applemusic.android.core.model.Album
import com.applemusic.android.core.model.ArtistProfile
import com.applemusic.android.core.model.ConcertEvent
import com.applemusic.android.core.model.LyricLine
import com.applemusic.android.core.model.Playlist
import com.applemusic.android.core.model.PlaylistDraft
import com.applemusic.android.core.model.RadioStation
import com.applemusic.android.core.model.Song

data class HomeFeed(
    val topPicks: List<Playlist>,
    val recentlyPlayed: List<Album>,
    val madeForYou: List<Playlist>,
    val nearbyConcerts: List<ConcertEvent> = emptyList(),
)

data class NewTabFeed(
    val featuredAlbums: List<Album>,
    val topSongs: List<Song>,
    val curatedPlaylists: List<Playlist>,
)

data class SearchResults(
    val songs: List<Song>,
    val albums: List<Album>,
    val playlists: List<Playlist>,
)

interface MusicCatalogRepository {
    suspend fun loadHomeFeed(): HomeFeed
    suspend fun loadNewTabFeed(): NewTabFeed
    suspend fun loadRadioStations(): List<RadioStation>
    suspend fun loadLibraryPlaylists(): List<Playlist>
    suspend fun loadLibraryAlbums(): List<Album>
    suspend fun loadLibraryArtists(): List<ArtistProfile>
    suspend fun loadCollectionTracks(
        collectionId: String,
        collectionTitle: String,
        collectionArtist: String,
    ): List<Song>
    suspend fun loadArtistProfile(artistName: String): ArtistProfile
    suspend fun loadSongLyrics(songId: String): List<LyricLine>
    suspend fun generatePlaylistFromPrompt(prompt: String): PlaylistDraft
    suspend fun search(query: String): SearchResults
    suspend fun searchLibrary(query: String): SearchResults
    suspend fun addToLibrary(songId: String? = null, albumId: String? = null, playlistId: String? = null)
    suspend fun syncFavoriteRating(songId: String, isFavorite: Boolean)
}
