package com.applemusic.android.core.designsystem.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.applemusic.android.core.designsystem.liquid.AudioQualityBadge
import com.applemusic.android.core.model.AudioQuality
import com.applemusic.android.core.model.AutoMixEffectStyle
import com.applemusic.android.core.model.Song

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongActionSheet(
    song: Song,
    isFavorited: Boolean,
    isPinned: Boolean,
    onDismiss: () -> Unit,
    onPlayNext: () -> Unit,
    onPlayLast: () -> Unit,
    onToggleFavorite: () -> Unit,
    onTogglePin: () -> Unit,
    onGoToArtist: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = 12.dp),
            ) {
                ArtworkImage(
                    seedId = song.id,
                    artwork = song.artwork,
                    contentDescription = song.title,
                    sizePx = 160,
                    fallbackIconSize = 22.dp,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(10.dp)),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${song.artistName} · ${song.albumName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))

            ActionSheetRow(
                icon = Icons.AutoMirrored.Rounded.PlaylistPlay,
                label = "Play Next",
                onClick = {
                    onPlayNext()
                    onDismiss()
                },
            )
            ActionSheetRow(
                icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                label = "Play Last",
                onClick = {
                    onPlayLast()
                    onDismiss()
                },
            )
            ActionSheetRow(
                icon = if (isFavorited) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                label = if (isFavorited) "Undo Favorite" else "Favorite",
                tint = if (isFavorited) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                onClick = {
                    onToggleFavorite()
                    onDismiss()
                },
            )
            ActionSheetRow(
                icon = Icons.Rounded.PushPin,
                label = if (isPinned) "Unpin from Library" else "Pin to Top of Library",
                tint = if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                onClick = {
                    onTogglePin()
                    onDismiss()
                },
            )
            ActionSheetRow(
                icon = Icons.Rounded.Person,
                label = "Go to Artist",
                onClick = {
                    onDismiss()
                    onGoToArtist()
                },
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

/**
 * iOS 27 Audio Output & Enhanced AutoMix sheet:
 * Shows active quality, output device, AutoMix effect palette (Dynamic, Loop & Reverb, Delay Blend),
 * and clearly indicates when AutoMix is paused for Album playback per iOS 27.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioOutputSheet(
    activeQuality: AudioQuality,
    isAutoMixEnabled: Boolean,
    isAlbumPlayback: Boolean = false,
    autoMixEffectStyle: AutoMixEffectStyle = AutoMixEffectStyle.Dynamic,
    onToggleAutoMix: () -> Unit,
    onSelectAutoMixStyle: (AutoMixEffectStyle) -> Unit = {},
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Audio Output",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                AudioQualityBadge(quality = activeQuality)
            }

            ActionSheetRow(
                icon = Icons.Rounded.Speaker,
                label = "This Android Device (Active)",
                tint = MaterialTheme.colorScheme.primary,
                onClick = onDismiss,
            )
            ActionSheetRow(
                icon = Icons.Rounded.Headphones,
                label = "Spatial Audio Headphones",
                onClick = onDismiss,
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Column {
                        Text(text = "Enhanced AutoMix", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = if (isAlbumPlayback) {
                                "Paused during Album playback so releases play as intended"
                            } else {
                                "iOS 27 looping, reverb & delay beatmatched transitions"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Switch(
                    checked = isAutoMixEnabled && !isAlbumPlayback,
                    enabled = !isAlbumPlayback,
                    onCheckedChange = { onToggleAutoMix() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                    ),
                )
            }

            if (isAutoMixEnabled && !isAlbumPlayback) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AutoMixEffectStyle.entries.forEach { style ->
                        FilterChip(
                            selected = autoMixEffectStyle == style,
                            onClick = { onSelectAutoMixStyle(style) },
                            label = { Text(style.label) },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ActionSheetRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = tint,
        )
    }
}
