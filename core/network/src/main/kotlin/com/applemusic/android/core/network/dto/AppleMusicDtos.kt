package com.applemusic.android.core.network.dto

import com.applemusic.android.core.model.Album
import com.applemusic.android.core.model.ArtistProfile
import com.applemusic.android.core.model.Artwork
import com.applemusic.android.core.model.Playlist
import com.applemusic.android.core.model.RadioStation
import com.applemusic.android.core.model.Song
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StorefrontDto(
    val id: String,
)

@Serializable
data class ArtworkDto(
    val url: String,
    val width: Int = 600,
    val height: Int = 600,
    val bgColor: String? = null,
) {
    fun toDomain(): Artwork = Artwork(
        urlTemplate = url,
        width = width,
        height = height,
        backgroundColorHex = bgColor,
    )
}

@Serializable
data class SongAttributesDto(
    val name: String,
    val artistName: String,
    val albumName: String = "",
    val durationInMillis: Long = 0L,
    val artwork: ArtworkDto? = null,
    val contentRating: String? = null,
    val audioTraits: List<String> = emptyList(),
)

@Serializable
data class SongDto(
    val id: String,
    val attributes: SongAttributesDto? = null,
) {
    fun toDomain(): Song? {
        val attrs = attributes ?: return null
        return Song(
            id = id,
            title = attrs.name,
            artistName = attrs.artistName,
            albumName = attrs.albumName,
            durationMs = attrs.durationInMillis,
            artwork = attrs.artwork?.toDomain(),
            isExplicit = attrs.contentRating == "explicit",
            supportsLossless = attrs.audioTraits.contains("lossless") || attrs.audioTraits.contains("hi-res-lossless"),
            supportsDolbyAtmos = attrs.audioTraits.contains("atmos"),
        )
    }
}

@Serializable
data class AlbumAttributesDto(
    val name: String,
    val artistName: String = "",
    val releaseDate: String? = null,
    val trackCount: Int = 0,
    val artwork: ArtworkDto? = null,
)

@Serializable
data class AlbumDto(
    val id: String,
    val attributes: AlbumAttributesDto? = null,
) {
    fun toDomain(): Album? {
        val attrs = attributes ?: return null
        return Album(
            id = id,
            title = attrs.name,
            artistName = attrs.artistName,
            releaseYear = attrs.releaseDate?.take(4)?.toIntOrNull(),
            trackCount = attrs.trackCount,
            artwork = attrs.artwork?.toDomain(),
        )
    }
}

@Serializable
data class ArtistAttributesDto(
    val name: String,
    val genreNames: List<String> = emptyList(),
    val editorialNotes: EditorialNotesDto? = null,
    val artwork: ArtworkDto? = null,
)

@Serializable
data class ArtistDto(
    val id: String,
    val attributes: ArtistAttributesDto? = null,
) {
    fun toDomain(): ArtistProfile? {
        val attrs = attributes ?: return null
        return ArtistProfile(
            id = id,
            name = attrs.name,
            genre = attrs.genreNames.joinToString(" · ").ifBlank { "Apple Music" },
            bio = attrs.editorialNotes?.standard ?: attrs.editorialNotes?.short.orEmpty(),
            artwork = attrs.artwork?.toDomain(),
        )
    }
}

@Serializable
data class PlaylistAttributesDto(
    val name: String,
    val curatorName: String? = null,
    val description: EditorialNotesDto? = null,
    val artwork: ArtworkDto? = null,
)

@Serializable
data class EditorialNotesDto(
    val short: String? = null,
    val standard: String? = null,
)

@Serializable
data class PlaylistDto(
    val id: String,
    val attributes: PlaylistAttributesDto? = null,
) {
    fun toDomain(): Playlist? {
        val attrs = attributes ?: return null
        return Playlist(
            id = id,
            name = attrs.name,
            curatorName = attrs.curatorName,
            description = attrs.description?.short ?: attrs.description?.standard,
            artwork = attrs.artwork?.toDomain(),
        )
    }
}

@Serializable
data class StationAttributesDto(
    val name: String,
    val isLive: Boolean = false,
    val editorialNotes: EditorialNotesDto? = null,
    val artwork: ArtworkDto? = null,
)

@Serializable
data class StationDto(
    val id: String,
    val attributes: StationAttributesDto? = null,
) {
    fun toDomain(): RadioStation? {
        val attrs = attributes ?: return null
        return RadioStation(
            id = id,
            name = attrs.name,
            subtitle = attrs.editorialNotes?.short,
            isLive = attrs.isLive,
            artwork = attrs.artwork?.toDomain(),
        )
    }
}

@Serializable
data class LyricsAttributesDto(
    val ttml: String = "",
)

@Serializable
data class LyricsDto(
    val id: String = "",
    val attributes: LyricsAttributesDto? = null,
)

@Serializable
data class RatingAttributesDto(
    val value: Int,
)

@Serializable
data class RatingRequestDto(
    val type: String = "ratings",
    val attributes: RatingAttributesDto,
)

@Serializable
data class ResourceListDto<T>(
    val data: List<T> = emptyList(),
)

@Serializable
data class SearchResultsContainerDto(
    val songs: ResourceListDto<SongDto>? = null,
    val albums: ResourceListDto<AlbumDto>? = null,
    val playlists: ResourceListDto<PlaylistDto>? = null,
    val artists: ResourceListDto<ArtistDto>? = null,
)

@Serializable
data class SearchResponseDto(
    val results: SearchResultsContainerDto = SearchResultsContainerDto(),
)

@Serializable
data class LibrarySearchResultsDto(
    @SerialName("library-songs") val songs: ResourceListDto<SongDto>? = null,
    @SerialName("library-albums") val albums: ResourceListDto<AlbumDto>? = null,
    @SerialName("library-playlists") val playlists: ResourceListDto<PlaylistDto>? = null,
)

@Serializable
data class LibrarySearchResponseDto(
    val results: LibrarySearchResultsDto = LibrarySearchResultsDto(),
)

@Serializable
data class ChartCollectionDto<T>(
    val name: String = "",
    val data: List<T> = emptyList(),
)

@Serializable
data class ChartsResultsDto(
    val songs: List<ChartCollectionDto<SongDto>> = emptyList(),
    val albums: List<ChartCollectionDto<AlbumDto>> = emptyList(),
    val playlists: List<ChartCollectionDto<PlaylistDto>> = emptyList(),
)

@Serializable
data class ChartsResponseDto(
    val results: ChartsResultsDto = ChartsResultsDto(),
)
