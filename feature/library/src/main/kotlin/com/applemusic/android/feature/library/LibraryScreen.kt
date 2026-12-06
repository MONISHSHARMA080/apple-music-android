package com.applemusic.android.feature.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.applemusic.android.core.designsystem.components.MediaSquareCard
import com.applemusic.android.core.designsystem.components.SectionHeader
import com.applemusic.android.core.designsystem.liquid.LiquidGlassCircleButton
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

private data class LibraryCategory(
    val label: String,
    val icon: ImageVector,
)

private val LibraryCategories = listOf(
    LibraryCategory("Playlists", Icons.AutoMirrored.Rounded.QueueMusic),
    LibraryCategory("Artists", Icons.Rounded.Person),
    LibraryCategory("Albums", Icons.Rounded.Album),
    LibraryCategory("Songs", Icons.Rounded.MusicNote),
    LibraryCategory("Downloaded", Icons.Rounded.DownloadDone),
)

@Composable
fun LibraryScreen(
    onOpenDetail: (id: String, title: String, subtitle: String, metadata: String) -> Unit = { _, _, _, _ -> },
    onOpenPlaylistPlayground: () -> Unit = {},
    onOpenAccount: () -> Unit = {},
    viewModel: LibraryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val backdrop = rememberLayerBackdrop()

    Box(modifier = Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 190.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = "Library", style = MaterialTheme.typography.displaySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LiquidGlassCircleButton(
                            backdrop = backdrop,
                            icon = Icons.Rounded.Add,
                            contentDescription = "Playlist Playground",
                            tint = MaterialTheme.colorScheme.primary,
                            onClick = onOpenPlaylistPlayground,
                            size = 40.dp,
                            iconSize = 22.dp,
                        )
                        LiquidGlassCircleButton(
                            backdrop = backdrop,
                            icon = Icons.Rounded.Person,
                            contentDescription = "Account",
                            tint = MaterialTheme.colorScheme.primary,
                            onClick = onOpenAccount,
                            size = 40.dp,
                            iconSize = 20.dp,
                        )
                    }
                }
            }

            if (state.pinnedItems.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Pinned",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(state.pinnedItems, key = { it.id }) { pinned ->
                                MediaSquareCard(
                                    id = pinned.id,
                                    title = pinned.title,
                                    subtitle = pinned.subtitle,
                                    width = 112.dp,
                                    onClick = {
                                        onOpenDetail(
                                            pinned.id,
                                            pinned.title,
                                            pinned.subtitle,
                                            pinned.metadata,
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    LibraryCategories.forEachIndexed { index, category ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onOpenDetail(
                                        "cat-${category.label}",
                                        category.label,
                                        "Your Library",
                                        "LIBRARY COLLECTION",
                                    )
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp),
                            )
                            Text(
                                text = category.label,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        if (index < LibraryCategories.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        }
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                SectionHeader(title = "Recently Added", showChevron = false)
            }

            items(state.recentlyAdded, key = { it.id }) { album ->
                MediaSquareCard(
                    id = album.id,
                    title = album.title,
                    subtitle = album.artistName,
                    artwork = album.artwork,
                    onClick = {
                        onOpenDetail(
                            album.id,
                            album.title,
                            album.artistName,
                            "ALBUM · ${album.releaseYear ?: 2026}",
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
