package com.zoeyincar.app.media

import com.zoeyincar.app.data.local.PlaylistItemEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

data class ActivePlaybackSnapshot(
    val currentItem: PlaylistItemEntity? = null,
    val queue: List<PlaylistItemEntity> = emptyList(),
    val currentIndex: Int = 0,
    val isPlaying: Boolean = false
)

sealed interface RemoteMediaCommand {
    data object Play : RemoteMediaCommand
    data object Pause : RemoteMediaCommand
    data object Next : RemoteMediaCommand
    data object Previous : RemoteMediaCommand
    data class SelectVideoId(val videoId: String) : RemoteMediaCommand
}

/**
 * Singleton state bridge agar ZoeyMediaLibraryService (Android Auto)
 * selalu menerima metadata judul & status Play/Pause terbaru dari WebView YouTube
 * tanpa memproyeksikan video ke layar pengemudi.
 */
object PlaybackStateBridge {
    private val _snapshot = MutableStateFlow(ActivePlaybackSnapshot())
    val snapshot: StateFlow<ActivePlaybackSnapshot> = _snapshot.asStateFlow()

    private val _commands = MutableSharedFlow<RemoteMediaCommand>(extraBufferCapacity = 16)
    val commands: SharedFlow<RemoteMediaCommand> = _commands.asSharedFlow()

    fun updateSnapshot(
        currentItem: PlaylistItemEntity?,
        queue: List<PlaylistItemEntity>,
        isPlaying: Boolean
    ) {
        val index = if (currentItem == null) 0 else queue.indexOfFirst { it.videoId == currentItem.videoId }.coerceAtLeast(0)
        _snapshot.value = ActivePlaybackSnapshot(
            currentItem = currentItem,
            queue = queue,
            currentIndex = index,
            isPlaying = isPlaying
        )
    }

    fun dispatchCommand(command: RemoteMediaCommand) {
        _commands.tryEmit(command)
    }
}
