package com.applemusic.android.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.applemusic.android.core.designsystem.liquid.LiquidBottomTabBar
import com.applemusic.android.core.designsystem.liquid.LiquidMiniPlayer
import com.applemusic.android.core.designsystem.liquid.LiquidTabItem
import com.applemusic.android.core.playback.PlaybackController
import com.applemusic.android.feature.home.HomeScreen
import com.applemusic.android.feature.library.LibraryScreen
import com.applemusic.android.feature.newtab.NewTabScreen
import com.applemusic.android.feature.nowplaying.AccountSheet
import com.applemusic.android.feature.nowplaying.NowPlayingSheet
import com.applemusic.android.feature.radio.RadioScreen
import com.applemusic.android.feature.search.SearchScreen
import com.applemusic.android.navigation.AppleMusicPrimaryDestinations
import com.applemusic.android.navigation.AppleMusicSearchDestination
import com.applemusic.android.navigation.AppleMusicTab
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

@Composable
fun AppleMusicAppShell(
    playbackController: PlaybackController,
    onLaunchSignIn: () -> Unit,
) {
    val backdrop = rememberLayerBackdrop()
    val backStack = remember { mutableStateListOf<AppleMusicTab>(AppleMusicTab.Home) }
    val activeTab = backStack.lastOrNull() ?: AppleMusicTab.Home
    val playbackSnapshot by playbackController.snapshot.collectAsStateWithLifecycle()

    var showNowPlaying by remember { mutableStateOf(false) }
    var showAccount by remember { mutableStateOf(false) }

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

    Box(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop),
            color = MaterialTheme.colorScheme.background,
        ) {
            NavDisplay(
                backStack = backStack,
                onBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) },
                entryProvider = entryProvider {
                    entry<AppleMusicTab.Home> { HomeScreen(onOpenAccount = { showAccount = true }) }
                    entry<AppleMusicTab.New> { NewTabScreen() }
                    entry<AppleMusicTab.Radio> { RadioScreen() }
                    entry<AppleMusicTab.Library> { LibraryScreen() }
                    entry<AppleMusicTab.Search> { SearchScreen() }
                },
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LiquidMiniPlayer(
                backdrop = backdrop,
                snapshot = playbackSnapshot,
                onTogglePlayPause = playbackController::togglePlayPause,
                onSkipNext = playbackController::skipToNext,
                onOpenNowPlaying = { showNowPlaying = true },
            )

            LiquidBottomTabBar(
                backdrop = backdrop,
                primaryTabs = primaryTabs,
                searchTab = searchTab,
                selectedRoute = activeTab,
                onSelectRoute = { route ->
                    if (activeTab != route) {
                        backStack.clear()
                        backStack.add(route)
                    }
                },
            )
        }

        AnimatedVisibility(
            visible = showNowPlaying,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
        ) {
            NowPlayingSheet(onDismiss = { showNowPlaying = false })
        }

        if (showAccount) {
            AccountSheet(
                onDismiss = { showAccount = false },
                onLaunchSignIn = onLaunchSignIn,
            )
        }
    }
}
