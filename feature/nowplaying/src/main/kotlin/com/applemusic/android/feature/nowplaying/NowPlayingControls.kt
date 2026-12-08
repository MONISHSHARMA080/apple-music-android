package com.applemusic.android.feature.nowplaying

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Airplay
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.applemusic.android.core.designsystem.components.ArtworkImage
import com.applemusic.android.core.designsystem.liquid.AudioQualityBadge
import com.applemusic.android.core.designsystem.liquid.LiquidGlassCircleButton
import com.applemusic.android.core.designsystem.liquid.LiquidGlassSlider
import com.applemusic.android.core.designsystem.liquid.LiquidGlassSurface
import com.applemusic.android.core.model.AudioQuality
import com.applemusic.android.core.model.Song
import com.kyant.backdrop.Backdrop

@Composable
internal fun NowPlayingCompactHeader(
    backdrop: Backdrop,
    song: Song?,
    isFavorited: Boolean,
    onTapArtwork: () -> Unit,
    onTapArtist: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenActions: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ArtworkImage(
            seedId = song?.id ?: "default",
            artwork = song?.artwork,
            contentDescription = song?.title,
            sizePx = 200,
            fallbackIconSize = 22.dp,
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onTapArtwork),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song?.title ?: "Not Playing",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = song?.artistName ?: "Apple Music",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable(onClick = onTapArtist),
            )
        }
        LiquidGlassCircleButton(
            backdrop = backdrop,
            icon = if (isFavorited) Icons.Rounded.Star else Icons.Rounded.StarOutline,
            contentDescription = "Favorite",
            tint = if (isFavorited) MaterialTheme.colorScheme.primary else Color.White,
            onClick = onToggleFavorite,
            size = 36.dp,
            iconSize = 18.dp,
        )
        LiquidGlassCircleButton(
            backdrop = backdrop,
            icon = Icons.Rounded.MoreHoriz,
            contentDescription = "More",
            tint = Color.White,
            onClick = onOpenActions,
            size = 36.dp,
            iconSize = 18.dp,
        )
    }
}

@Composable
internal fun NowPlayingTrackHeader(
    backdrop: Backdrop,
    song: Song?,
    isFavorited: Boolean,
    onTapArtist: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenActions: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song?.title ?: "Not Playing",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = song?.artistName ?: "Apple Music",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.74f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable(onClick = onTapArtist),
            )
        }
        LiquidGlassCircleButton(
            backdrop = backdrop,
            icon = if (isFavorited) Icons.Rounded.Star else Icons.Rounded.StarOutline,
            contentDescription = "Favorite Song",
            tint = if (isFavorited) MaterialTheme.colorScheme.primary else Color.White,
            onClick = onToggleFavorite,
            size = 36.dp,
            iconSize = 18.dp,
        )
        LiquidGlassCircleButton(
            backdrop = backdrop,
            icon = Icons.Rounded.MoreHoriz,
            contentDescription = "More Options",
            tint = Color.White,
            onClick = onOpenActions,
            size = 36.dp,
            iconSize = 18.dp,
        )
    }
}

@Composable
internal fun NowPlayingScrubber(
    positionMs: Long,
    durationMs: Long,
    activeAudioQuality: AudioQuality,
    onSeekTo: (Long) -> Unit,
) {
    val safeDuration = durationMs.coerceAtLeast(1L)
    val progress = (positionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)

    LiquidGlassSlider(
        value = progress,
        onValueChange = { fraction -> onSeekTo((fraction * safeDuration).toLong()) },
        modifier = Modifier.fillMaxWidth(),
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = formatDuration(positionMs),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.72f),
        )
        AudioQualityBadge(quality = activeAudioQuality)
        Text(
            text = "-${formatDuration((safeDuration - positionMs).coerceAtLeast(0L))}",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.72f),
        )
    }
}

@Composable
internal fun NowPlayingTransportRow(
    isPlaying: Boolean,
    onPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onPrevious, modifier = Modifier.size(56.dp)) {
            Icon(
                imageVector = Icons.Rounded.SkipPrevious,
                contentDescription = "Previous",
                tint = Color.White,
                modifier = Modifier.size(40.dp),
            )
        }
        IconButton(onClick = onTogglePlayPause, modifier = Modifier.size(72.dp)) {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
                tint = Color.White,
                modifier = Modifier.size(54.dp),
            )
        }
        IconButton(onClick = onNext, modifier = Modifier.size(56.dp)) {
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = "Next",
                tint = Color.White,
                modifier = Modifier.size(40.dp),
            )
        }
    }
}

@Composable
internal fun NowPlayingVolumeRow(
    volume: Float,
    onVolumeChange: (Float) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeDown,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.72f),
            modifier = Modifier.size(18.dp),
        )
        LiquidGlassSlider(
            value = volume,
            onValueChange = onVolumeChange,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.72f),
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
internal fun NowPlayingBottomGlassPill(
    backdrop: Backdrop,
    overlayMode: NowPlayingOverlayMode,
    isAutoMixActive: Boolean,
    onToggleLyrics: () -> Unit,
    onToggleAutoMix: () -> Unit,
    onOpenAudioOutput: () -> Unit,
    onToggleUpNext: () -> Unit,
) {
    LiquidGlassSurface(
        backdrop = backdrop,
        shape = CircleShape,
        contentColor = Color.White,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onToggleLyrics) {
                Icon(
                    imageVector = Icons.Rounded.FormatQuote,
                    contentDescription = "Lyrics",
                    tint = if (overlayMode == NowPlayingOverlayMode.Lyrics) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        Color.White
                    },
                )
            }
            IconButton(onClick = onToggleAutoMix) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "AutoMix",
                    tint = if (isAutoMixActive) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        Color.White.copy(alpha = 0.65f)
                    },
                )
            }
            IconButton(onClick = onOpenAudioOutput) {
                Icon(
                    imageVector = Icons.Rounded.Airplay,
                    contentDescription = "Audio Output",
                    tint = Color.White.copy(alpha = 0.86f),
                )
            }
            IconButton(onClick = onToggleUpNext) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                    contentDescription = "Up Next",
                    tint = if (overlayMode == NowPlayingOverlayMode.UpNext) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        Color.White
                    },
                )
            }
        }
    }
}

private fun formatDuration(ms: Long): String {
    val totalSeconds = (ms / 1_000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}
