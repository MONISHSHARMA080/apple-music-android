package com.applemusic.android.core.data

import com.applemusic.android.core.model.Album
import com.applemusic.android.core.model.ArtistProfile
import com.applemusic.android.core.model.LyricLine
import com.applemusic.android.core.model.Playlist
import com.applemusic.android.core.model.PlaylistDraft
import com.applemusic.android.core.model.RadioStation
import com.applemusic.android.core.model.Song
import com.applemusic.android.core.network.AppleMusicApiClient
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Production Apple Music API v1 repository with zero mock/sample data fallbacks.
 */
@Singleton
class DefaultMusicCatalogRepository @Inject constructor(
    private val apiClient: AppleMusicApiClient,
) : MusicCatalogRepository {

    @Volatile
    private var cachedStorefront: String? = null

    private suspend fun storefront(): String {
        cachedStorefront?.let { return it }
        val resolved = runCatching { apiClient.getUserStorefront() }.getOrDefault("us")
        cachedStorefront = resolved
        return resolved
    }

    override suspend fun loadHomeFeed(): HomeFeed {
        val sf = storefront()
        val charts = runCatching { apiClient.getCharts(storefront = sf, limit = 12) }.getOrNull()
        val libraryPlaylists = runCatching { apiClient.getLibraryPlaylists(limit = 12) }
            .getOrNull()
            ?.data
            ?.mapNotNull { it.toDomain() }
            .orEmpty()
        val libraryAlbums = runCatching { apiClient.getLibraryAlbums(limit = 12) }
            .getOrNull()
            ?.data
            ?.mapNotNull { it.toDomain() }
            .orEmpty()

        val chartPlaylists = charts?.results?.playlists?.firstOrNull()?.data?.mapNotNull { it.toDomain() }.orEmpty()
        val chartAlbums = charts?.results?.albums?.firstOrNull()?.data?.mapNotNull { it.toDomain() }.orEmpty()

        return HomeFeed(
            topPicks = chartPlaylists,
            recentlyPlayed = libraryAlbums.ifEmpty { chartAlbums },
            madeForYou = libraryPlaylists.ifEmpty { chartPlaylists.reversed() },
        )
    }

    override suspend fun loadNewTabFeed(): NewTabFeed {
        val sf = storefront()
        val charts = runCatching { apiClient.getCharts(storefront = sf, limit = 20) }.getOrNull()
        return NewTabFeed(
            featuredAlbums = charts?.results?.albums?.firstOrNull()?.data?.mapNotNull { it.toDomain() }.orEmpty(),
            topSongs = charts?.results?.songs?.firstOrNull()?.data?.mapNotNull { it.toDomain() }.orEmpty(),
            curatedPlaylists = charts?.results?.playlists?.firstOrNull()?.data?.mapNotNull { it.toDomain() }.orEmpty(),
        )
    }

    override suspend fun loadRadioStations(): List<RadioStation> =
        runCatching { apiClient.getLiveRadioStations(storefront = storefront()) }
            .getOrNull()
            ?.data
            ?.mapNotNull { it.toDomain() }
            .orEmpty()

    override suspend fun loadLibraryPlaylists(): List<Playlist> =
        runCatching { apiClient.getLibraryPlaylists() }
            .getOrNull()
            ?.data
            ?.mapNotNull { it.toDomain() }
            .orEmpty()

    override suspend fun loadLibraryAlbums(): List<Album> =
        runCatching { apiClient.getLibraryAlbums() }
            .getOrNull()
            ?.data
            ?.mapNotNull { it.toDomain() }
            .orEmpty()

    override suspend fun loadLibraryArtists(): List<ArtistProfile> =
        runCatching { apiClient.getLibraryArtists() }
            .getOrNull()
            ?.data
            ?.mapNotNull { it.toDomain() }
            .orEmpty()

    override suspend fun loadCollectionTracks(
        collectionId: String,
        collectionTitle: String,
        collectionArtist: String,
    ): List<Song> {
        val sf = storefront()
        return runCatching {
            when {
                collectionId.startsWith("p.") -> apiClient.getLibraryPlaylistTracks(collectionId)
                collectionId.startsWith("l.") -> apiClient.getLibraryAlbumTracks(collectionId)
                collectionId.startsWith("pl.") -> apiClient.getPlaylistTracks(collectionId, storefront = sf)
                else -> apiClient.getAlbumTracks(collectionId, storefront = sf)
            }
        }.getOrNull()?.data?.mapNotNull { it.toDomain() }.orEmpty()
    }

    override suspend fun loadArtistProfile(artistName: String): ArtistProfile {
        val normalized = artistName.trim()
        val sf = storefront()
        val remote = runCatching {
            apiClient.searchCatalog(storefront = sf, term = normalized, limit = 15)
        }.getOrNull()

        val matchedArtist = remote?.results?.artists?.data?.firstOrNull()?.toDomain()
        val songs = remote?.results?.songs?.data?.mapNotNull { it.toDomain() }.orEmpty()
        val albums = remote?.results?.albums?.data?.mapNotNull { it.toDomain() }.orEmpty()

        return ArtistProfile(
            id = matchedArtist?.id ?: "artist-${normalized.lowercase().replace(" ", "-")}",
            name = matchedArtist?.name ?: normalized,
            genre = matchedArtist?.genre ?: "Apple Music",
            bio = matchedArtist?.bio.orEmpty(),
            artwork = matchedArtist?.artwork ?: albums.firstOrNull()?.artwork,
            latestRelease = albums.firstOrNull(),
            topSongs = songs,
            albums = albums,
        )
    }

    override suspend fun loadSongLyrics(songId: String): List<LyricLine> {
        if (songId.isBlank()) return emptyList()
        val ttml = runCatching {
            apiClient.getSongLyrics(songId = songId, storefront = storefront())
        }.getOrNull()?.data?.firstOrNull()?.attributes?.ttml.orEmpty()
        return TtmlLyricsParser.parse(ttml)
    }

    override suspend fun generatePlaylistFromPrompt(prompt: String): PlaylistDraft {
        val cleaned = prompt.trim()
        val title = cleaned
            .split(" ")
            .filter { it.isNotBlank() }
            .take(4)
            .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
            .ifBlank { "Custom Mix" }
        val tracks = search(cleaned).songs.take(15)
        return PlaylistDraft(
            id = "pl.playground-${cleaned.hashCode()}",
            title = title,
            description = "Curated from Apple Music for \"$cleaned\".",
            prompt = cleaned,
            tracks = tracks,
        )
    }

    override suspend fun search(query: String): SearchResults {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return SearchResults(emptyList(), emptyList(), emptyList())

        val remote = runCatching {
            apiClient.searchCatalog(storefront = storefront(), term = trimmed)
        }.getOrNull() ?: return SearchResults(emptyList(), emptyList(), emptyList())

        return SearchResults(
            songs = remote.results.songs?.data?.mapNotNull { it.toDomain() }.orEmpty(),
            albums = remote.results.albums?.data?.mapNotNull { it.toDomain() }.orEmpty(),
            playlists = remote.results.playlists?.data?.mapNotNull { it.toDomain() }.orEmpty(),
        )
    }

    override suspend fun searchLibrary(query: String): SearchResults {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return SearchResults(emptyList(), emptyList(), emptyList())

        val remote = runCatching { apiClient.searchLibrary(term = trimmed) }.getOrNull()
            ?: return SearchResults(emptyList(), emptyList(), emptyList())

        return SearchResults(
            songs = remote.results.songs?.data?.mapNotNull { it.toDomain() }.orEmpty(),
            albums = remote.results.albums?.data?.mapNotNull { it.toDomain() }.orEmpty(),
            playlists = remote.results.playlists?.data?.mapNotNull { it.toDomain() }.orEmpty(),
        )
    }

    override suspend fun addToLibrary(songId: String?, albumId: String?, playlistId: String?) {
        runCatching {
            apiClient.addToLibrary(
                songIds = listOfNotNull(songId),
                albumIds = listOfNotNull(albumId),
                playlistIds = listOfNotNull(playlistId),
            )
        }
    }

    override suspend fun syncFavoriteRating(songId: String, isFavorite: Boolean) {
        runCatching { apiClient.setSongFavoriteRating(songId, isFavorite) }
    }
}
