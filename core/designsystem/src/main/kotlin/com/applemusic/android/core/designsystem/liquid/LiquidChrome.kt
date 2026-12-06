package com.applemusic.android.core.designsystem.liquid

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.applemusic.android.core.designsystem.components.ArtworkImage
import com.applemusic.android.core.model.AudioQuality
import com.applemusic.android.core.model.PlaybackSnapshot
import com.applemusic.android.core.model.PlaybackStatus
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy

data class LiquidTabItem<T>(
    val route: T,
    val label: String,
    val icon: ImageVector,
)

/**
 * Floating iOS 26 Liquid Glass container for navigation chrome only.
 * Uses symmetric specular rim + subtle outer dark outline for legibility over bright or dark artwork.
 */
@Composable
fun LiquidGlassSurface(
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    refractionHeight: Dp = 12.dp,
    refractionAmount: Dp = 24.dp,
    blurRadius: Dp = 10.dp,
    chromaticAberration: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    val surfaceTint = if (isDark) Color(0x4D1C1C1E) else Color(0x78FFFFFF)
    val rimHighlight = if (isDark) Color(0x40FFFFFF) else Color(0x88FFFFFF)
    val outerOutline = if (isDark) Color(0x33000000) else Color(0x1A000000)

    val glassModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        modifier
            .border(width = 0.5.dp, color = outerOutline, shape = shape)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { shape },
                effects = {
                    vibrancy()
                    blur(blurRadius.toPx())
                    lens(
                        refractionHeight = refractionHeight.toPx(),
                        refractionAmount = refractionAmount.toPx(),
                        chromaticAberration = chromaticAberration,
                    )
                },
                onDrawSurface = {
                    drawRect(surfaceTint)
                },
            )
            .border(width = 0.75.dp, color = rimHighlight, shape = shape)
    } else {
        val fallbackSurface = if (isDark) Color(0xE81C1C1E) else Color(0xEEF2F2F7)
        modifier
            .clip(shape)
            .background(fallbackSurface)
            .border(width = 0.75.dp, color = rimHighlight, shape = shape)
    }

    Box(modifier = glassModifier, content = content)
}

@Composable
fun LiquidGlassCircleButton(
    backdrop: Backdrop,
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    size: Dp = 54.dp,
) {
    LiquidGlassSurface(
        backdrop = backdrop,
        shape = CircleShape,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier
                .align(Alignment.Center)
                .size(22.dp),
        )
    }
}

/**
 * Mirrors Apple Music on iOS 26 (.tabBarMinimizeBehavior(.onScrollDown) + .tabViewBottomAccessory):
 * - Expanded: Floating LiquidMiniPlayer stacked above the 4-tab Liquid Glass capsule + detached Search pill.
 * - Minimized (on scroll down): Single circular active-tab glass button + inline compact Mini-Player + Search pill.
 */
@Composable
fun <T> LiquidBottomDock(
    backdrop: Backdrop,
    minimized: Boolean,
    primaryTabs: List<LiquidTabItem<T>>,
    searchTab: LiquidTabItem<T>,
    selectedRoute: T,
    snapshot: PlaybackSnapshot,
    onSelectRoute: (T) -> Unit,
    onExpandDock: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeTabItem = primaryTabs.firstOrNull { it.route == selectedRoute } ?: primaryTabs.first()

    AnimatedContent(
        targetState = minimized,
        transitionSpec = {
            (fadeIn() togetherWith fadeOut()).using(SizeTransform(clip = false))
        },
        modifier = modifier.fillMaxWidth(),
        label = "liquidBottomDock",
    ) { isMinimized ->
        if (isMinimized) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LiquidGlassCircleButton(
                    backdrop = backdrop,
                    icon = activeTabItem.icon,
                    contentDescription = "Expand ${activeTabItem.label} tabs",
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = onExpandDock,
                    size = 54.dp,
                )

                LiquidMiniPlayer(
                    backdrop = backdrop,
                    snapshot = snapshot,
                    compact = true,
                    onTogglePlayPause = onTogglePlayPause,
                    onSkipNext = onSkipNext,
                    onSkipPrevious = onSkipPrevious,
                    onOpenNowPlaying = onOpenNowPlaying,
                    modifier = Modifier.weight(1f),
                )

                val searchSelected = selectedRoute == searchTab.route
                LiquidGlassCircleButton(
                    backdrop = backdrop,
                    icon = Icons.Rounded.Search,
                    contentDescription = searchTab.label,
                    tint = if (searchSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    onClick = { onSelectRoute(searchTab.route) },
                    size = 54.dp,
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LiquidMiniPlayer(
                    backdrop = backdrop,
                    snapshot = snapshot,
                    compact = false,
                    onTogglePlayPause = onTogglePlayPause,
                    onSkipNext = onSkipNext,
                    onSkipPrevious = onSkipPrevious,
                    onOpenNowPlaying = onOpenNowPlaying,
                )

                LiquidBottomTabBar(
                    backdrop = backdrop,
                    primaryTabs = primaryTabs,
                    searchTab = searchTab,
                    selectedRoute = selectedRoute,
                    onSelectRoute = onSelectRoute,
                )
            }
        }
    }
}

@Composable
fun <T> LiquidBottomTabBar(
    backdrop: Backdrop,
    primaryTabs: List<LiquidTabItem<T>>,
    searchTab: LiquidTabItem<T>,
    selectedRoute: T,
    onSelectRoute: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LiquidGlassSurface(
            backdrop = backdrop,
            shape = CircleShape,
            modifier = Modifier.weight(1f),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 5.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                primaryTabs.forEach { tab ->
                    val selected = selectedRoute == tab.route
                    val tint = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    val pillBg = if (selected) {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f)
                    } else {
                        Color.Transparent
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(pillBg)
                            .clickable { onSelectRoute(tab.route) }
                            .padding(vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = tint,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        val searchSelected = selectedRoute == searchTab.route
        LiquidGlassCircleButton(
            backdrop = backdrop,
            icon = Icons.Rounded.Search,
            contentDescription = searchTab.label,
            tint = if (searchSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            onClick = { onSelectRoute(searchTab.route) },
            size = 54.dp,
        )
    }
}

/**
 * Floating Liquid Glass Mini-Player supporting both expanded and inline minimized placements,
 * plus horizontal swipe left/right to skip next/previous track just like iOS 26 Apple Music.
 */
@Composable
fun LiquidMiniPlayer(
    backdrop: Backdrop,
    snapshot: PlaybackSnapshot,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onSkipPrevious: () -> Unit = {},
) {
    val song = snapshot.currentSong
    val isPlaying = snapshot.status == PlaybackStatus.Playing
    var dragAccumulated by remember { mutableFloatStateOf(0f) }

    val shape = if (compact) CircleShape else RoundedCornerShape(20.dp)
    LiquidGlassSurface(
        backdrop = backdrop,
        shape = shape,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccumulated = 0f },
                    onHorizontalDrag = { _, dragAmount -> dragAccumulated += dragAmount },
                    onDragEnd = {
                        if (dragAccumulated < -64f) onSkipNext()
                        else if (dragAccumulated > 64f) onSkipPrevious()
                        dragAccumulated = 0f
                    },
                )
            }
            .clickable(onClick = onOpenNowPlaying),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = if (compact) 8.dp else 10.dp,
                    end = 4.dp,
                    top = if (compact) 6.dp else 7.dp,
                    bottom = if (compact) 6.dp else 7.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ArtworkImage(
                seedId = song?.id ?: "default",
                artwork = song?.artwork,
                contentDescription = song?.title,
                sizePx = 160,
                fallbackIconSize = 20.dp,
                modifier = Modifier
                    .size(if (compact) 36.dp else 38.dp)
                    .clip(RoundedCornerShape(if (compact) 18.dp else 9.dp)),
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song?.title ?: "Not Playing",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = song?.artistName ?: "Apple Music",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(onClick = onTogglePlayPause, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                )
            }

            if (!compact) {
                IconButton(onClick = onSkipNext, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next",
                    )
                }
            }
        }
    }
}

@Composable
fun AudioQualityBadge(
    quality: AudioQuality,
    modifier: Modifier = Modifier,
) {
    val label = when (quality) {
        AudioQuality.DolbyAtmos -> "Dolby Atmos"
        AudioQuality.HiResLossless -> "Hi-Res Lossless"
        AudioQuality.Lossless -> "Lossless"
        AudioQuality.HighQuality256 -> "AAC 256"
        AudioQuality.HighEfficiency -> "HE-AAC"
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                modifier = Modifier.size(12.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
