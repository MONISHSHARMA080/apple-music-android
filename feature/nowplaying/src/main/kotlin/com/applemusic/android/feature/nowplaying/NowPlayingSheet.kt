package com.applemusic.android.feature.nowplaying

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.RecordVoiceOver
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.applemusic.android.core.designsystem.components.ArtworkImage
import com.applemusic.android.core.designsystem.components.AudioOutputSheet
import com.applemusic.android.core.designsystem.components.SongListRow
import com.applemusic.android.core.designsystem.components.artworkBrushFor
import com.applemusic.android.core.designsystem.liquid.AudioQualityBadge
import com.applemusic.android.core.designsystem.liquid.LiquidGlassCircleButton
import com.applemusic.android.core.designsystem.liquid.LiquidGlassSlider
import com.applemusic.android.core.designsystem.liquid.LiquidGlassSurface
import com.applemusic.android.core.designsystem.theme.LocalReduceMotion
import com.applemusic.android.core.model.PlaybackStatus
import com.applemusic.android.core.model.RepeatMode
import com.applemusic.android.core.model.Song
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

@Composable
fun NowPlayingSheet(
    onDismiss: () -> Unit,
    onOpenArtist: (String) -> Unit = {},
    onOpenSongActions: (Song) -> Unit = {},
    viewModel: NowPlayingViewModel = hiltViewModel(),
) {
    val snapshot by viewModel.playbackSnapshot.collectAsStateWithLifecycle()
    val overlayMode by viewModel.overlayMode.collectAsStateWithLifecycle()
    val upNext by viewModel.upNext.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val reduceMotion = LocalReduceMotion.current

    var showTranslation by remember { mutableStateOf(false) }
    var showPronunciation by remember { mutableStateOf(false) }
    var showAudioOutput by remember { mutableStateOf(false) }
    var dragDownAccumulated by remember { mutableFloatStateOf(0f) }

    val song = snapshot.currentSong
    val isFavorited = song != null && song.id in favoriteIds
    val isPlaying = snapshot.status == PlaybackStatus.Playing
    val artworkScale by animateFloatAsState(
        targetValue = if (isPlaying || reduceMotion) 1f else 0.88f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 320f),
        label = "artworkScale",
    )
    val backdrop = rememberLayerBackdrop()
    val duration = snapshot.durationMs.coerceAtLeast(1L)
    val progress = (snapshot.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragDownAccumulated = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        if (dragAmount > 0f) dragDownAccumulated += dragAmount
                    },
                    onDragEnd = {
                        if (dragDownAccumulated > 140f) onDismiss()
                        dragDownAccumulated = 0f
                    },
                )
            },
    ) {
        val isLandscape = maxWidth > maxHeight && maxWidth >= 560.dp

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

        if (isLandscape) {
            // iOS 27 Landscape Mode: Artwork + controls on left, Side-by-Side Lyrics / Up Next on right
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.45f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    ArtworkImage(
                        seedId = song?.id ?: "default",
                        artwork = song?.artwork,
                        contentDescription = song?.title,
                        sizePx = 800,
                        fallbackIconSize = 68.dp,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .scale(artworkScale)
                            .clip(RoundedCornerShape(18.dp)),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = song?.title ?: "Not Playing",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = song?.artistName ?: "Apple Music",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    LiquidGlassSlider(
                        value = progress,
                        onValueChange = { fraction -> viewModel.seekTo((fraction * duration).toLong()) },
                    )
                    NowPlayingTransportRow(
                        isPlaying = isPlaying,
                        onPrevious = viewModel::skipToPrevious,
                        onTogglePlayPause = viewModel::togglePlayPause,
                        onNext = viewModel::skipToNext,
                    )
                    NowPlayingBottomGlassPill(
                        backdrop = backdrop,
                        overlayMode = overlayMode,
                        isAutoMixActive = snapshot.isAutoMixEffectivelyActive,
                        onToggleLyrics = { viewModel.toggleMode(NowPlayingOverlayMode.Lyrics) },
                        onToggleAutoMix = viewModel::toggleAutoMix,
                        onOpenAudioOutput = { showAudioOutput = true },
                        onToggleUpNext = { viewModel.toggleMode(NowPlayingOverlayMode.UpNext) },
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(0.55f)
                        .fillMaxHeight(),
                ) {
                    if (overlayMode == NowPlayingOverlayMode.UpNext) {
                        NowPlayingUpNextPane(
                            backdrop = backdrop,
                            upNext = upNext,
                            isShuffleEnabled = snapshot.isShuffleEnabled,
                            repeatMode = snapshot.repeatMode,
                            onToggleShuffle = viewModel::toggleShuffle,
                            onCycleRepeat = viewModel::cycleRepeatMode,
                            onPlaySong = viewModel::playFromQueue,
                            onOpenSongActions = onOpenSongActions,
                        )
                    } else {
                        NowPlayingLyricsPane(
                            backdrop = backdrop,
                            lyrics = viewModel.sampleLyrics,
                            positionMs = snapshot.positionMs,
                            showTranslation = showTranslation,
                            showPronunciation = showPronunciation,
                            onToggleTranslation = { showTranslation = !showTranslation },
                            onTogglePronunciation = { showPronunciation = !showPronunciation },
                            onSeekTo = viewModel::seekTo,
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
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
                                .size(50.dp)
                                .clip(RoundedCornerShape(10.dp))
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
                            )
                            Text(
                                text = song?.artistName ?: "Apple Music",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.clickable {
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
                            onClick = { song?.let { viewModel.toggleFavorite(it.id) } },
                            size = 36.dp,
                            iconSize = 18.dp,
                        )
                        LiquidGlassCircleButton(
                            backdrop = backdrop,
                            icon = Icons.Rounded.MoreHoriz,
                            contentDescription = "More",
                            tint = Color.White,
                            onClick = { song?.let(onOpenSongActions) },
                            size = 36.dp,
                            iconSize = 18.dp,
                        )
                    }
                }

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
                                    .scale(artworkScale)
                                    .clip(RoundedCornerShape(22.dp)),
                            )
                        }

                        NowPlayingOverlayMode.Lyrics -> {
                            NowPlayingLyricsPane(
                                backdrop = backdrop,
                                lyrics = viewModel.sampleLyrics,
                                positionMs = snapshot.positionMs,
                                showTranslation = showTranslation,
                                showPronunciation = showPronunciation,
                                onToggleTranslation = { showTranslation = !showTranslation },
                                onTogglePronunciation = { showPronunciation = !showPronunciation },
                                onSeekTo = viewModel::seekTo,
                            )
                        }

                        NowPlayingOverlayMode.UpNext -> {
                            NowPlayingUpNextPane(
                                backdrop = backdrop,
                                upNext = upNext,
                                isShuffleEnabled = snapshot.isShuffleEnabled,
                                repeatMode = snapshot.repeatMode,
                                onToggleShuffle = viewModel::toggleShuffle,
                                onCycleRepeat = viewModel::cycleRepeatMode,
                                onPlaySong = viewModel::playFromQueue,
                                onOpenSongActions = onOpenSongActions,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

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
                            )
                            Text(
                                text = song?.artistName ?: "Apple Music",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White.copy(alpha = 0.74f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.clickable {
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
                            onClick = { song?.let { viewModel.toggleFavorite(it.id) } },
                            size = 36.dp,
                            iconSize = 18.dp,
                        )
                        LiquidGlassCircleButton(
                            backdrop = backdrop,
                            icon = Icons.Rounded.MoreHoriz,
                            contentDescription = "More Options",
                            tint = Color.White,
                            onClick = { song?.let(onOpenSongActions) },
                            size = 36.dp,
                            iconSize = 18.dp,
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }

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

                NowPlayingTransportRow(
                    isPlaying = isPlaying,
                    onPrevious = viewModel::skipToPrevious,
                    onTogglePlayPause = viewModel::togglePlayPause,
                    onNext = viewModel::skipToNext,
                )

                Spacer(modifier = Modifier.height(4.dp))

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

                NowPlayingBottomGlassPill(
                    backdrop = backdrop,
                    overlayMode = overlayMode,
                    isAutoMixActive = snapshot.isAutoMixEffectivelyActive,
                    onToggleLyrics = { viewModel.toggleMode(NowPlayingOverlayMode.Lyrics) },
                    onToggleAutoMix = viewModel::toggleAutoMix,
                    onOpenAudioOutput = { showAudioOutput = true },
                    onToggleUpNext = { viewModel.toggleMode(NowPlayingOverlayMode.UpNext) },
                )
            }
        }
    }

    if (showAudioOutput) {
        AudioOutputSheet(
            activeQuality = snapshot.activeAudioQuality,
            isAutoMixEnabled = snapshot.isAutoMixEnabled,
            isAlbumPlayback = snapshot.isAlbumPlayback,
            autoMixEffectStyle = snapshot.autoMixEffectStyle,
            onToggleAutoMix = viewModel::toggleAutoMix,
            onSelectAutoMixStyle = viewModel::setAutoMixEffectStyle,
            onDismiss = { showAudioOutput = false },
        )
    }
}

@Composable
private fun NowPlayingTransportRow(
    isPlaying: Boolean,
    onPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onPrevious, modifier = Modifier.size(56.dp)) {
            Icon(
                imageVector = Icons.Rounded.SkipPrevious,
                contentDescription = "Previous",
                tint = Color.White,
                modifier = Modifier.size(40.dp),
            )
        }
        IconButton(onClick = onTogglePlayPause, modifier = Modifier.size(72.dp)) {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
                tint = Color.White,
                modifier = Modifier.size(54.dp),
            )
        }
        IconButton(onClick = onNext, modifier = Modifier.size(56.dp)) {
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = "Next",
                tint = Color.White,
                modifier = Modifier.size(40.dp),
            )
        }
    }
}

@Composable
private fun NowPlayingBottomGlassPill(
    backdrop: Backdrop,
    overlayMode: NowPlayingOverlayMode,
    isAutoMixActive: Boolean,
    onToggleLyrics: () -> Unit,
    onToggleAutoMix: () -> Unit,
    onOpenAudioOutput: () -> Unit,
    onToggleUpNext: () -> Unit,
) {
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
            IconButton(onClick = onToggleLyrics) {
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
            IconButton(onClick = onToggleAutoMix) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "AutoMix",
                    tint = if (isAutoMixActive) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        Color.White.copy(alpha = 0.65f)
                    },
                )
            }
            IconButton(onClick = onOpenAudioOutput) {
                Icon(
                    imageVector = Icons.Rounded.Airplay,
                    contentDescription = "Audio Output",
                    tint = Color.White.copy(alpha = 0.86f),
                )
            }
            IconButton(onClick = onToggleUpNext) {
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

@Composable
private fun NowPlayingLyricsPane(
    backdrop: Backdrop,
    lyrics: List<LyricLine>,
    positionMs: Long,
    showTranslation: Boolean,
    showPronunciation: Boolean,
    onToggleTranslation: () -> Unit,
    onTogglePronunciation: () -> Unit,
    onSeekTo: (Long) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        ) {
            LyricsPillToggle(
                backdrop = backdrop,
                icon = Icons.Rounded.RecordVoiceOver,
                label = "Pronunciation",
                active = showPronunciation,
                onClick = onTogglePronunciation,
            )
            LyricsPillToggle(
                backdrop = backdrop,
                icon = Icons.Rounded.Translate,
                label = "Translate",
                active = showTranslation,
                onClick = onToggleTranslation,
            )
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            items(lyrics) { line ->
                val isActive = positionMs >= line.timestampMs
                Column(modifier = Modifier.clickable { onSeekTo(line.timestampMs) }) {
                    Text(
                        text = line.text,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isActive) Color.White else Color.White.copy(alpha = 0.36f),
                    )
                    if (showPronunciation) {
                        Text(
                            text = line.pronunciation,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.72f),
                        )
                    }
                    if (showTranslation) {
                        Text(
                            text = line.translation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LyricsPillToggle(
    backdrop: Backdrop,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    LiquidGlassSurface(
        backdrop = backdrop,
        shape = CircleShape,
        tintOverride = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.85f) else null,
        contentColor = Color.White,
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
            )
        }
    }
}

@Composable
private fun NowPlayingUpNextPane(
    backdrop: Backdrop,
    upNext: List<Song>,
    isShuffleEnabled: Boolean,
    repeatMode: RepeatMode,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onPlaySong: (Song) -> Unit,
    onOpenSongActions: (Song) -> Unit,
) {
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
                        tint = if (isShuffleEnabled) MaterialTheme.colorScheme.primary else Color.White,
                        onClick = onToggleShuffle,
                        size = 38.dp,
                        iconSize = 18.dp,
                    )
                    LiquidGlassCircleButton(
                        backdrop = backdrop,
                        icon = if (repeatMode == RepeatMode.One) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                        contentDescription = "Repeat",
                        tint = if (repeatMode != RepeatMode.Off) MaterialTheme.colorScheme.primary else Color.White,
                        onClick = onCycleRepeat,
                        size = 38.dp,
                        iconSize = 18.dp,
                    )
                }
            }
        }
        items(upNext, key = { it.id }) { queuedSong ->
            SongListRow(
                song = queuedSong,
                onClick = { onPlaySong(queuedSong) },
                onMoreClick = { onOpenSongActions(queuedSong) },
            )
        }
    }
}

private fun formatDuration(ms: Long): String {
    val totalSeconds = (ms / 1_000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}
