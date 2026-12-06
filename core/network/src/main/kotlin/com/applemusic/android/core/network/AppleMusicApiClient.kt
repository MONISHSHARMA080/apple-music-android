package com.applemusic.android.core.network

import com.applemusic.android.core.network.dto.AlbumDto
import com.applemusic.android.core.network.dto.ArtistDto
import com.applemusic.android.core.network.dto.ChartsResponseDto
import com.applemusic.android.core.network.dto.LibrarySearchResponseDto
import com.applemusic.android.core.network.dto.LyricsDto
import com.applemusic.android.core.network.dto.PlaylistDto
import com.applemusic.android.core.network.dto.RatingAttributesDto
import com.applemusic.android.core.network.dto.RatingRequestDto
import com.applemusic.android.core.network.dto.ResourceListDto
import com.applemusic.android.core.network.dto.SearchResponseDto
import com.applemusic.android.core.network.dto.SongDto
import com.applemusic.android.core.network.dto.StationDto
import com.applemusic.android.core.network.dto.StorefrontDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

interface AppleMusicTokenSource {
    suspend fun developerToken(): String?
    suspend fun musicUserToken(): String?
}

/**
 * Production Ktor 3 REST client for Apple Music API v1 endpoints.
 */
class AppleMusicApiClient(
    private val tokenSource: AppleMusicTokenSource,
    private val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        explicitNulls = false
    },
) {
    private val httpClient = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(json)
        }
        defaultRequest {
            url(BASE_URL)
        }
    }

    suspend fun getUserStorefront(): String =
        authorizedGet("me/storefront")
            .body<ResourceListDto<StorefrontDto>>()
            .data
            .firstOrNull()
            ?.id
            ?: DEFAULT_STOREFRONT

    suspend fun searchCatalog(
        storefront: String = DEFAULT_STOREFRONT,
        term: String,
        types: String = "songs,albums,playlists,artists",
        limit: Int = 20,
    ): SearchResponseDto = authorizedGet("catalog/$storefront/search") {
        parameter("term", term)
        parameter("types", types)
        parameter("limit", limit)
    }.body()

    suspend fun searchLibrary(
        term: String,
        types: String = "library-songs,library-albums,library-playlists",
        limit: Int = 20,
    ): LibrarySearchResponseDto = authorizedGet("me/library/search") {
        parameter("term", term)
        parameter("types", types)
        parameter("limit", limit)
    }.body()

    suspend fun getCharts(
        storefront: String = DEFAULT_STOREFRONT,
        types: String = "songs,albums,playlists",
        limit: Int = 20,
    ): ChartsResponseDto = authorizedGet("catalog/$storefront/charts") {
        parameter("types", types)
        parameter("limit", limit)
    }.body()

    suspend fun getAlbumTracks(
        albumId: String,
        storefront: String = DEFAULT_STOREFRONT,
    ): ResourceListDto<SongDto> =
        authorizedGet("catalog/$storefront/albums/$albumId/tracks").body()

    suspend fun getPlaylistTracks(
        playlistId: String,
        storefront: String = DEFAULT_STOREFRONT,
    ): ResourceListDto<SongDto> =
        authorizedGet("catalog/$storefront/playlists/$playlistId/tracks").body()

    suspend fun getLibraryAlbumTracks(
        libraryAlbumId: String,
    ): ResourceListDto<SongDto> =
        authorizedGet("me/library/albums/$libraryAlbumId/tracks").body()

    suspend fun getLibraryPlaylistTracks(
        libraryPlaylistId: String,
    ): ResourceListDto<SongDto> =
        authorizedGet("me/library/playlists/$libraryPlaylistId/tracks").body()

    suspend fun getSongLyrics(
        songId: String,
        storefront: String = DEFAULT_STOREFRONT,
    ): ResourceListDto<LyricsDto> =
        authorizedGet("catalog/$storefront/songs/$songId/lyrics").body()

    suspend fun getLibraryPlaylists(
        limit: Int = 25,
        offset: Int = 0,
    ): ResourceListDto<PlaylistDto> = authorizedGet("me/library/playlists") {
        parameter("limit", limit)
        parameter("offset", offset)
    }.body()

    suspend fun getLibraryAlbums(
        limit: Int = 25,
        offset: Int = 0,
    ): ResourceListDto<AlbumDto> = authorizedGet("me/library/albums") {
        parameter("limit", limit)
        parameter("offset", offset)
    }.body()

    suspend fun getLibraryArtists(
        limit: Int = 25,
        offset: Int = 0,
    ): ResourceListDto<ArtistDto> = authorizedGet("me/library/artists") {
        parameter("limit", limit)
        parameter("offset", offset)
    }.body()

    suspend fun getLiveRadioStations(
        storefront: String = DEFAULT_STOREFRONT,
    ): ResourceListDto<StationDto> = authorizedGet("catalog/$storefront/stations") {
        parameter("filter[featured]", "apple-music-live-radio")
    }.body()

    suspend fun addToLibrary(
        songIds: List<String> = emptyList(),
        albumIds: List<String> = emptyList(),
        playlistIds: List<String> = emptyList(),
    ) {
        if (songIds.isEmpty() && albumIds.isEmpty() && playlistIds.isEmpty()) return
        authorizedPost("me/library") {
            if (songIds.isNotEmpty()) parameter("ids[songs]", songIds.joinToString(","))
            if (albumIds.isNotEmpty()) parameter("ids[albums]", albumIds.joinToString(","))
            if (playlistIds.isNotEmpty()) parameter("ids[playlists]", playlistIds.joinToString(","))
        }
    }

    suspend fun setSongFavoriteRating(songId: String, isFavorite: Boolean) {
        if (isFavorite) {
            authorizedPut("me/ratings/songs/$songId") {
                contentType(ContentType.Application.Json)
                setBody(RatingRequestDto(attributes = RatingAttributesDto(value = 1)))
            }
        } else {
            authorizedDelete("me/ratings/songs/$songId")
        }
    }

    private suspend fun HttpRequestBuilder.applyAuthHeaders() {
        val devToken = tokenSource.developerToken()
        val userToken = tokenSource.musicUserToken()
        if (!devToken.isNullOrBlank()) {
            header(HttpHeaders.Authorization, "Bearer $devToken")
        }
        if (!userToken.isNullOrBlank()) {
            header(HEADER_MUSIC_USER_TOKEN, userToken)
        }
    }

    private suspend fun authorizedGet(
        path: String,
        block: HttpRequestBuilder.() -> Unit = {},
    ) = httpClient.get(path) {
        applyAuthHeaders()
        block()
    }

    private suspend fun authorizedPost(
        path: String,
        block: HttpRequestBuilder.() -> Unit = {},
    ) = httpClient.post(path) {
        applyAuthHeaders()
        block()
    }

    private suspend fun authorizedPut(
        path: String,
        block: HttpRequestBuilder.() -> Unit = {},
    ) = httpClient.put(path) {
        applyAuthHeaders()
        block()
    }

    private suspend fun authorizedDelete(
        path: String,
        block: HttpRequestBuilder.() -> Unit = {},
    ) = httpClient.delete(path) {
        applyAuthHeaders()
        block()
    }

    fun close() = httpClient.close()

    companion object {
        private const val BASE_URL = "https://api.music.apple.com/v1/"
        private const val HEADER_MUSIC_USER_TOKEN = "Music-User-Token"
        private const val DEFAULT_STOREFRONT = "us"
    }
}
