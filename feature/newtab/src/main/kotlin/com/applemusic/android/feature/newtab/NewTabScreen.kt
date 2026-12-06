package com.applemusic.android.feature.newtab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.applemusic.android.core.designsystem.components.EditorialHeroCard
import com.applemusic.android.core.designsystem.components.MediaSquareCard
import com.applemusic.android.core.designsystem.components.SectionHeader
import com.applemusic.android.core.designsystem.components.SongListRow

@Composable
fun NewTabScreen(
    onOpenDetail: (id: String, title: String, subtitle: String, metadata: String) -> Unit = { _, _, _, _ -> },
    viewModel: NewTabViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 190.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Text(
                text = "New",
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(state.feed.featuredAlbums, key = { it.id }) { album ->
                    EditorialHeroCard(
                        id = album.id,
                        eyebrow = "New Album",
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
                    )
                }
            }
        }

        item {
            SectionHeader(
                title = "Top Charts",
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        itemsIndexed(state.feed.topSongs, key = { _, song -> song.id }) { index, song ->
            SongListRow(
                song = song,
                rank = index + 1,
                onClick = { viewModel.playSong(song) },
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        item {
            SectionHeader(
                title = "Spatial Audio & Editorial",
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(state.feed.curatedPlaylists, key = { it.id }) { playlist ->
                    MediaSquareCard(
                        id = playlist.id,
                        title = playlist.name,
                        subtitle = playlist.curatorName ?: "Apple Music",
                        artwork = playlist.artwork,
                        onClick = {
                            onOpenDetail(
                                playlist.id,
                                playlist.name,
                                playlist.curatorName ?: "Apple Music",
                                "SPATIAL AUDIO PLAYLIST",
                            )
                        },
                    )
                }
            }
        }
    }
}
