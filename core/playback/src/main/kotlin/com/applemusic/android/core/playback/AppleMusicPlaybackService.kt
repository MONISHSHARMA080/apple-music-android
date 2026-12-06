package com.applemusic.android.core.playback

import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.SimpleBasePlayer
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.applemusic.android.core.model.PlaybackStatus
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Android Media3 MediaSessionService bridging [PlaybackController] to the OS media notification,
 * lock screen controls, and Bluetooth/headset media buttons.
 */
@AndroidEntryPoint
@OptIn(UnstableApi::class)
class AppleMusicPlaybackService : MediaSessionService() {

    @Inject
    lateinit var playbackController: PlaybackController

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        val bridgePlayer = PlaybackControllerBridgePlayer(Looper.getMainLooper(), playbackController)
        mediaSession = MediaSession.Builder(this, bridgePlayer).build()

        serviceScope.launch {
            playbackController.snapshot.collectLatest {
                bridgePlayer.notifyStateChanged()
            }
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onDestroy() {
        serviceScope.cancel()
        mediaSession?.release()
        mediaSession = null
        super.onDestroy()
    }
}

@OptIn(UnstableApi::class)
private class PlaybackControllerBridgePlayer(
    looper: Looper,
    private val controller: PlaybackController,
) : SimpleBasePlayer(looper) {

    fun notifyStateChanged() {
        invalidateState()
    }

    override fun getState(): State {
        val snap = controller.snapshot.value
        val song = snap.currentSong
        val playlist = if (song != null) {
            listOf(
                MediaItemData.Builder(song.id)
                    .setMediaItem(
                        MediaItem.Builder()
                            .setMediaId(song.id)
                            .setMediaMetadata(
                                MediaMetadata.Builder()
                                    .setTitle(song.title)
                                    .setArtist(song.artistName)
                                    .setAlbumTitle(song.albumName)
                                    .build(),
                            )
                            .build(),
                    )
                    .setDurationUs(snap.durationMs * 1_000L)
                    .build(),
            )
        } else {
            emptyList()
        }

        val playerState = when (snap.status) {
            PlaybackStatus.Playing, PlaybackStatus.Paused -> Player.STATE_READY
            PlaybackStatus.Loading -> Player.STATE_BUFFERING
            PlaybackStatus.Stopped, PlaybackStatus.Idle, PlaybackStatus.Error -> Player.STATE_IDLE
        }

        val commands = Player.Commands.Builder()
            .addAll(
                Player.COMMAND_PLAY_PAUSE,
                Player.COMMAND_SEEK_TO_NEXT,
                Player.COMMAND_SEEK_TO_PREVIOUS,
                Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM,
                Player.COMMAND_GET_CURRENT_MEDIA_ITEM,
                Player.COMMAND_GET_METADATA,
            )
            .build()

        return State.Builder()
            .setAvailableCommands(commands)
            .setPlayWhenReady(
                snap.status == PlaybackStatus.Playing,
                Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST,
            )
            .setPlaybackState(playerState)
            .setPlaylist(playlist)
            .setCurrentMediaItemIndex(if (playlist.isEmpty()) 0 else 0)
            .setContentPositionMs(snap.positionMs)
            .build()
    }

    override fun handleSetPlayWhenReady(playWhenReady: Boolean): ListenableFuture<*> {
        val isCurrentlyPlaying = controller.snapshot.value.status == PlaybackStatus.Playing
        if (playWhenReady != isCurrentlyPlaying) {
            controller.togglePlayPause()
        }
        return Futures.immediateVoidFuture()
    }

    override fun handleSeek(
        mediaItemIndex: Int,
        positionMs: Long,
        seekCommand: Int,
    ): ListenableFuture<*> {
        when (seekCommand) {
            Player.COMMAND_SEEK_TO_NEXT, Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM -> controller.skipToNext()
            Player.COMMAND_SEEK_TO_PREVIOUS, Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM -> controller.skipToPrevious()
            else -> if (positionMs >= 0L) controller.seekTo(positionMs)
        }
        return Futures.immediateVoidFuture()
    }
}
