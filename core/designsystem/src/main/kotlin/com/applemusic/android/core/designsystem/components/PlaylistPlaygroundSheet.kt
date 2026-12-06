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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.applemusic.android.core.designsystem.liquid.LiquidGlassCapsuleButton
import com.applemusic.android.core.designsystem.liquid.LiquidGlassCircleButton
import com.applemusic.android.core.model.PlaylistDraft
import com.applemusic.android.core.model.Song
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.launch

private val PlaygroundPrompts = listOf(
    "Late night Bengaluru drive",
    "Deep focus ambient coding",
    "Spatial Audio sunrise energy",
    "Rainy acoustic chill",
)

/**
 * Apple Music iOS 26.4 Playlist Playground:
 * Describe a mood or vibe to generate a custom playlist with title, description, and tracklist.
 */
@Composable
fun PlaylistPlaygroundSheet(
    onGenerate: suspend (String) -> PlaylistDraft,
    onPlayDraft: (PlaylistDraft) -> Unit,
    onPlayTrack: (Song) -> Unit,
    onDismiss: () -> Unit,
) {
    val backdrop = rememberLayerBackdrop()
    val scope = rememberCoroutineScope()
    var prompt by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf<PlaylistDraft?>(null) }

    fun generateFor(text: String) {
        if (text.isBlank()) return
        prompt = text
        scope.launch {
            isGenerating = true
            draft = onGenerate(text)
            isGenerating = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 74.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Text(
                    text = "Describe the playlist you want to hear.",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PlaygroundPrompts) { suggestion ->
                        FilterChip(
                            selected = prompt == suggestion,
                            onClick = { generateFor(suggestion) },
                            label = { Text(suggestion) },
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    placeholder = { Text("e.g., Upbeat synthpop for a midnight run…") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Transparent,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item {
                LiquidGlassCapsuleButton(
                    backdrop = backdrop,
                    label = if (isGenerating) "Curating…" else "Generate Playlist",
                    icon = Icons.Rounded.AutoAwesome,
                    contentColor = Color.White,
                    tintOverride = MaterialTheme.colorScheme.primary.copy(alpha = 0.88f),
                    onClick = { generateFor(prompt.ifBlank { PlaygroundPrompts.first() }) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            draft?.let { currentDraft ->
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentDraft.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = currentDraft.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        LiquidGlassCircleButton(
                            backdrop = backdrop,
                            icon = Icons.Rounded.PlayArrow,
                            contentDescription = "Play Generated Playlist",
                            tint = Color.White,
                            tintSurfaceOverride = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                            onClick = {
                                onPlayDraft(currentDraft)
                                onDismiss()
                            },
                            size = 46.dp,
                            iconSize = 24.dp,
                        )
                    }
                }
                items(currentDraft.tracks, key = { it.id }) { song ->
                    SongListRow(
                        song = song,
                        onClick = { onPlayTrack(song) },
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = "Playlist Playground",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            LiquidGlassCircleButton(
                backdrop = backdrop,
                icon = Icons.Rounded.Close,
                contentDescription = "Close Playlist Playground",
                onClick = onDismiss,
                size = 40.dp,
            )
        }
    }
}
