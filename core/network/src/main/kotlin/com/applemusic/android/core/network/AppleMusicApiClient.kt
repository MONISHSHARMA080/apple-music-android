package com.applemusic.android.core.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Provides Apple Music API authentication headers without coupling :core:network to :core:auth.
 */
interface AppleMusicTokenSource {
    suspend fun developerToken(): String?
    suspend fun musicUserToken(): String?
}

/**
 * Ktor 3 REST client for Apple Music API v1 endpoints not shipped by the Android MusicKit SDK
 * (Home recommendations, Catalog search/charts, Library playlists/albums, Radio stations).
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

    suspend fun searchCatalog(
        storefront: String,
        term: String,
        types: String = "songs,albums,playlists,artists",
        limit: Int = 20,
    ): HttpResponse = authorizedGet("catalog/$storefront/search") {
        parameter("term", term)
        parameter("types", types)
        parameter("limit", limit)
    }

    suspend fun getCharts(
        storefront: String,
        types: String = "songs,albums,playlists",
        limit: Int = 20,
    ): HttpResponse = authorizedGet("catalog/$storefront/charts") {
        parameter("types", types)
        parameter("limit", limit)
    }

    suspend fun getRecommendations(limit: Int = 10): HttpResponse =
        authorizedGet("me/recommendations") {
            parameter("limit", limit)
        }

    suspend fun getLibraryPlaylists(limit: Int = 25, offset: Int = 0): HttpResponse =
        authorizedGet("me/library/playlists") {
            parameter("limit", limit)
            parameter("offset", offset)
        }

    private suspend fun authorizedGet(
        path: String,
        block: io.ktor.client.request.HttpRequestBuilder.() -> Unit = {},
    ): HttpResponse {
        val devToken = tokenSource.developerToken()
        val userToken = tokenSource.musicUserToken()
        return httpClient.get(path) {
            if (!devToken.isNullOrBlank()) {
                header(HttpHeaders.Authorization, "Bearer $devToken")
            }
            if (!userToken.isNullOrBlank()) {
                header(HEADER_MUSIC_USER_TOKEN, userToken)
            }
            block()
        }
    }

    fun close() = httpClient.close()

    companion object {
        private const val BASE_URL = "https://api.music.apple.com/v1/"
        private const val HEADER_MUSIC_USER_TOKEN = "Music-User-Token"
    }
}
