package com.applemusic.android.feature.nowplaying

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Airplay
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.applemusic.android.core.designsystem.components.ArtworkImage
import com.applemusic.android.core.designsystem.components.SongListRow
import com.applemusic.android.core.designsystem.components.artworkBrushFor
import com.applemusic.android.core.designsystem.liquid.AudioQualityBadge
import com.applemusic.android.core.designsystem.liquid.LiquidGlassCircleButton
import com.applemusic.android.core.designsystem.liquid.LiquidGlassSlider
import com.applemusic.android.core.designsystem.liquid.LiquidGlassSurface
import com.applemusic.android.core.designsystem.liquid.NowPlayingTransitionKeys
import com.applemusic.android.core.designsystem.liquid.optionalSharedBounds
import com.applemusic.android.core.designsystem.liquid.optionalSharedElement
import com.applemusic.android.core.model.PlaybackStatus
import com.applemusic.android.core.model.RepeatMode
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun NowPlayingSheet(
    onDismiss: () -> Unit,
    onOpenArtist: (String) -> Unit = {},
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    viewModel: NowPlayingViewModel = hiltViewModel(),
) {
    val snapshot by viewModel.playbackSnapshot.collectAsStateWithLifecycle()
    val overlayMode by viewModel.overlayMode.collectAsStateWithLifecycle()
    val upNext by viewModel.upNext.collectAsStateWithLifecycle()
    var showTranslation by remember { mutableStateOf(false) }
    var isFavorited by remember(snapshot.currentSong?.id) { mutableStateOf(false) }
    var dragDownAccumulated by remember { mutableFloatStateOf(0f) }

    val song = snapshot.currentSong
    val isPlaying = snapshot.status == PlaybackStatus.Playing
    val artworkScale by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.88f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 320f),
        label = "artworkScale",
    )
    val dragOffsetY by animateFloatAsState(
        targetValue = (dragDownAccumulated * 0.45f).coerceIn(0f, 140f),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 500f),
        label = "nowPlayingDragOffset",
    )
    val backdrop = rememberLayerBackdrop()
    val duration = snapshot.durationMs.coerceAtLeast(1L)
    val progress = (snapshot.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    val fullArtworkShape = RoundedCornerShape(22.dp)
    val compactArtworkShape = RoundedCornerShape(10.dp)
    val titleSharedModifier = Modifier.optionalSharedBounds(
        key = NowPlayingTransitionKeys.Title,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
        resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(
            ContentScale.Fit,
            Alignment.CenterStart,
        ),
        zIndexInOverlay = 2f,
    )
    val artistSharedModifier = Modifier.optionalSharedBounds(
        key = NowPlayingTransitionKeys.Artist,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
        resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(
            ContentScale.Fit,
            Alignment.CenterStart,
        ),
        zIndexInOverlay = 2f,
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .optionalSharedBounds(
                key = NowPlayingTransitionKeys.PlayerContainer,
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope,
                zIndexInOverlay = 1f,
                clipShape = fullArtworkShape,
            )
            .graphicsLayer {
                translationY = dragOffsetY
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragDownAccumulated = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        dragDownAccumulated = (dragDownAccumulated + dragAmount).coerceAtLeast(0f)
                    },
                    onDragEnd = {
                        val shouldDismiss = dragDownAccumulated > 140f
                        dragDownAccumulated = 0f
                        if (shouldDismiss) onDismiss()
                    },
                    onDragCancel = { dragDownAccumulated = 0f },
                )
            },
    ) {
        // Dynamic artwork-derived ambient background captured for Liquid Glass refraction
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
                .background(artworkBrushFor(song?.id ?: "default"))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0x40000000), Color(0xCC000000)),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Authentic iOS 26 centered grabber pill (tap or swipe down to collapse)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onDismiss)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.45f)),
                )
            }

            // Compact top track header when Lyrics or Up Next is active (matches iOS 26)
            if (overlayMode != NowPlayingOverlayMode.Artwork) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ArtworkImage(
                        seedId = song?.id ?: "default",
                        artwork = song?.artwork,
                        contentDescription = song?.title,
                        sizePx = 200,
                        fallbackIconSize = 22.dp,
                        modifier = Modifier
                            .optionalSharedElement(
                                key = NowPlayingTransitionKeys.Artwork,
                                sharedTransitionScope = sharedTransitionScope,
                                animatedVisibilityScope = animatedVisibilityScope,
                                zIndexInOverlay = 2f,
                                clipShape = compactArtworkShape,
                            )
                            .size(50.dp)
                            .clip(compactArtworkShape)
                            .clickable { viewModel.toggleMode(overlayMode) },
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = song?.title ?: "Not Playing",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = titleSharedModifier,
                        )
                        Text(
                            text = song?.artistName ?: "Apple Music",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = artistSharedModifier.clickable {
                                song?.artistName?.let {
                                    onDismiss()
                                    onOpenArtist(it)
                                }
                            },
                        )
                    }
                    LiquidGlassCircleButton(
                        backdrop = backdrop,
                        icon = if (isFavorited) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = "Favorite",
                        tint = if (isFavorited) MaterialTheme.colorScheme.primary else Color.White,
                        onClick = { isFavorited = !isFavorited },
                        size = 36.dp,
                        iconSize = 18.dp,
                    )
                    LiquidGlassCircleButton(
                        backdrop = backdrop,
                        icon = Icons.Rounded.MoreHoriz,
                        contentDescription = "More",
                        tint = Color.White,
                        onClick = {},
                        size = 36.dp,
                        iconSize = 18.dp,
                    )
                }
            }

            // Main Stage: Full Artwork / Time-Synced Lyrics / Up Next
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                when (overlayMode) {
                    NowPlayingOverlayMode.Artwork -> {
                        ArtworkImage(
                            seedId = song?.id ?: "default",
                            artwork = song?.artwork,
                            contentDescription = song?.title,
                            sizePx = 1000,
                            fallbackIconSize = 96.dp,
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .aspectRatio(1f)
                                .optionalSharedElement(
                                    key = NowPlayingTransitionKeys.Artwork,
                                    sharedTransitionScope = sharedTransitionScope,
                                    animatedVisibilityScope = animatedVisibilityScope,
                                    zIndexInOverlay = 2f,
                                    clipShape = fullArtworkShape,
                                )
                                .scale(artworkScale)
                                .clip(fullArtworkShape),
                        )
                    }

                    NowPlayingOverlayMode.Lyrics -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                LiquidGlassSurface(
                                    backdrop = backdrop,
                                    shape = CircleShape,
                                    tintOverride = if (showTranslation) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                                    } else {
                                        null
                                    },
                                    contentColor = Color.White,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { showTranslation = !showTranslation },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Translate,
                                            contentDescription = "Translate lyrics",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = if (showTranslation) "Translation On" else "Translate",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                        )
                                    }
                                }
                            }
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(20.dp),
                            ) {
                                items(viewModel.sampleLyrics) { line ->
                                    val isActive = snapshot.positionMs >= line.timestampMs
                                    Column(modifier = Modifier.clickable { viewModel.seekTo(line.timestampMs) }) {
                                        Text(
                                            text = line.text,
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isActive) Color.White else Color.White.copy(alpha = 0.36f),
                                        )
                                        if (showTranslation) {
                                            Text(
                                                text = "· ${line.text}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.68f),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    NowPlayingOverlayMode.UpNext -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Playing Next",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        LiquidGlassCircleButton(
                                            backdrop = backdrop,
                                            icon = Icons.Rounded.Shuffle,
                                            contentDescription = "Shuffle",
                                            tint = if (snapshot.isShuffleEnabled) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                Color.White
                                            },
                                            onClick = viewModel::toggleShuffle,
                                            size = 38.dp,
                                            iconSize = 18.dp,
                                        )
                                        LiquidGlassCircleButton(
                                            backdrop = backdrop,
                                            icon = if (snapshot.repeatMode == RepeatMode.One) {
                                                Icons.Rounded.RepeatOne
                                            } else {
                                                Icons.Rounded.Repeat
                                            },
                                            contentDescription = "Repeat",
                                            tint = if (snapshot.repeatMode != RepeatMode.Off) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                Color.White
                                            },
                                            onClick = viewModel::cycleRepeatMode,
                                            size = 38.dp,
                                            iconSize = 18.dp,
                                        )
                                    }
                                }
                            }
                            items(upNext, key = { it.id }) { queuedSong ->
                                SongListRow(
                                    song = queuedSong,
                                    onClick = { viewModel.playFromQueue(queuedSong) },
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Track Metadata + Liquid Glass Star / More buttons (shown in Artwork mode)
            if (overlayMode == NowPlayingOverlayMode.Artwork) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = song?.title ?: "Not Playing",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = titleSharedModifier,
                        )
                        Text(
                            text = song?.artistName ?: "Apple Music",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.74f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = artistSharedModifier.clickable {
                                song?.artistName?.let {
                                    onDismiss()
                                    onOpenArtist(it)
                                }
                            },
                        )
                    }
                    LiquidGlassCircleButton(
                        backdrop = backdrop,
                        icon = if (isFavorited) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = "Favorite Song",
                        tint = if (isFavorited) MaterialTheme.colorScheme.primary else Color.White,
                        onClick = { isFavorited = !isFavorited },
                        size = 36.dp,
                        iconSize = 18.dp,
                    )
                    LiquidGlassCircleButton(
                        backdrop = backdrop,
                        icon = Icons.Rounded.MoreHoriz,
                        contentDescription = "More Options",
                        tint = Color.White,
                        onClick = {},
                        size = 36.dp,
                        iconSize = 18.dp,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            // Sleek iOS 26 Capsule Scrubber (replaces Material 3 vertical-bar Slider)
            LiquidGlassSlider(
                value = progress,
                onValueChange = { fraction -> viewModel.seekTo((fraction * duration).toLong()) },
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = formatDuration(snapshot.positionMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f),
                )
                AudioQualityBadge(quality = snapshot.activeAudioQuality)
                Text(
                    text = "-${formatDuration((duration - snapshot.positionMs).coerceAtLeast(0L))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Primary Transport Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = viewModel::skipToPrevious, modifier = Modifier.size(56.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp),
                    )
                }
                IconButton(onClick = viewModel::togglePlayPause, modifier = Modifier.size(72.dp)) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier
                            .optionalSharedElement(
                                key = NowPlayingTransitionKeys.PlayPause,
                                sharedTransitionScope = sharedTransitionScope,
                                animatedVisibilityScope = animatedVisibilityScope,
                                zIndexInOverlay = 2f,
                            )
                            .size(54.dp),
                    )
                }
                IconButton(onClick = viewModel::skipToNext, modifier = Modifier.size(56.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Sleek iOS 26 Capsule Volume Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeDown,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(18.dp),
                )
                LiquidGlassSlider(
                    value = snapshot.volume,
                    onValueChange = viewModel::setVolume,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(18.dp),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Floating Liquid Glass Bottom Pill: Lyrics, AutoMix, AirPlay/Output, Up Next
            LiquidGlassSurface(
                backdrop = backdrop,
                shape = CircleShape,
                contentColor = Color.White,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { viewModel.toggleMode(NowPlayingOverlayMode.Lyrics) }) {
                        Icon(
                            imageVector = Icons.Rounded.FormatQuote,
                            contentDescription = "Lyrics",
                            tint = if (overlayMode == NowPlayingOverlayMode.Lyrics) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                Color.White
                            },
                        )
                    }
                    IconButton(onClick = viewModel::toggleAutoMix) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "AutoMix",
                            tint = if (snapshot.isAutoMixEnabled) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                Color.White.copy(alpha = 0.72f)
                            },
                        )
                    }
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Rounded.Airplay,
                            contentDescription = "Audio Output",
                            tint = Color.White.copy(alpha = 0.82f),
                        )
                    }
                    IconButton(onClick = { viewModel.toggleMode(NowPlayingOverlayMode.UpNext) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                            contentDescription = "Up Next",
                            tint = if (overlayMode == NowPlayingOverlayMode.UpNext) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                Color.White
                            },
                        )
                    }
                }
            }
        }
    }
}

private fun formatDuration(ms: Long): String {
    val totalSeconds = (ms / 1_000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}
