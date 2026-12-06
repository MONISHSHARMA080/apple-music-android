package com.applemusic.android.core.playback

import android.content.Context
import com.apple.android.music.playback.controller.MediaPlayerController
import com.apple.android.music.playback.controller.MediaPlayerControllerFactory
import com.apple.android.music.playback.model.MediaItemType
import com.apple.android.music.playback.model.MediaPlayerException
import com.apple.android.music.playback.model.PlaybackRepeatMode
import com.apple.android.music.playback.model.PlaybackShuffleMode
import com.apple.android.music.playback.model.PlaybackState
import com.apple.android.music.playback.model.PlayerQueueItem
import com.apple.android.music.playback.queue.CatalogPlaybackQueueItemProvider
import com.apple.android.sdk.authentication.TokenProvider
import com.applemusic.android.core.model.AudioQuality
import com.applemusic.android.core.model.AutoMixEffectStyle
import com.applemusic.android.core.model.PlaybackSnapshot
import com.applemusic.android.core.model.PlaybackStatus
import com.applemusic.android.core.model.RepeatMode
import com.applemusic.android.core.model.Song
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@Singleton
class MusicKitPlaybackController @Inject constructor(
    @ApplicationContext context: Context,
    tokenProvider: TokenProvider,
) : PlaybackController, MediaPlayerController.Listener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var positionPollJob: Job? = null

    private val controller: MediaPlayerController =
        MediaPlayerControllerFactory.createLocalController(context, tokenProvider).apply {
            addListener(this@MusicKitPlaybackController)
        }

    private val _snapshot = MutableStateFlow(PlaybackSnapshot())
    override val snapshot: StateFlow<PlaybackSnapshot> = _snapshot.asStateFlow()

    override fun playSong(song: Song) = playQueue(listOf(song), 0, isAlbumPlayback = false)

    override fun playQueue(songs: List<Song>, startIndex: Int, isAlbumPlayback: Boolean) {
        if (songs.isEmpty()) return
        val safeIndex = startIndex.coerceIn(0, songs.lastIndex)
        val ids = songs.map { it.id }.toTypedArray()
        val provider = CatalogPlaybackQueueItemProvider.Builder()
            .items(MediaItemType.SONG, *ids)
            .startItemIndex(safeIndex)
            .build()
        controller.prepare(provider, true)
        val startSong = songs[safeIndex]
        _snapshot.update {
            it.copy(
                currentSong = startSong,
                queue = songs,
                currentIndex = safeIndex,
                status = PlaybackStatus.Loading,
                durationMs = startSong.durationMs,
                positionMs = 0L,
                isAlbumPlayback = isAlbumPlayback,
            )
        }
    }

    override fun playNext(song: Song) {
        val provider = CatalogPlaybackQueueItemProvider.Builder()
            .items(MediaItemType.SONG, song.id)
            .build()
        controller.addQueueItems(provider, MediaPlayerController.INSERTION_TYPE_AFTER_CURRENT_ITEM)
        _snapshot.update { current ->
            val mutable = current.queue.toMutableList()
            val insertIndex = (current.currentIndex + 1).coerceIn(0, mutable.size)
            mutable.add(insertIndex, song)
            current.copy(queue = mutable)
        }
    }

    override fun playLast(song: Song) {
        val provider = CatalogPlaybackQueueItemProvider.Builder()
            .items(MediaItemType.SONG, song.id)
            .build()
        controller.addQueueItems(provider, MediaPlayerController.INSERTION_TYPE_AT_END)
        _snapshot.update { it.copy(queue = it.queue + song) }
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

    override fun toggleShuffle() {
        val enable = !_snapshot.value.isShuffleEnabled
        controller.shuffleMode = if (enable) {
            PlaybackShuffleMode.SHUFFLE_MODE_SONGS
        } else {
            PlaybackShuffleMode.SHUFFLE_MODE_OFF
        }
        _snapshot.update { it.copy(isShuffleEnabled = enable) }
    }

    override fun cycleRepeatMode() {
        val next = when (_snapshot.value.repeatMode) {
            RepeatMode.Off -> RepeatMode.All
            RepeatMode.All -> RepeatMode.One
            RepeatMode.One -> RepeatMode.Off
        }
        controller.repeatMode = when (next) {
            RepeatMode.Off -> PlaybackRepeatMode.REPEAT_MODE_OFF
            RepeatMode.All -> PlaybackRepeatMode.REPEAT_MODE_ALL
            RepeatMode.One -> PlaybackRepeatMode.REPEAT_MODE_ONE
        }
        _snapshot.update { it.copy(repeatMode = next) }
    }

    override fun toggleAutoMix() {
        _snapshot.update { it.copy(isAutoMixEnabled = !it.isAutoMixEnabled) }
    }

    override fun setAutoMixEffectStyle(style: AutoMixEffectStyle) {
        _snapshot.update { it.copy(autoMixEffectStyle = style) }
    }

    override fun setVolume(volume: Float) {
        _snapshot.update { it.copy(volume = volume.coerceIn(0f, 1f)) }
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
        if (mapped == PlaybackStatus.Playing) startPositionPolling() else stopPositionPolling()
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

    override fun onPlaybackQueueChanged(
        playerController: MediaPlayerController,
        playbackQueueItems: MutableList<PlayerQueueItem>,
    ) {
        val mappedQueue = playbackQueueItems.mapNotNull { queueItem ->
            val media = queueItem.item ?: return@mapNotNull null
            Song(
                id = media.subscriptionStoreId ?: media.id.orEmpty(),
                title = media.title.orEmpty(),
                artistName = media.artistName.orEmpty(),
                albumName = media.albumTitle.orEmpty(),
                durationMs = media.duration,
            )
        }
        _snapshot.update { it.copy(queue = mappedQueue) }
    }

    override fun onPlaybackError(playerController: MediaPlayerController, error: MediaPlayerException) {
        stopPositionPolling()
        _snapshot.update { it.copy(status = PlaybackStatus.Error) }
    }

    private fun startPositionPolling() {
        positionPollJob?.cancel()
        positionPollJob = scope.launch {
            while (isActive) {
                delay(500L)
                _snapshot.update {
                    it.copy(
                        positionMs = controller.currentPosition.coerceAtLeast(0L),
                        durationMs = controller.duration.coerceAtLeast(it.durationMs),
                    )
                }
            }
        }
    }

    private fun stopPositionPolling() {
        positionPollJob?.cancel()
        positionPollJob = null
    }

    override fun onPlayerStateRestored(playerController: MediaPlayerController) = Unit
    override fun onPlaybackStateUpdated(playerController: MediaPlayerController) = Unit
    override fun onBufferingStateChanged(playerController: MediaPlayerController, buffering: Boolean) = Unit
    override fun onItemEnded(playerController: MediaPlayerController, queueItem: PlayerQueueItem, endPosition: Long) = Unit
    override fun onMetadataUpdated(playerController: MediaPlayerController, currentItem: PlayerQueueItem) = Unit
    override fun onPlaybackQueueItemsAdded(playerController: MediaPlayerController, queueInsertionType: Int, containerType: Int, itemType: Int) = Unit
    override fun onPlaybackRepeatModeChanged(playerController: MediaPlayerController, currentRepeatMode: Int) = Unit
    override fun onPlaybackShuffleModeChanged(playerController: MediaPlayerController, currentShuffleMode: Int) = Unit
}
