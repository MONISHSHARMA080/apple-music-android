package com.applemusic.android.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.applemusic.android.core.data.MusicCatalogRepository
import com.applemusic.android.core.designsystem.components.ArtistDetailScreen
import com.applemusic.android.core.designsystem.components.MediaDetailScreen
import com.applemusic.android.core.designsystem.liquid.LiquidBottomDock
import com.applemusic.android.core.designsystem.liquid.LiquidTabItem
import com.applemusic.android.core.model.ArtistProfile
import com.applemusic.android.core.model.Song
import com.applemusic.android.core.playback.PlaybackController
import com.applemusic.android.feature.home.HomeScreen
import com.applemusic.android.feature.library.LibraryScreen
import com.applemusic.android.feature.newtab.NewTabScreen
import com.applemusic.android.feature.nowplaying.AccountSheet
import com.applemusic.android.feature.nowplaying.NowPlayingSheet
import com.applemusic.android.feature.radio.RadioScreen
import com.applemusic.android.feature.search.SearchScreen
import com.applemusic.android.navigation.AppleMusicDestination
import com.applemusic.android.navigation.AppleMusicPrimaryDestinations
import com.applemusic.android.navigation.AppleMusicSearchDestination
import com.applemusic.android.navigation.AppleMusicTab
import com.applemusic.android.navigation.ArtistDetailRoute
import com.applemusic.android.navigation.MediaDetailRoute
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AppleMusicAppShell(
    playbackController: PlaybackController,
    catalogRepository: MusicCatalogRepository,
    onLaunchSignIn: () -> Unit,
) {
    val backdrop = rememberLayerBackdrop()
    var activeTab by remember { mutableStateOf<AppleMusicTab>(AppleMusicTab.Home) }

    val tabStacks = remember {
        mapOf<AppleMusicTab, MutableList<AppleMusicDestination>>(
            AppleMusicTab.Home to mutableStateListOf(AppleMusicTab.Home),
            AppleMusicTab.New to mutableStateListOf(AppleMusicTab.New),
            AppleMusicTab.Radio to mutableStateListOf(AppleMusicTab.Radio),
            AppleMusicTab.Library to mutableStateListOf(AppleMusicTab.Library),
            AppleMusicTab.Search to mutableStateListOf(AppleMusicTab.Search),
        )
    }
    val currentBackStack = tabStacks.getValue(activeTab)

    val playbackSnapshot by playbackController.snapshot.collectAsStateWithLifecycle()
    var showNowPlaying by remember { mutableStateOf(false) }
    var showAccount by remember { mutableStateOf(false) }
    var tabBarMinimized by remember { mutableStateOf(false) }

    val scrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (!showNowPlaying) {
                    if (available.y < -14f) tabBarMinimized = true
                    else if (available.y > 14f) tabBarMinimized = false
                }
                return Offset.Zero
            }
        }
    }

    val openArtist: (String) -> Unit = { artistName ->
        tabBarMinimized = false
        currentBackStack.add(ArtistDetailRoute(artistName))
    }

    val openDetail: (String, String, String, String) -> Unit = { id, title, subtitle, metadata ->
        tabBarMinimized = false
        if (id == "cat-Artists") {
            currentBackStack.add(ArtistDetailRoute("Luna & The Waves"))
        } else {
            currentBackStack.add(MediaDetailRoute(id, title, subtitle, metadata))
        }
    }

    val primaryTabs = remember {
        AppleMusicPrimaryDestinations.map { LiquidTabItem(it.route, it.label, it.icon) }
    }
    val searchTab = remember {
        LiquidTabItem(
            AppleMusicSearchDestination.route,
            AppleMusicSearchDestination.label,
            AppleMusicSearchDestination.icon,
        )
    }

    SharedTransitionLayout(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollConnection),
    ) {
        val sharedTransitionScope = this@SharedTransitionLayout

        Box(modifier = Modifier.fillMaxSize()) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(backdrop),
                color = MaterialTheme.colorScheme.background,
            ) {
                NavDisplay(
                    backStack = currentBackStack,
                    onBack = {
                        if (currentBackStack.size > 1) {
                            currentBackStack.removeAt(currentBackStack.lastIndex)
                        }
                    },
                    entryProvider = entryProvider {
                        entry<AppleMusicTab.Home> {
                            HomeScreen(
                                onOpenAccount = { showAccount = true },
                                onOpenDetail = openDetail,
                            )
                        }
                        entry<AppleMusicTab.New> { NewTabScreen(onOpenDetail = openDetail) }
                        entry<AppleMusicTab.Radio> { RadioScreen() }
                        entry<AppleMusicTab.Library> { LibraryScreen(onOpenDetail = openDetail) }
                        entry<AppleMusicTab.Search> { SearchScreen(onOpenDetail = openDetail) }
                        entry<MediaDetailRoute> { detail ->
                            var tracks by remember(detail.id) { mutableStateOf<List<Song>>(emptyList()) }
                            LaunchedEffect(detail.id) {
                                tracks = catalogRepository.loadCollectionTracks(
                                    collectionId = detail.id,
                                    collectionTitle = detail.title,
                                    collectionArtist = detail.subtitle,
                                )
                            }
                            MediaDetailScreen(
                                id = detail.id,
                                title = detail.title,
                                subtitle = detail.subtitle,
                                metadata = detail.metadata,
                                artwork = tracks.firstOrNull()?.artwork,
                                tracks = tracks,
                                onBack = {
                                    if (currentBackStack.size > 1) {
                                        currentBackStack.removeAt(currentBackStack.lastIndex)
                                    }
                                },
                                onPlayAll = { playbackController.playQueue(tracks, 0) },
                                onShuffleAll = {
                                    playbackController.toggleShuffle()
                                    playbackController.playQueue(tracks.shuffled(), 0)
                                },
                                onPlayTrack = { clicked ->
                                    val idx = tracks.indexOfFirst { it.id == clicked.id }.coerceAtLeast(0)
                                    playbackController.playQueue(tracks, idx)
                                },
                                onArtistClick = if (detail.subtitle != "Apple Music" && detail.subtitle != "Your Library") {
                                    openArtist
                                } else {
                                    null
                                },
                            )
                        }
                        entry<ArtistDetailRoute> { route ->
                            var profile by remember(route.artistName) {
                                mutableStateOf<ArtistProfile?>(null)
                            }
                            LaunchedEffect(route.artistName) {
                                profile = catalogRepository.loadArtistProfile(route.artistName)
                            }
                            profile?.let { artist ->
                                ArtistDetailScreen(
                                    artist = artist,
                                    onBack = {
                                        if (currentBackStack.size > 1) {
                                            currentBackStack.removeAt(currentBackStack.lastIndex)
                                        }
                                    },
                                    onPlayTopSongs = { playbackController.playQueue(artist.topSongs, 0) },
                                    onShuffleTopSongs = {
                                        playbackController.toggleShuffle()
                                        playbackController.playQueue(artist.topSongs.shuffled(), 0)
                                    },
                                    onPlaySong = { song ->
                                        val idx = artist.topSongs.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
                                        playbackController.playQueue(artist.topSongs, idx)
                                    },
                                    onOpenAlbum = { album ->
                                        openDetail(
                                            album.id,
                                            album.title,
                                            album.artistName,
                                            "ALBUM · ${album.releaseYear ?: 2026}",
                                        )
                                    },
                                )
                            }
                        }
                    },
                )
            }

            AnimatedVisibility(
                visible = !showNowPlaying,
                enter = fadeIn(spring(stiffness = 420f)),
                exit = fadeOut(spring(stiffness = 420f)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                LiquidBottomDock(
                    backdrop = backdrop,
                    minimized = tabBarMinimized,
                    primaryTabs = primaryTabs,
                    searchTab = searchTab,
                    selectedRoute = activeTab,
                    snapshot = playbackSnapshot,
                    onSelectRoute = { route ->
                        tabBarMinimized = false
                        if (activeTab == route) {
                            while (currentBackStack.size > 1) {
                                currentBackStack.removeAt(currentBackStack.lastIndex)
                            }
                        } else {
                            activeTab = route
                        }
                    },
                    onExpandDock = { tabBarMinimized = false },
                    onTogglePlayPause = playbackController::togglePlayPause,
                    onSkipNext = playbackController::skipToNext,
                    onSkipPrevious = playbackController::skipToPrevious,
                    onOpenNowPlaying = { showNowPlaying = true },
                    sharedTransitionScope = sharedTransitionScope,
                    playerVisibilityScope = this@AnimatedVisibility,
                )
            }

            AnimatedVisibility(
                visible = showNowPlaying,
                enter = fadeIn(spring(stiffness = 380f)),
                exit = fadeOut(spring(stiffness = 380f)),
            ) {
                NowPlayingSheet(
                    onDismiss = { showNowPlaying = false },
                    onOpenArtist = openArtist,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = this@AnimatedVisibility,
                )
            }

            AnimatedVisibility(
                visible = showAccount,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it }),
            ) {
                AccountSheet(
                    onDismiss = { showAccount = false },
                    onLaunchSignIn = onLaunchSignIn,
                )
            }
        }
    }
}
