package com.applemusic.android.core.designsystem.liquid

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.applemusic.android.core.designsystem.components.ArtworkImage
import com.applemusic.android.core.designsystem.theme.LocalLiquidGlassConfig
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
 * Floating iOS 27 Liquid Glass container for navigation & transport chrome.
 * - Continuously interpolates blur, surface tint, and chromatic refraction from LocalLiquidGlassConfig.tintLevel (0f..1f).
 * - Honors separate iOS 27 accessibility overrides: reduceTransparency & increaseContrast.
 * - Uses iOS 27 uniform refraction + darker outer edge definition + directional specular rim.
 */
@Composable
fun LiquidGlassSurface(
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    refractionHeight: Dp = 14.dp,
    refractionAmount: Dp = 24.dp,
    blurRadius: Dp = 12.dp,
    chromaticAberration: Boolean = true,
    tintOverride: Color? = null,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    val config = LocalLiquidGlassConfig.current
    val t = config.tintLevel.coerceIn(0f, 1f)

    // Continuous iOS 27 transparency interpolation (0.0 Ultra Clear -> 0.5 Default -> 1.0 Fully Tinted)
    val baseAlpha = if (isDark) (0.24f + 0.54f * t) else (0.42f + 0.44f * t)
    val surfaceTint = tintOverride ?: if (isDark) {
        Color(0xFF16161A).copy(alpha = baseAlpha)
    } else {
        Color(0xFFF5F5FA).copy(alpha = baseAlpha)
    }

    val rimAlpha = if (config.increaseContrast) 0.85f else if (isDark) 0.42f else 0.78f
    val specularRim = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = rimAlpha),
            Color.White.copy(alpha = rimAlpha * 0.25f),
            Color.White.copy(alpha = rimAlpha * 0.65f),
        ),
    )
    val outerEdgeColor = Color.Black.copy(alpha = if (config.increaseContrast) 0.55f else 0.22f)
    val effectiveBlur = blurRadius + (10f * t).dp
    val useRealShader = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !config.reduceTransparency

    val glassModifier = if (useRealShader) {
        modifier
            .border(width = 0.5.dp, color = outerEdgeColor, shape = shape)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { shape },
                effects = {
                    vibrancy()
                    blur(effectiveBlur.toPx())
                    lens(
                        refractionHeight = refractionHeight.toPx(),
                        refractionAmount = refractionAmount.toPx(),
                        chromaticAberration = chromaticAberration && t < 0.65f,
                    )
                },
                onDrawSurface = {
                    drawRect(surfaceTint)
                },
            )
            .border(
                width = if (config.increaseContrast) 1.25.dp else 0.85.dp,
                brush = specularRim,
                shape = shape,
            )
    } else {
        val fallbackSurface = tintOverride ?: if (isDark) Color(0xF21C1C1E) else Color(0xF5F2F2F7)
        modifier
            .clip(shape)
            .background(fallbackSurface)
            .border(
                width = if (config.increaseContrast) 1.25.dp else 0.85.dp,
                brush = specularRim,
                shape = shape,
            )
    }

    Box(modifier = glassModifier) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}

@Composable
fun LiquidGlassCircleButton(
    backdrop: Backdrop,
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    tintSurfaceOverride: Color? = null,
    size: Dp = 44.dp,
    iconSize: Dp = 20.dp,
) {
    LiquidGlassSurface(
        backdrop = backdrop,
        shape = CircleShape,
        tintOverride = tintSurfaceOverride,
        contentColor = tint,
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
                .size(iconSize),
        )
    }
}

@Composable
fun LiquidGlassCapsuleButton(
    backdrop: Backdrop,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    contentColor: Color = MaterialTheme.colorScheme.primary,
    tintOverride: Color? = null,
) {
    LiquidGlassSurface(
        backdrop = backdrop,
        shape = CircleShape,
        tintOverride = tintOverride,
        contentColor = contentColor,
        modifier = modifier
            .height(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun LiquidGlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = Color.White,
    inactiveColor: Color = Color.White.copy(alpha = 0.24f),
) {
    var widthPx by remember { mutableIntStateOf(1) }
    var isDragging by remember { mutableStateOf(false) }
    val trackHeight by animateDpAsState(
        targetValue = if (isDragging) 12.dp else 7.dp,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 420f),
        label = "liquidSliderHeight",
    )
    val clamped = value.coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
            .onSizeChanged { widthPx = it.width.coerceAtLeast(1) }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onValueChange((offset.x / widthPx.toFloat()).coerceIn(0f, 1f))
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        onValueChange((offset.x / widthPx.toFloat()).coerceIn(0f, 1f))
                    },
                    onDragEnd = { isDragging = false },
                    onDragCancel = { isDragging = false },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        onValueChange((change.position.x / widthPx.toFloat()).coerceIn(0f, 1f))
                    },
                )
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .clip(CircleShape)
                .background(inactiveColor),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(activeColor),
            )
        }
    }
}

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
                    iconSize = 22.dp,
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
                    iconSize = 22.dp,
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
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                    }
                    val pillBg = if (selected) {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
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
            iconSize = 22.dp,
        )
    }
}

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

    val shape = if (compact) CircleShape else RoundedCornerShape(22.dp)
    LiquidGlassSurface(
        backdrop = backdrop,
        shape = shape,
        contentColor = MaterialTheme.colorScheme.onSurface,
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
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = song?.artistName ?: "Apple Music",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(onClick = onTogglePlayPause, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }

            if (!compact) {
                IconButton(onClick = onSkipNext, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next",
                        tint = MaterialTheme.colorScheme.onSurface,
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
        color = Color.White.copy(alpha = 0.14f),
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
                tint = Color.White.copy(alpha = 0.85f),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.88f),
            )
        }
    }
}
