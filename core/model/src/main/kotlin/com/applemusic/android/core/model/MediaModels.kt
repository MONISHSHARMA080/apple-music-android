package com.applemusic.android.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class UiThemeStyle {
    /** iOS 26 Liquid Glass via Kyant0 Backdrop real-time lensing/refraction. */
    LiquidGlass,

    /** Reserved for a future milestone when explicitly requested. */
    Material3Expressive,
}

/**
 * Mirrors Apple's Liquid Glass appearance setting: Clear (high translucency) vs Tinted (higher legibility).
 */
@Serializable
enum class LiquidGlassAppearance {
    Clear,
    Tinted,
}

@Serializable
enum class AudioQuality {
    HighEfficiency,
    HighQuality256,
    Lossless,
    HiResLossless,
    DolbyAtmos,
}

@Serializable
enum class PlaybackStatus {
    Idle,
    Loading,
    Playing,
    Paused,
    Stopped,
    Error,
}

@Serializable
enum class RepeatMode {
    Off,
    All,
    One,
}

@Serializable
data class Artwork(
    val urlTemplate: String,
    val width: Int = 600,
    val height: Int = 600,
    val backgroundColorHex: String? = null,
) {
    fun resolvedUrl(sizePx: Int = 600): String =
        urlTemplate
            .replace("{w}", sizePx.toString())
            .replace("{h}", sizePx.toString())
}

@Serializable
data class Song(
    val id: String,
    val title: String,
    val artistName: String,
    val albumName: String,
    val durationMs: Long,
    val artwork: Artwork? = null,
    val isExplicit: Boolean = false,
    val supportsLossless: Boolean = false,
    val supportsDolbyAtmos: Boolean = false,
)

@Serializable
data class Album(
    val id: String,
    val title: String,
    val artistName: String,
    val releaseYear: Int? = null,
    val artwork: Artwork? = null,
    val trackCount: Int = 0,
)

@Serializable
data class Playlist(
    val id: String,
    val name: String,
    val curatorName: String? = null,
    val description: String? = null,
    val artwork: Artwork? = null,
)

@Serializable
data class RadioStation(
    val id: String,
    val name: String,
    val subtitle: String? = null,
    val isLive: Boolean = false,
    val artwork: Artwork? = null,
)

@Serializable
data class ConcertEvent(
    val id: String,
    val artistName: String,
    val venue: String,
    val city: String,
    val dateLabel: String,
    val artwork: Artwork? = null,
)

@Serializable
data class PlaylistDraft(
    val id: String,
    val title: String,
    val description: String,
    val prompt: String,
    val tracks: List<Song>,
)

@Serializable
data class ArtistProfile(
    val id: String,
    val name: String,
    val genre: String,
    val bio: String,
    val artwork: Artwork? = null,
    val latestRelease: Album? = null,
    val topSongs: List<Song> = emptyList(),
    val albums: List<Album> = emptyList(),
    val concerts: List<ConcertEvent> = emptyList(),
)

data class PlaybackSnapshot(
    val currentSong: Song? = null,
    val queue: List<Song> = emptyList(),
    val currentIndex: Int = 0,
    val status: PlaybackStatus = PlaybackStatus.Idle,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val activeAudioQuality: AudioQuality = AudioQuality.HighQuality256,
    val isShuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.Off,
    val isAutoMixEnabled: Boolean = true,
    val volume: Float = 0.72f,
)
