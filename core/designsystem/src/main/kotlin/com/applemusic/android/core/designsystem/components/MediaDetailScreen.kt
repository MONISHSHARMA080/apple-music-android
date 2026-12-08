package com.applemusic.android.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Explicit
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.applemusic.android.core.designsystem.liquid.AudioQualityBadge
import com.applemusic.android.core.designsystem.liquid.LiquidGlassCapsuleButton
import com.applemusic.android.core.designsystem.liquid.LiquidGlassCircleButton
import com.applemusic.android.core.designsystem.liquid.LiquidGlassSurface
import com.applemusic.android.core.designsystem.theme.LocalIsDarkTheme
import com.applemusic.android.core.model.Artwork
import com.applemusic.android.core.model.AudioQuality
import com.applemusic.android.core.model.Song
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

/**
 * Apple Music iOS 26.4 Liquid Glass Album & Playlist detail page:
 * - Full-bleed artwork-tinted background blending into the tracklist
 * - Floating Liquid Glass circular Back + Add/More top controls
 * - Liquid Glass Play & Shuffle capsule buttons refracting the hero backdrop
 * - Clean numbered Album track rows (no duplicate cover thumbnails) vs thumbnail rows for Playlists
 */
@Composable
fun MediaDetailScreen(
    id: String,
    title: String,
    subtitle: String,
    metadata: String,
    artwork: Artwork?,
    tracks: List<Song>,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onShuffleAll: () -> Unit,
    onPlayTrack: (Song) -> Unit,
    modifier: Modifier = Modifier,
    isAlbum: Boolean = metadata.startsWith("ALBUM", ignoreCase = true),
    onArtistClick: ((String) -> Unit)? = null,
) {
    val backdrop = rememberLayerBackdrop()
    var isAdded by remember(id) { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        // Content layer captured by Kyant0 Backdrop for live Liquid Glass refraction
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
                .background(MaterialTheme.colorScheme.background),
        ) {
            // Full-bleed artwork-derived ambient background
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(480.dp)
                    .background(artworkBrushFor(id))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.12f),
                                MaterialTheme.colorScheme.background.copy(alpha = 0.58f),
                                MaterialTheme.colorScheme.background,
                            ),
                        ),
                    ),
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 88.dp, bottom = 190.dp),
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        ArtworkImage(
                            seedId = id,
                            artwork = artwork,
                            contentDescription = title,
                            sizePx = 900,
                            fallbackIconSize = 72.dp,
                            modifier = Modifier
                                .fillMaxWidth(0.68f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(18.dp)),
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            modifier = if (onArtistClick != null) {
                                Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onArtistClick(subtitle) }
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            } else {
                                Modifier
                            },
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = metadata,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            AudioQualityBadge(quality = AudioQuality.Lossless)
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // iOS 26 Liquid Glass Play & Shuffle capsule pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            LiquidGlassCapsuleButton(
                                backdrop = backdrop,
                                label = "Play",
                                icon = Icons.Rounded.PlayArrow,
                                contentColor = Color.White,
                                tintOverride = MaterialTheme.colorScheme.primary.copy(alpha = 0.86f),
                                onClick = onPlayAll,
                                modifier = Modifier.weight(1f),
                            )
                            LiquidGlassCapsuleButton(
                                backdrop = backdrop,
                                label = "Shuffle",
                                icon = Icons.Rounded.Shuffle,
                                contentColor = MaterialTheme.colorScheme.primary,
                                onClick = onShuffleAll,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Spacer(modifier = Modifier.height(22.dp))
                    }
                }

                itemsIndexed(tracks, key = { _, track -> track.id }) { index, track ->
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        if (isAlbum) {
                            AlbumTrackRow(
                                number = index + 1,
                                song = track,
                                onClick = { onPlayTrack(track) },
                            )
                        } else {
                            SongListRow(
                                song = track,
                                rank = index + 1,
                                onClick = { onPlayTrack(track) },
                            )
                        }
                        if (index < tracks.lastIndex) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                modifier = Modifier.padding(start = if (isAlbum) 32.dp else 60.dp),
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "${tracks.size} songs · Lossless · Dolby Atmos",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
            }
        }

        // Floating iOS 26 Liquid Glass Top Bar (always dark glass over artwork hero gradient)
        CompositionLocalProvider(LocalIsDarkTheme provides true) {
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
                        onClick = { isAdded = !isAdded },
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            imageVector = if (isAdded) Icons.Rounded.Check else Icons.Rounded.Add,
                            contentDescription = if (isAdded) "In Library" else "Add to Library",
                            tint = if (isAdded) MaterialTheme.colorScheme.primary else Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = onPlayAll,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreHoriz,
                            contentDescription = "More options",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun AlbumTrackRow(
    number: Int,
    song: Song,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = number.toString(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(22.dp),
            textAlign = TextAlign.Center,
        )
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (song.isExplicit) {
                    Icon(
                        imageVector = Icons.Rounded.Explicit,
                        contentDescription = "Explicit",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
        Icon(
            imageVector = Icons.Rounded.MoreHoriz,
            contentDescription = "Track options",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}
