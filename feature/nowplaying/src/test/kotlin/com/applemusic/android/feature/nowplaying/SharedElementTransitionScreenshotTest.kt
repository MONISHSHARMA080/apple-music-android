package com.applemusic.android.feature.nowplaying

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.applemusic.android.core.designsystem.liquid.LiquidBottomDock
import com.applemusic.android.core.designsystem.liquid.LiquidTabItem
import com.applemusic.android.core.designsystem.theme.AppleMusicTheme
import com.applemusic.android.core.playback.MockPlaybackController
import com.github.takahirom.roborazzi.captureRoboImage
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [32], qualifiers = "w412dp-h915dp-night-xxhdpi")
class SharedElementTransitionScreenshotTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @OptIn(ExperimentalSharedTransitionApi::class)
    @Test
    fun captureDockScrollMorphAndNowPlayingSharedTransition() {
        val playbackController = MockPlaybackController()
        val viewModel = NowPlayingViewModel(playbackController)
        var minimized by mutableStateOf(false)
        var showNowPlaying by mutableStateOf(false)

        val primaryTabs = listOf(
            LiquidTabItem("home", "Home", Icons.Rounded.Home),
            LiquidTabItem("new", "New", Icons.Rounded.NewReleases),
            LiquidTabItem("radio", "Radio", Icons.Rounded.Radio),
            LiquidTabItem("library", "Library", Icons.Rounded.LibraryMusic),
        )
        val searchTab = LiquidTabItem("search", "Search", Icons.Rounded.Search)

        composeRule.setContent {
            AppleMusicTheme(darkTheme = true) {
                val backdrop = rememberLayerBackdrop()
                val snapshot by playbackController.snapshot.collectAsStateWithLifecycle()

                SharedTransitionLayout(modifier = Modifier.fillMaxSize()) {
                    val sharedTransitionScope = this@SharedTransitionLayout
                    Box(modifier = Modifier.fillMaxSize()) {
                        MockHomeFeedBackdrop(
                            modifier = Modifier
                                .fillMaxSize()
                                .layerBackdrop(backdrop),
                        )

                        AnimatedVisibility(
                            visible = !showNowPlaying,
                            enter = fadeIn(spring(stiffness = 420f)),
                            exit = fadeOut(spring(stiffness = 420f)),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 18.dp),
                        ) {
                            LiquidBottomDock(
                                backdrop = backdrop,
                                minimized = minimized,
                                primaryTabs = primaryTabs,
                                searchTab = searchTab,
                                selectedRoute = "home",
                                snapshot = snapshot,
                                onSelectRoute = {},
                                onExpandDock = { minimized = false },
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
                                sharedTransitionScope = sharedTransitionScope,
                                animatedVisibilityScope = this@AnimatedVisibility,
                                viewModel = viewModel,
                            )
                        }
                    }
                }
            }
        }

        val outDir = "build/outputs/roborazzi"
        val decorView = composeRule.activity.window.decorView

        // 1. Resting expanded dock (full-width mini-player + 4-tab bar + Search circle)
        composeRule.waitForIdle()
        decorView.captureRoboImage("$outDir/01_dock_expanded.png")

        // 2. Scroll down -> mid-transition deform frame (~96ms into spring)
        composeRule.mainClock.autoAdvance = false
        composeRule.runOnUiThread {
            minimized = true
            Snapshot.sendApplyNotifications()
        }
        repeat(6) { composeRule.mainClock.advanceTimeByFrame() }
        decorView.captureRoboImage("$outDir/02_dock_scroll_morph_mid.png")

        // 3. Settled minimized dock (active tab circle + compact mini-player + Search circle)
        composeRule.mainClock.advanceTimeBy(1_000L)
        composeRule.mainClock.advanceTimeByFrame()
        decorView.captureRoboImage("$outDir/03_dock_minimized.png")

        // 4. Open NowPlayingSheet -> mid-transition shared element frame (~112ms into spring)
        composeRule.runOnUiThread {
            showNowPlaying = true
            Snapshot.sendApplyNotifications()
        }
        repeat(7) { composeRule.mainClock.advanceTimeByFrame() }
        decorView.captureRoboImage("$outDir/04_sheet_open_morph_mid.png")

        // 5. Settled full NowPlayingSheet
        composeRule.mainClock.advanceTimeBy(1_200L)
        composeRule.mainClock.advanceTimeByFrame()
        decorView.captureRoboImage("$outDir/05_sheet_expanded.png")
        composeRule.mainClock.autoAdvance = true
    }

    @OptIn(ExperimentalSharedTransitionApi::class)
    @Test
    fun captureLightModeDockAndNowPlaying() {
        val playbackController = MockPlaybackController()
        val viewModel = NowPlayingViewModel(playbackController)
        var showNowPlaying by mutableStateOf(false)

        val primaryTabs = listOf(
            LiquidTabItem("home", "Home", Icons.Rounded.Home),
            LiquidTabItem("new", "New", Icons.Rounded.NewReleases),
            LiquidTabItem("radio", "Radio", Icons.Rounded.Radio),
            LiquidTabItem("library", "Library", Icons.Rounded.LibraryMusic),
        )
        val searchTab = LiquidTabItem("search", "Search", Icons.Rounded.Search)

        composeRule.setContent {
            AppleMusicTheme(darkTheme = false) {
                val backdrop = rememberLayerBackdrop()
                val snapshot by playbackController.snapshot.collectAsStateWithLifecycle()

                SharedTransitionLayout(modifier = Modifier.fillMaxSize()) {
                    val sharedTransitionScope = this@SharedTransitionLayout
                    Box(modifier = Modifier.fillMaxSize()) {
                        MockHomeFeedBackdrop(
                            darkTheme = false,
                            modifier = Modifier
                                .fillMaxSize()
                                .layerBackdrop(backdrop),
                        )

                        AnimatedVisibility(
                            visible = !showNowPlaying,
                            enter = fadeIn(spring(stiffness = 420f)),
                            exit = fadeOut(spring(stiffness = 420f)),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 18.dp),
                        ) {
                            LiquidBottomDock(
                                backdrop = backdrop,
                                minimized = false,
                                primaryTabs = primaryTabs,
                                searchTab = searchTab,
                                selectedRoute = "home",
                                snapshot = snapshot,
                                onSelectRoute = {},
                                onExpandDock = {},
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
                                sharedTransitionScope = sharedTransitionScope,
                                animatedVisibilityScope = this@AnimatedVisibility,
                                viewModel = viewModel,
                            )
                        }
                    }
                }
            }
        }

        val outDir = "build/outputs/roborazzi"
        val decorView = composeRule.activity.window.decorView

        composeRule.waitForIdle()
        decorView.captureRoboImage("$outDir/06_light_dock_expanded.png")

        composeRule.runOnUiThread {
            showNowPlaying = true
            Snapshot.sendApplyNotifications()
        }
        composeRule.waitForIdle()
        decorView.captureRoboImage("$outDir/07_light_sheet_expanded.png")
    }
}

@Composable
private fun MockHomeFeedBackdrop(
    modifier: Modifier = Modifier,
    darkTheme: Boolean = true,
) {
    val bgColor = if (darkTheme) Color(0xFF0A0A0C) else Color(0xFFF7F7FA)
    val fgColor = if (darkTheme) Color.White else Color(0xFF1C1C1E)
    Column(
        modifier = modifier
            .background(bgColor)
            .padding(horizontal = 20.dp, vertical = 48.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text(
            text = "Home",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = fgColor,
        )
        Text(
            text = "Top Picks for You",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = fgColor.copy(alpha = 0.85f),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(210.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(listOf(Color(0xFFFA233B), Color(0xFF6B1839))),
                    ),
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(210.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF2E5BFF), Color(0xFF151C3A))),
                    ),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Recently Played",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = fgColor.copy(alpha = 0.85f),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            listOf(Color(0xFF8E2DE2), Color(0xFFE65C00), Color(0xFF11998E)).forEach { accent ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(115.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.verticalGradient(listOf(accent, Color(0xFF1C1C1E))),
                        ),
                )
            }
        }
    }
}
