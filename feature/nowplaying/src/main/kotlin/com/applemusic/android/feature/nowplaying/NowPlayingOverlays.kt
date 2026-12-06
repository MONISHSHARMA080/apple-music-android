package com.applemusic.android.feature.nowplaying

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.applemusic.android.core.designsystem.components.SongListRow
import com.applemusic.android.core.designsystem.liquid.LiquidGlassCircleButton
import com.applemusic.android.core.designsystem.liquid.LiquidGlassSurface
import com.applemusic.android.core.model.LyricLine
import com.applemusic.android.core.model.RepeatMode
import com.applemusic.android.core.model.Song
import com.kyant.backdrop.Backdrop

@Composable
internal fun NowPlayingLyricsPane(
    backdrop: Backdrop,
    lyrics: List<LyricLine>,
    positionMs: Long,
    showTranslation: Boolean,
    showPronunciation: Boolean,
    onToggleTranslation: () -> Unit,
    onTogglePronunciation: () -> Unit,
    onSeekTo: (Long) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        ) {
            LyricsPillToggle(
                backdrop = backdrop,
                icon = Icons.Rounded.RecordVoiceOver,
                label = "Pronunciation",
                active = showPronunciation,
                onClick = onTogglePronunciation,
            )
            LyricsPillToggle(
                backdrop = backdrop,
                icon = Icons.Rounded.Translate,
                label = "Translate",
                active = showTranslation,
                onClick = onToggleTranslation,
            )
        }
        if (lyrics.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Lyrics aren't available for this track yet.",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.65f),
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                items(lyrics, key = { it.timestampMs }) { line ->
                    val isActive = positionMs >= line.timestampMs
                    Column(modifier = Modifier.clickable { onSeekTo(line.timestampMs) }) {
                        Text(
                            text = line.text,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) Color.White else Color.White.copy(alpha = 0.36f),
                        )
                        if (showPronunciation && !line.pronunciation.isNullOrBlank()) {
                            Text(
                                text = line.pronunciation.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.72f),
                            )
                        }
                        if (showTranslation && !line.translation.isNullOrBlank()) {
                            Text(
                                text = line.translation.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LyricsPillToggle(
    backdrop: Backdrop,
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    LiquidGlassSurface(
        backdrop = backdrop,
        shape = CircleShape,
        tintOverride = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.85f) else null,
        contentColor = Color.White,
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
            )
        }
    }
}

@Composable
internal fun NowPlayingUpNextPane(
    backdrop: Backdrop,
    upNext: List<Song>,
    isShuffleEnabled: Boolean,
    repeatMode: RepeatMode,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onPlaySong: (Song) -> Unit,
    onOpenSongActions: (Song) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Playing Next",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LiquidGlassCircleButton(
                        backdrop = backdrop,
                        icon = Icons.Rounded.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (isShuffleEnabled) MaterialTheme.colorScheme.primary else Color.White,
                        onClick = onToggleShuffle,
                        size = 38.dp,
                        iconSize = 18.dp,
                    )
                    LiquidGlassCircleButton(
                        backdrop = backdrop,
                        icon = if (repeatMode == RepeatMode.One) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                        contentDescription = "Repeat",
                        tint = if (repeatMode != RepeatMode.Off) MaterialTheme.colorScheme.primary else Color.White,
                        onClick = onCycleRepeat,
                        size = 38.dp,
                        iconSize = 18.dp,
                    )
                }
            }
        }
        items(upNext, key = { it.id }) { queuedSong ->
            SongListRow(
                song = queuedSong,
                onClick = { onPlaySong(queuedSong) },
                onMoreClick = { onOpenSongActions(queuedSong) },
            )
        }
    }
}
