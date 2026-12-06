package com.applemusic.android.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.applemusic.android.core.designsystem.components.ConcertCard
import com.applemusic.android.core.designsystem.components.EditorialHeroCard
import com.applemusic.android.core.designsystem.components.MediaSquareCard
import com.applemusic.android.core.designsystem.components.SectionHeader
import com.applemusic.android.core.designsystem.liquid.LiquidGlassCircleButton
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

@Composable
fun HomeScreen(
    onOpenAccount: () -> Unit,
    onOpenDetail: (id: String, title: String, subtitle: String, metadata: String) -> Unit = { _, _, _, _ -> },
    onOpenArtist: (String) -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val backdrop = rememberLayerBackdrop()

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
                .statusBarsPadding(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 190.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = "Home", style = MaterialTheme.typography.displaySmall)
                    LiquidGlassCircleButton(
                        backdrop = backdrop,
                        icon = Icons.Rounded.Person,
                        contentDescription = "Account & Settings",
                        tint = MaterialTheme.colorScheme.primary,
                        onClick = onOpenAccount,
                        size = 40.dp,
                        iconSize = 20.dp,
                    )
                }
            }

            item {
                SectionHeader(
                    title = "Top Picks for You",
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(state.feed.topPicks, key = { it.id }) { playlist ->
                        EditorialHeroCard(
                            id = playlist.id,
                            eyebrow = playlist.curatorName ?: "Apple Music",
                            title = playlist.name,
                            subtitle = playlist.description.orEmpty(),
                            artwork = playlist.artwork,
                            onClick = {
                                onOpenDetail(
                                    playlist.id,
                                    playlist.name,
                                    playlist.curatorName ?: "Apple Music",
                                    "PLAYLIST · UPDATED DAILY",
                                )
                            },
                        )
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Recently Played",
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(state.feed.recentlyPlayed, key = { it.id }) { album ->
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
                        )
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Made for You",
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(state.feed.madeForYou, key = { it.id }) { playlist ->
                        MediaSquareCard(
                            id = playlist.id,
                            title = playlist.name,
                            subtitle = playlist.curatorName ?: "Made for You",
                            artwork = playlist.artwork,
                            onClick = {
                                onOpenDetail(
                                    playlist.id,
                                    playlist.name,
                                    playlist.curatorName ?: "Made for You",
                                    "PERSONALIZED MIX",
                                )
                            },
                        )
                    }
                }
            }

            if (state.feed.nearbyConcerts.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Concerts Near You",
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.feed.nearbyConcerts, key = { it.id }) { concert ->
                            ConcertCard(
                                concert = concert,
                                onClick = { onOpenArtist(concert.artistName) },
                            )
                        }
                    }
                }
            }
        }
    }
}
