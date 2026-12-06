package com.applemusic.android.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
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
import com.applemusic.android.feature.newtab.NewTabScreen
import com.applemusic.android.feature.radio.RadioScreen
import com.applemusic.android.navigation.AppleMusicPrimaryDestinations
import com.applemusic.android.navigation.AppleMusicSearchDestination
import com.applemusic.android.navigation.AppleMusicTab
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

@Composable
fun AppleMusicAppShell(
    playbackController: PlaybackController,
    onOpenNowPlaying: () -> Unit = {},
    onOpenAccount: () -> Unit = {},
) {
    val backdrop = rememberLayerBackdrop()
    val backStack = remember { mutableStateListOf<AppleMusicTab>(AppleMusicTab.Home) }
    val activeTab = backStack.lastOrNull() ?: AppleMusicTab.Home
    val playbackSnapshot by playbackController.snapshot.collectAsStateWithLifecycle()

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
                    entry<AppleMusicTab.Home> { HomeScreen(onOpenAccount = onOpenAccount) }
                    entry<AppleMusicTab.New> { NewTabScreen() }
                    entry<AppleMusicTab.Radio> { RadioScreen() }
                    entry<AppleMusicTab.Library> { TabPlaceholderScreen("Library", "Playlists, Artists, Albums & Songs") }
                    entry<AppleMusicTab.Search> { TabPlaceholderScreen("Search", "Apple Music Catalog & Your Library") }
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
                onOpenNowPlaying = onOpenNowPlaying,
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
    }
}

@Composable
private fun TabPlaceholderScreen(title: String, subtitle: String) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 180.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(text = title, style = MaterialTheme.typography.displaySmall)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
