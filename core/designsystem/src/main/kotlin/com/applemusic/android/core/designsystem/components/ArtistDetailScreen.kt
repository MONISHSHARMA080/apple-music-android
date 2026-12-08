package com.applemusic.android.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.applemusic.android.core.designsystem.liquid.LiquidGlassCapsuleButton
import com.applemusic.android.core.designsystem.liquid.LiquidGlassCircleButton
import com.applemusic.android.core.designsystem.liquid.LiquidGlassSurface
import com.applemusic.android.core.model.Album
import com.applemusic.android.core.model.ArtistProfile
import com.applemusic.android.core.model.Song
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

/**
 * Apple Music iOS 27 Reimagined Artist Page:
 * - Fullscreen artist-tinted color background complementing the header artwork
 * - Custom artist brand accent color for Play/Shuffle controls & spotlight pill
 * - Curated Featured Content spotlight banner at the top of the page
 */
@Composable
fun ArtistDetailScreen(
    artist: ArtistProfile,
    isFavorited: Boolean,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit,
    onPlayTopSongs: () -> Unit,
    onShuffleTopSongs: () -> Unit,
    onPlaySong: (Song) -> Unit,
    onOpenAlbum: (Album) -> Unit,
    onTrackMoreClick: ((Song) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val backdrop = rememberLayerBackdrop()
    val artistAccent = artist.accentColorArgb?.let { Color(it) } ?: MaterialTheme.colorScheme.primary

    Box(modifier = modifier.fillMaxSize()) {
        // iOS 27 fullscreen color wash complementing the artist header image
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            artistAccent.copy(alpha = 0.28f),
                            artistAccent.copy(alpha = 0.12f),
                            MaterialTheme.colorScheme.background,
                        ),
                    ),
                ),
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop),
            contentPadding = PaddingValues(bottom = 190.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(410.dp),
                ) {
                    ArtworkImage(
                        seedId = artist.id,
                        artwork = artist.artwork,
                        contentDescription = artist.name,
                        sizePx = 1000,
                        fallbackIcon = Icons.Rounded.Person,
                        fallbackIconSize = 112.dp,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.24f),
                                        Color.Transparent,
                                        artistAccent.copy(alpha = 0.35f),
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.92f),
                                    ),
                                ),
                            ),
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        artist.featuredSpotlightTitle?.let { spotlight ->
                            Surface(
                                shape = CircleShape,
                                color = artistAccent.copy(alpha = 0.28f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = spotlight.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = artist.genre.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = artist.name,
                                    style = MaterialTheme.typography.displaySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            LiquidGlassCircleButton(
                                backdrop = backdrop,
                                icon = Icons.Rounded.PlayArrow,
                                contentDescription = "Play ${artist.name}",
                                tint = Color.White,
                                tintSurfaceOverride = artistAccent.copy(alpha = 0.92f),
                                onClick = onPlayTopSongs,
                                size = 50.dp,
                                iconSize = 28.dp,
                            )
                        }

                        LiquidGlassCapsuleButton(
                            backdrop = backdrop,
                            label = "Shuffle",
                            icon = Icons.Rounded.Shuffle,
                            contentColor = artistAccent,
                            onClick = onShuffleTopSongs,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            artist.latestRelease?.let { latest ->
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SectionHeader(title = "Featured Release", showChevron = false)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                                .clickable { onOpenAlbum(latest) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            ArtworkImage(
                                seedId = latest.id,
                                artwork = latest.artwork,
                                contentDescription = latest.title,
                                sizePx = 300,
                                fallbackIconSize = 32.dp,
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${latest.releaseYear ?: 2026} · ALBUM",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = artistAccent,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = latest.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${latest.trackCount.coerceAtLeast(8)} songs · Dolby Atmos",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            if (artist.topSongs.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        SectionHeader(title = "Top Songs")
                        Spacer(modifier = Modifier.height(8.dp))
                        artist.topSongs.take(5).forEachIndexed { index, song ->
                            SongListRow(
                                song = song,
                                onClick = { onPlaySong(song) },
                                onMoreClick = onTrackMoreClick?.let { cb -> { cb(song) } },
                            )
                            if (index < 4 && index < artist.topSongs.lastIndex) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                    modifier = Modifier.padding(start = 60.dp),
                                )
                            }
                        }
                    }
                }
            }

            if (artist.albums.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Albums",
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(artist.albums, key = { it.id }) { album ->
                            MediaSquareCard(
                                id = album.id,
                                title = album.title,
                                subtitle = "${album.releaseYear ?: 2026}",
                                artwork = album.artwork,
                                onClick = { onOpenAlbum(album) },
                            )
                        }
                    }
                }
            }

            if (artist.concerts.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "On Tour · Concerts",
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(artist.concerts, key = { it.id }) { concert ->
                            ConcertCard(concert = concert, onClick = onPlayTopSongs)
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionHeader(title = "About ${artist.name}", showChevron = false)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = artist.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LiquidGlassCircleButton(
                backdrop = backdrop,
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
                onClick = onBack,
                size = 42.dp,
            )

            LiquidGlassSurface(
                backdrop = backdrop,
                shape = CircleShape,
                contentColor = Color.White,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            imageVector = if (isFavorited) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = "Favorite Artist",
                            tint = if (isFavorited) artistAccent else Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = onPlayTopSongs,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreHoriz,
                            contentDescription = "More Artist Options",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}
