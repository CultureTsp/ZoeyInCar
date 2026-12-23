package com.zoeyincar.app.media

import android.net.Uri
import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.SimpleBasePlayer
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaSession
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Layanan Media3 khusus Android Auto.
 * Mengekspos judul tayangan, thumbnail, dan kontrol Play / Pause / Next / Previous
 * ke layar media Android Auto tanpa pernah memproyeksikan video ke layar kemudi.
 */
@OptIn(UnstableApi::class)
class ZoeyMediaLibraryService : MediaLibraryService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaLibrarySession: MediaLibrarySession? = null
    private lateinit var bridgePlayer: ZoeyBridgePlayer

    override fun onCreate() {
        super.onCreate()
        bridgePlayer = ZoeyBridgePlayer(Looper.getMainLooper())

        mediaLibrarySession = MediaLibrarySession.Builder(
            this,
            bridgePlayer,
            ZoeyLibraryCallback()
        ).build()

        serviceScope.launch {
            PlaybackStateBridge.snapshot.collect {
                bridgePlayer.notifyBridgeStateChanged()
            }
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? {
        return mediaLibrarySession
    }

    override fun onDestroy() {
        mediaLibrarySession?.release()
        mediaLibrarySession = null
        serviceScope.cancel()
        super.onDestroy()
    }

    private inner class ZoeyBridgePlayer(looper: Looper) : SimpleBasePlayer(looper) {

        fun notifyBridgeStateChanged() {
            invalidateState()
        }

        override fun getState(): State {
            val snap = PlaybackStateBridge.snapshot.value
            val mediaItems = snap.queue.map { item ->
                MediaItemData.Builder(item.videoId)
                    .setMediaItem(
                        MediaItem.Builder()
                            .setMediaId(item.videoId)
                            .setMediaMetadata(
                                MediaMetadata.Builder()
                                    .setTitle(item.title)
                                    .setArtist(item.channelName)
                                    .setAlbumTitle("Zoey in Car · Audio Penumpang")
                                    .setArtworkUri(Uri.parse(item.thumbnailUrl))
                                    .setIsBrowsable(false)
                                    .setIsPlayable(true)
                                    .build()
                            )
                            .build()
                    )
                    .build()
            }

            val commands = Player.Commands.Builder()
                .addAll(
                    Player.COMMAND_PLAY_PAUSE,
                    Player.COMMAND_SEEK_TO_NEXT,
                    Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM,
                    Player.COMMAND_SEEK_TO_PREVIOUS,
                    Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM,
                    Player.COMMAND_GET_CURRENT_MEDIA_ITEM,
                    Player.COMMAND_GET_METADATA,
                    Player.COMMAND_GET_TIMELINE
                )
                .build()

            val builder = State.Builder()
                .setAvailableCommands(commands)
                .setPlayWhenReady(snap.isPlaying, PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST)
                .setPlaybackState(if (mediaItems.isEmpty()) STATE_IDLE else STATE_READY)

            if (mediaItems.isNotEmpty()) {
                builder
                    .setPlaylist(mediaItems)
                    .setCurrentMediaItemIndex(snap.currentIndex.coerceIn(0, mediaItems.lastIndex))
            }

            return builder.build()
        }

        override fun handleSetPlayWhenReady(playWhenReady: Boolean): ListenableFuture<*> {
            PlaybackStateBridge.dispatchCommand(
                if (playWhenReady) RemoteMediaCommand.Play else RemoteMediaCommand.Pause
            )
            return Futures.immediateVoidFuture()
        }

        override fun handleSeek(
            mediaItemIndex: Int,
            positionMs: Long,
            seekCommand: Int
        ): ListenableFuture<*> {
            when (seekCommand) {
                Player.COMMAND_SEEK_TO_NEXT,
                Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM -> {
                    PlaybackStateBridge.dispatchCommand(RemoteMediaCommand.Next)
                }
                Player.COMMAND_SEEK_TO_PREVIOUS,
                Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM -> {
                    PlaybackStateBridge.dispatchCommand(RemoteMediaCommand.Previous)
                }
                else -> {
                    val queue = PlaybackStateBridge.snapshot.value.queue
                    queue.getOrNull(mediaItemIndex)?.let { target ->
                        PlaybackStateBridge.dispatchCommand(RemoteMediaCommand.SelectVideoId(target.videoId))
                    }
                }
            }
            return Futures.immediateVoidFuture()
        }
    }

    private class ZoeyLibraryCallback : MediaLibrarySession.Callback {

        override fun onGetLibraryRoot(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            params: LibraryParams?
        ): ListenableFuture<LibraryResult<MediaItem>> {
            val rootItem = MediaItem.Builder()
                .setMediaId(ROOT_ID)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle("Zoey in Car")
                        .setIsBrowsable(true)
                        .setIsPlayable(false)
                        .build()
                )
                .build()
            return Futures.immediateFuture(LibraryResult.ofItem(rootItem, params))
        }

        override fun onGetChildren(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            parentId: String,
            page: Int,
            pageSize: Int,
            params: LibraryParams?
        ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> {
            val items = PlaybackStateBridge.snapshot.value.queue.map { entry ->
                MediaItem.Builder()
                    .setMediaId(entry.videoId)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(entry.title)
                            .setArtist(entry.channelName)
                            .setArtworkUri(Uri.parse(entry.thumbnailUrl))
                            .setIsBrowsable(false)
                            .setIsPlayable(true)
                            .build()
                    )
                    .build()
            }
            return Futures.immediateFuture(LibraryResult.ofItemList(items, params))
        }

        companion object {
            private const val ROOT_ID = "zoey_root_playlist"
        }
    }
}
