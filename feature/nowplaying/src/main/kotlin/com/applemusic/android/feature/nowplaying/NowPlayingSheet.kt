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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.applemusic.android.core.designsystem.components.artworkBrushFor
import com.applemusic.android.core.designsystem.liquid.LiquidGlassSlider
import com.applemusic.android.core.designsystem.theme.LocalLiquidGlassConfig
import com.applemusic.android.core.model.PlaybackStatus
import com.applemusic.android.core.model.Song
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
    val lyrics by viewModel.lyrics.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val reduceMotion = LocalLiquidGlassConfig.current.reduceMotion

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

    val navigateToArtist: () -> Unit = {
        song?.artistName?.let {
            onDismiss()
            onOpenArtist(it)
        }
    }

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
                            lyrics = lyrics,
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
                    NowPlayingCompactHeader(
                        backdrop = backdrop,
                        song = song,
                        isFavorited = isFavorited,
                        onTapArtwork = { viewModel.toggleMode(overlayMode) },
                        onTapArtist = navigateToArtist,
                        onToggleFavorite = { song?.let { viewModel.toggleFavorite(it.id) } },
                        onOpenActions = { song?.let(onOpenSongActions) },
                    )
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
                                lyrics = lyrics,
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
                    NowPlayingTrackHeader(
                        backdrop = backdrop,
                        song = song,
                        isFavorited = isFavorited,
                        onTapArtist = navigateToArtist,
                        onToggleFavorite = { song?.let { viewModel.toggleFavorite(it.id) } },
                        onOpenActions = { song?.let(onOpenSongActions) },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                NowPlayingScrubber(
                    positionMs = snapshot.positionMs,
                    durationMs = snapshot.durationMs,
                    activeAudioQuality = snapshot.activeAudioQuality,
                    onSeekTo = viewModel::seekTo,
                )

                Spacer(modifier = Modifier.height(10.dp))

                NowPlayingTransportRow(
                    isPlaying = isPlaying,
                    onPrevious = viewModel::skipToPrevious,
                    onTogglePlayPause = viewModel::togglePlayPause,
                    onNext = viewModel::skipToNext,
                )

                Spacer(modifier = Modifier.height(4.dp))

                NowPlayingVolumeRow(
                    volume = snapshot.volume,
                    onVolumeChange = viewModel::setVolume,
                )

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
