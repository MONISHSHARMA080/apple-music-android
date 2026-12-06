package com.applemusic.android.core.playback

import android.content.Context
import com.apple.android.music.playback.controller.MediaPlayerController
import com.apple.android.music.playback.controller.MediaPlayerControllerFactory
import com.apple.android.music.playback.model.MediaItemType
import com.apple.android.music.playback.model.MediaPlayerException
import com.apple.android.music.playback.model.PlaybackState
import com.apple.android.music.playback.model.PlayerQueueItem
import com.apple.android.music.playback.queue.CatalogPlaybackQueueItemProvider
import com.apple.android.sdk.authentication.TokenProvider
import com.applemusic.android.core.model.AudioQuality
import com.applemusic.android.core.model.PlaybackSnapshot
import com.applemusic.android.core.model.PlaybackStatus
import com.applemusic.android.core.model.Song
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Bridges Apple's MediaPlayback SDK 1.1.4 (MediaPlayerController) into reactive UDF StateFlow.
 */
@Singleton
class MusicKitPlaybackController @Inject constructor(
    @ApplicationContext context: Context,
    tokenProvider: TokenProvider,
) : PlaybackController, MediaPlayerController.Listener {

    private val controller: MediaPlayerController =
        MediaPlayerControllerFactory.createLocalController(context, tokenProvider).apply {
            addListener(this@MusicKitPlaybackController)
        }

    private val _snapshot = MutableStateFlow(PlaybackSnapshot())
    override val snapshot: StateFlow<PlaybackSnapshot> = _snapshot.asStateFlow()

    override fun playSong(song: Song) {
        val provider = CatalogPlaybackQueueItemProvider.Builder()
            .items(MediaItemType.SONG, song.id)
            .build()
        controller.prepare(provider, true)
        _snapshot.update {
            it.copy(
                currentSong = song,
                status = PlaybackStatus.Loading,
                durationMs = song.durationMs,
                positionMs = 0L,
            )
        }
    }

    override fun togglePlayPause() {
        if (controller.playbackState == PlaybackState.PLAYING) {
            controller.pause()
        } else {
            controller.play()
        }
    }

    override fun skipToNext() {
        controller.skipToNextItem()
    }

    override fun skipToPrevious() {
        controller.skipToPreviousItem()
    }

    override fun seekTo(positionMs: Long) {
        controller.seekToPosition(positionMs)
        _snapshot.update { it.copy(positionMs = positionMs) }
    }

    override fun setPreferredAudioQuality(quality: AudioQuality) {
        _snapshot.update { it.copy(activeAudioQuality = quality) }
    }

    override fun onPlaybackStateChanged(
        playerController: MediaPlayerController,
        previousState: Int,
        currentState: Int,
    ) {
        val mapped = when (currentState) {
            PlaybackState.PLAYING -> PlaybackStatus.Playing
            PlaybackState.PAUSED -> PlaybackStatus.Paused
            PlaybackState.STOPPED -> PlaybackStatus.Stopped
            PlaybackState.LOADING, PlaybackState.BUFFERING -> PlaybackStatus.Loading
            else -> PlaybackStatus.Idle
        }
        _snapshot.update {
            it.copy(
                status = mapped,
                positionMs = playerController.currentPosition,
                durationMs = playerController.duration.coerceAtLeast(0L),
            )
        }
    }

    override fun onCurrentItemChanged(
        playerController: MediaPlayerController,
        previousItem: PlayerQueueItem?,
        currentItem: PlayerQueueItem?,
    ) {
        val mediaItem = currentItem?.item ?: return
        _snapshot.update {
            it.copy(
                currentSong = Song(
                    id = mediaItem.subscriptionStoreId ?: mediaItem.id.orEmpty(),
                    title = mediaItem.title.orEmpty(),
                    artistName = mediaItem.artistName.orEmpty(),
                    albumName = mediaItem.albumTitle.orEmpty(),
                    durationMs = mediaItem.duration,
                ),
                durationMs = mediaItem.duration,
            )
        }
    }

    override fun onPlaybackError(playerController: MediaPlayerController, error: MediaPlayerException) {
        _snapshot.update { it.copy(status = PlaybackStatus.Error) }
    }

    override fun onPlayerStateRestored(playerController: MediaPlayerController) = Unit
    override fun onPlaybackStateUpdated(playerController: MediaPlayerController) = Unit
    override fun onBufferingStateChanged(playerController: MediaPlayerController, buffering: Boolean) = Unit
    override fun onItemEnded(playerController: MediaPlayerController, queueItem: PlayerQueueItem, endPosition: Long) = Unit
    override fun onMetadataUpdated(playerController: MediaPlayerController, currentItem: PlayerQueueItem) = Unit
    override fun onPlaybackQueueChanged(playerController: MediaPlayerController, playbackQueueItems: MutableList<PlayerQueueItem>) = Unit
    override fun onPlaybackQueueItemsAdded(playerController: MediaPlayerController, queueInsertionType: Int, containerType: Int, itemType: Int) = Unit
    override fun onPlaybackRepeatModeChanged(playerController: MediaPlayerController, currentRepeatMode: Int) = Unit
    override fun onPlaybackShuffleModeChanged(playerController: MediaPlayerController, currentShuffleMode: Int) = Unit
}
