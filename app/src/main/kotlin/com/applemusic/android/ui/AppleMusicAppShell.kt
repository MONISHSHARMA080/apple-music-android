package com.applemusic.android.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.applemusic.android.core.data.MusicCatalogRepository
import com.applemusic.android.core.data.UserPreferencesRepository
import com.applemusic.android.core.designsystem.components.ArtistDetailScreen
import com.applemusic.android.core.designsystem.components.ArtworkImage
import com.applemusic.android.core.designsystem.components.MediaDetailScreen
import com.applemusic.android.core.designsystem.components.PlaylistPlaygroundSheet
import com.applemusic.android.core.designsystem.components.SongActionSheet
import com.applemusic.android.core.designsystem.liquid.LiquidBottomDock
import com.applemusic.android.core.designsystem.liquid.LiquidGlassCircleButton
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
import com.applemusic.android.navigation.ArtistsDirectoryRoute
import com.applemusic.android.navigation.MediaDetailRoute
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.launch

@Composable
fun AppleMusicAppShell(
    playbackController: PlaybackController,
    catalogRepository: MusicCatalogRepository,
    preferencesRepository: UserPreferencesRepository,
    onLaunchSignIn: () -> Unit,
) {
    val backdrop = rememberLayerBackdrop()
    val scope = rememberCoroutineScope()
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
    val pinnedIds by preferencesRepository.pinnedIds.collectAsStateWithLifecycle(initialValue = emptySet())
    val favoriteIds by preferencesRepository.favoriteIds.collectAsStateWithLifecycle(initialValue = emptySet())

    var showNowPlaying by remember { mutableStateOf(false) }
    var showAccount by remember { mutableStateOf(false) }
    var showPlaylistPlayground by remember { mutableStateOf(false) }
    var actionSheetSong by remember { mutableStateOf<Song?>(null) }
    var tabBarMinimized by remember { mutableStateOf(false) }

    val scrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -14f) tabBarMinimized = true
                else if (available.y > 14f) tabBarMinimized = false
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
            currentBackStack.add(ArtistsDirectoryRoute)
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollConnection),
    ) {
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
                            onOpenArtist = openArtist,
                        )
                    }
                    entry<AppleMusicTab.New> { NewTabScreen(onOpenDetail = openDetail) }
                    entry<AppleMusicTab.Radio> { RadioScreen() }
                    entry<AppleMusicTab.Library> {
                        LibraryScreen(
                            onOpenDetail = openDetail,
                            onOpenPlaylistPlayground = { showPlaylistPlayground = true },
                            onOpenAccount = { showAccount = true },
                        )
                    }
                    entry<AppleMusicTab.Search> { SearchScreen(onOpenDetail = openDetail) }
                    entry<ArtistsDirectoryRoute> {
                        var artists by remember { mutableStateOf<List<ArtistProfile>>(emptyList()) }
                        LaunchedEffect(Unit) {
                            artists = catalogRepository.loadLibraryArtists()
                        }
                        ArtistsDirectoryScreen(
                            artists = artists,
                            onBack = {
                                if (currentBackStack.size > 1) {
                                    currentBackStack.removeAt(currentBackStack.lastIndex)
                                }
                            },
                            onSelectArtist = { openArtist(it.name) },
                        )
                    }
                    entry<MediaDetailRoute> { detail ->
                        val isAlbum = detail.metadata.startsWith("ALBUM", ignoreCase = true)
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
                            isAlbum = isAlbum,
                            isPinned = detail.id in pinnedIds,
                            onTogglePin = { scope.launch { preferencesRepository.togglePin(detail.id) } },
                            onTrackMoreClick = { song -> actionSheetSong = song },
                            onBack = {
                                if (currentBackStack.size > 1) {
                                    currentBackStack.removeAt(currentBackStack.lastIndex)
                                }
                            },
                            onPlayAll = { playbackController.playQueue(tracks, 0, isAlbumPlayback = isAlbum) },
                            onShuffleAll = {
                                playbackController.toggleShuffle()
                                playbackController.playQueue(tracks.shuffled(), 0, isAlbumPlayback = isAlbum)
                            },
                            onPlayTrack = { clicked ->
                                val idx = tracks.indexOfFirst { it.id == clicked.id }.coerceAtLeast(0)
                                playbackController.playQueue(tracks, idx, isAlbumPlayback = isAlbum)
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
                                isFavorited = artist.id in favoriteIds,
                                onToggleFavorite = {
                                    scope.launch { preferencesRepository.toggleFavorite(artist.id) }
                                },
                                onTrackMoreClick = { song -> actionSheetSong = song },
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
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
        )

        AnimatedVisibility(
            visible = showNowPlaying,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
        ) {
            NowPlayingSheet(
                onDismiss = { showNowPlaying = false },
                onOpenArtist = openArtist,
                onOpenSongActions = { song -> actionSheetSong = song },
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

        AnimatedVisibility(
            visible = showPlaylistPlayground,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
        ) {
            PlaylistPlaygroundSheet(
                onGenerate = { prompt -> catalogRepository.generatePlaylistFromPrompt(prompt) },
                onPlayDraft = { draft -> playbackController.playQueue(draft.tracks, 0) },
                onPlayTrack = playbackController::playSong,
                onDismiss = { showPlaylistPlayground = false },
            )
        }

        actionSheetSong?.let { song ->
            SongActionSheet(
                song = song,
                isFavorited = song.id in favoriteIds,
                isPinned = song.id in pinnedIds,
                onDismiss = { actionSheetSong = null },
                onPlayNext = { playbackController.playNext(song) },
                onPlayLast = { playbackController.playLast(song) },
                onToggleFavorite = { scope.launch { preferencesRepository.toggleFavorite(song.id) } },
                onTogglePin = { scope.launch { preferencesRepository.togglePin(song.id) } },
                onGoToArtist = {
                    showNowPlaying = false
                    openArtist(song.artistName)
                },
            )
        }
    }
}

@Composable
private fun ArtistsDirectoryScreen(
    artists: List<ArtistProfile>,
    onBack: () -> Unit,
    onSelectArtist: (ArtistProfile) -> Unit,
) {
    val backdrop = rememberLayerBackdrop()
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 64.dp, bottom = 190.dp),
        ) {
            item {
                Text(
                    text = "Artists",
                    style = MaterialTheme.typography.displaySmall,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
            }
            items(artists, key = { it.id }) { artist ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectArtist(artist) }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    ArtworkImage(
                        seedId = artist.id,
                        artwork = artist.artwork,
                        contentDescription = artist.name,
                        sizePx = 160,
                        fallbackIcon = Icons.Rounded.Person,
                        fallbackIconSize = 24.dp,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = artist.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = artist.genre,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            }
        }

        LiquidGlassCircleButton(
            backdrop = backdrop,
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Back",
            tint = MaterialTheme.colorScheme.primary,
            onClick = onBack,
            size = 42.dp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        )
    }
}
