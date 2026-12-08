package com.applemusic.android.core.data

import com.applemusic.android.core.model.Album
import com.applemusic.android.core.model.ArtistProfile
import com.applemusic.android.core.model.ConcertEvent
import com.applemusic.android.core.model.Playlist
import com.applemusic.android.core.model.PlaylistDraft
import com.applemusic.android.core.model.RadioStation
import com.applemusic.android.core.model.Song
import com.applemusic.android.core.network.AppleMusicApiClient
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultMusicCatalogRepository @Inject constructor(
    private val apiClient: AppleMusicApiClient,
) : MusicCatalogRepository {

    override suspend fun loadHomeFeed(): HomeFeed {
        val charts = runCatching { apiClient.getCharts(limit = 12) }.getOrNull()
        val playlists = charts?.results?.playlists?.firstOrNull()?.data?.mapNotNull { it.toDomain() }.orEmpty()
        val albums = charts?.results?.albums?.firstOrNull()?.data?.mapNotNull { it.toDomain() }.orEmpty()

        return HomeFeed(
            topPicks = playlists.ifEmpty { SampleCatalog.topPicks },
            recentlyPlayed = albums.ifEmpty { SampleCatalog.albums },
            madeForYou = playlists.reversed().ifEmpty { SampleCatalog.madeForYou },
            nearbyConcerts = SampleCatalog.concerts,
        )
    }

    override suspend fun loadNewTabFeed(): NewTabFeed {
        val charts = runCatching { apiClient.getCharts(limit = 20) }.getOrNull()
        val songs = charts?.results?.songs?.firstOrNull()?.data?.mapNotNull { it.toDomain() }.orEmpty()
        val albums = charts?.results?.albums?.firstOrNull()?.data?.mapNotNull { it.toDomain() }.orEmpty()
        val playlists = charts?.results?.playlists?.firstOrNull()?.data?.mapNotNull { it.toDomain() }.orEmpty()

        return NewTabFeed(
            featuredAlbums = albums.ifEmpty { SampleCatalog.albums },
            topSongs = songs.ifEmpty { SampleCatalog.songs },
            curatedPlaylists = playlists.ifEmpty { SampleCatalog.topPicks },
        )
    }

    override suspend fun loadRadioStations(): List<RadioStation> {
        val live = runCatching { apiClient.getLiveRadioStations() }
            .getOrNull()
            ?.data
            ?.mapNotNull { it.toDomain() }
            .orEmpty()
        return live.ifEmpty { SampleCatalog.radioStations }
    }

    override suspend fun loadLibraryPlaylists(): List<Playlist> {
        val remote = runCatching { apiClient.getLibraryPlaylists() }
            .getOrNull()
            ?.data
            ?.mapNotNull { it.toDomain() }
            .orEmpty()
        return remote.ifEmpty { SampleCatalog.madeForYou }
    }

    override suspend fun loadLibraryAlbums(): List<Album> = SampleCatalog.albums

    override suspend fun loadLibraryArtists(): List<ArtistProfile> =
        SampleCatalog.albums.mapIndexed { idx, album ->
            ArtistProfile(
                id = "artist-${album.artistName.lowercase().replace(" ", "-")}",
                name = album.artistName,
                genre = "Electronic · Spatial Audio",
                bio = "${album.artistName} crafts atmospheric Dolby Atmos records.",
                artwork = album.artwork,
                accentColorArgb = SampleCatalog.artistAccentPalette[idx % SampleCatalog.artistAccentPalette.size],
                featuredSpotlightTitle = "Featured · ${album.title}",
                latestRelease = album,
            )
        }

    override suspend fun loadCollectionTracks(
        collectionId: String,
        collectionTitle: String,
        collectionArtist: String,
    ): List<Song> {
        val remote = runCatching {
            if (collectionId.startsWith("pl.")) {
                apiClient.getPlaylistTracks(collectionId)
            } else {
                apiClient.getAlbumTracks(collectionId)
            }
        }.getOrNull()?.data?.mapNotNull { it.toDomain() }.orEmpty()

        if (remote.isNotEmpty()) return remote

        val isFriendsMix = collectionId == "m0" || collectionTitle.contains("Friends", ignoreCase = true)
        return SampleCatalog.songs.mapIndexed { idx, base ->
            base.copy(
                id = "$collectionId-${base.id}",
                albumName = collectionTitle,
                artistName = if (collectionArtist == "Your Library" || isFriendsMix) base.artistName else collectionArtist,
                durationMs = base.durationMs + idx * 4_000L,
                listenerBadge = if (isFriendsMix) SampleCatalog.friendBadges[idx % SampleCatalog.friendBadges.size] else null,
            )
        }
    }

    override suspend fun loadArtistProfile(artistName: String): ArtistProfile {
        val normalized = artistName.ifBlank { "Luna & The Waves" }
        val remote = runCatching { apiClient.searchCatalog(term = normalized, limit = 10) }.getOrNull()
        val remoteSongs = remote?.results?.songs?.data?.mapNotNull { it.toDomain() }.orEmpty()
        val remoteAlbums = remote?.results?.albums?.data?.mapNotNull { it.toDomain() }.orEmpty()

        val albums = remoteAlbums.ifEmpty {
            SampleCatalog.albums.mapIndexed { idx, album ->
                if (idx == 0) album.copy(artistName = normalized) else album
            }
        }
        val topSongs = remoteSongs.ifEmpty {
            SampleCatalog.songs.mapIndexed { idx, song ->
                song.copy(
                    id = "artist-${normalized.hashCode()}-$idx",
                    artistName = normalized,
                )
            }
        }
        val artistConcerts = SampleCatalog.concerts.filter {
            it.artistName.equals(normalized, ignoreCase = true)
        }.ifEmpty {
            listOf(
                ConcertEvent(
                    id = "c-${normalized.hashCode()}",
                    artistName = normalized,
                    venue = "Indiranagar Acoustic Dome",
                    city = "Bengaluru",
                    dateLabel = "SAT · DEC 19",
                ),
            )
        }
        val accentIndex = (normalized.hashCode() and Int.MAX_VALUE) % SampleCatalog.artistAccentPalette.size

        return ArtistProfile(
            id = "artist-${normalized.lowercase().replace(" ", "-")}",
            name = normalized,
            genre = "Electronic · Spatial Audio",
            bio = "$normalized blends atmospheric synth textures, intimate vocals, and studio-grade Dolby Atmos production crafted for immersive listening.",
            artwork = albums.firstOrNull()?.artwork,
            accentColorArgb = SampleCatalog.artistAccentPalette[accentIndex],
            featuredSpotlightTitle = "Artist Pick · ${albums.firstOrNull()?.title ?: "Spatial Sessions"}",
            latestRelease = albums.firstOrNull(),
            topSongs = topSongs,
            albums = albums,
            concerts = artistConcerts,
        )
    }

    override suspend fun generatePlaylistFromPrompt(prompt: String): PlaylistDraft {
        val cleaned = prompt.trim().ifEmpty { "Late Night Spatial Drive" }
        val title = cleaned
            .split(" ")
            .filter { it.isNotBlank() }
            .take(4)
            .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
        val catalogMatches = search(cleaned).songs
        val tracks = (catalogMatches + SampleCatalog.songs.shuffled())
            .distinctBy { it.title }
            .take(6)
            .mapIndexed { idx, song ->
                song.copy(id = "pg-${cleaned.hashCode()}-$idx")
            }

        return PlaylistDraft(
            id = "pl.playground-${cleaned.hashCode()}",
            title = title,
            description = "Curated by Playlist Playground for \"$cleaned\".",
            prompt = cleaned,
            tracks = tracks,
        )
    }

    override suspend fun search(query: String): SearchResults {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return SearchResults(emptyList(), emptyList(), emptyList())

        val remote = runCatching { apiClient.searchCatalog(term = trimmed) }.getOrNull()
        if (remote != null) {
            return SearchResults(
                songs = remote.results.songs?.data?.mapNotNull { it.toDomain() }.orEmpty(),
                albums = remote.results.albums?.data?.mapNotNull { it.toDomain() }.orEmpty(),
                playlists = remote.results.playlists?.data?.mapNotNull { it.toDomain() }.orEmpty(),
            )
        }

        return searchLocalCatalog(trimmed)
    }

    override suspend fun searchLibrary(query: String): SearchResults {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return SearchResults(emptyList(), emptyList(), emptyList())
        return searchLocalCatalog(trimmed)
    }

    private fun searchLocalCatalog(trimmed: String): SearchResults = SearchResults(
        songs = SampleCatalog.songs.filter {
            it.title.contains(trimmed, ignoreCase = true) ||
                it.artistName.contains(trimmed, ignoreCase = true) ||
                it.albumName.contains(trimmed, ignoreCase = true)
        },
        albums = SampleCatalog.albums.filter {
            it.title.contains(trimmed, ignoreCase = true) ||
                it.artistName.contains(trimmed, ignoreCase = true)
        },
        playlists = (SampleCatalog.topPicks + SampleCatalog.madeForYou).filter {
            it.name.contains(trimmed, ignoreCase = true)
        },
    )
}

private object SampleCatalog {
    val artistAccentPalette = listOf(
        0xFFFA233BL,
        0xFF5E5CE6L,
        0xFF30D158L,
        0xFFFF9F0AL,
    )

    val friendBadges = listOf(
        "Aarav is listening",
        "Priya played this",
        "Rohan & 2 friends",
        "Ananya favorited",
        "Kabir is listening",
        "Meera played this",
    )

    val songs = listOf(
        Song("s1", "Midnight Resonance", "Luna & The Waves", "Glass Horizon", 218_000L, supportsLossless = true, supportsDolbyAtmos = true),
        Song("s2", "Velvet Skyline", "Kairo Vance", "Afterglow", 194_000L, supportsLossless = true, supportsDolbyAtmos = true),
        Song("s3", "Neon Rain (Spatial Mix)", "Sora Takahashi", "Tokyo Nocturne", 242_000L, supportsLossless = true, supportsDolbyAtmos = true),
        Song("s4", "Golden Hour Echo", "Maya Lin", "Sunlit Sessions", 187_000L, supportsLossless = true),
        Song("s5", "Chromatic Drift", "Nils Lindholm", "Prism", 265_000L, isExplicit = true, supportsLossless = true),
        Song("s6", "Starlight Frequency", "Aria Sol", "Orbit", 209_000L, supportsLossless = true, supportsDolbyAtmos = true),
    )

    val albums = listOf(
        Album("a1", "Glass Horizon", "Luna & The Waves", 2026, trackCount = 12),
        Album("a2", "Afterglow", "Kairo Vance", 2026, trackCount = 10),
        Album("a3", "Tokyo Nocturne", "Sora Takahashi", 2025, trackCount = 14),
        Album("a4", "Sunlit Sessions", "Maya Lin", 2026, trackCount = 9),
    )

    val topPicks = listOf(
        Playlist("p1", "New Music Daily", "Apple Music", "The songs you need to hear right now."),
        Playlist("p2", "Spatial Audio Essentials", "Apple Music", "Mixed in Dolby Atmos for 360-degree sound."),
        Playlist("p3", "A-List Pop", "Apple Music", "Today's biggest hits and future classics."),
        Playlist("p4", "Pure Focus", "Apple Music", "Ambient electronics for deep work."),
    )

    val madeForYou = listOf(
        Playlist("m0", "Friends Mix", "Made for You", "The best of what your friends are listening to. Updated every Thursday."),
        Playlist("m1", "Favorites Mix", "Made for You", "Updated every Tuesday with tracks you love."),
        Playlist("m2", "New Music Mix", "Made for You", "Fresh releases picked just for your taste."),
        Playlist("m3", "Chill Mix", "Made for You", "Laid-back tracks tailored to your library."),
        Playlist("m4", "Heavy Rotation", "Made for You", "Your most-played tracks from recent weeks."),
    )

    val radioStations = listOf(
        RadioStation("r1", "Apple Music 1", "The new music that matters. Live worldwide.", isLive = true),
        RadioStation("r2", "Apple Music Hits", "Songs you know and love from the '80s to today.", isLive = true),
        RadioStation("r3", "Apple Music Country", "Where it sounds like home.", isLive = true),
        RadioStation("r4", "Apple Music Chill", "A sanctuary of calm and acoustic grooves.", isLive = true),
        RadioStation("r5", "Apple Music Club", "Non-stop DJ mixes and dancefloor energy.", isLive = true),
    )

    val concerts = listOf(
        ConcertEvent("c1", "Luna & The Waves", "Jayamahal Palace Arena", "Bengaluru", "FRI · DEC 18"),
        ConcertEvent("c2", "Kairo Vance", "Manpho Convention Center", "Bengaluru", "SUN · DEC 27"),
        ConcertEvent("c3", "Sora Takahashi", "Nita Mukesh Ambani Cultural Centre", "Mumbai", "SAT · JAN 09"),
    )
}
