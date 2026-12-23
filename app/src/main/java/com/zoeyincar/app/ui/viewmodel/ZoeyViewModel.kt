package com.zoeyincar.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zoeyincar.app.data.local.PlaylistItemEntity
import com.zoeyincar.app.data.repository.PlaylistRepository
import com.zoeyincar.app.media.PlaybackStateBridge
import com.zoeyincar.app.media.RemoteMediaCommand
import com.zoeyincar.app.model.StreamingApp
import com.zoeyincar.app.util.YouTubeUrlParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ZoeyUiState(
    val isPassengerConfirmed: Boolean = false,
    val isTouchLocked: Boolean = false,
    val playlist: List<PlaylistItemEntity> = emptyList(),
    val activeVideo: PlaylistItemEntity? = null,
    val isPlaying: Boolean = false,
    val playCommandNonce: Long = 0L,
    val requestedPlayState: Boolean? = null,
    val showAddVideoDialog: Boolean = false,
    val missingStreamingApp: StreamingApp? = null,
    val inputError: String? = null
)

class ZoeyViewModel(
    private val repository: PlaylistRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ZoeyUiState())
    val uiState: StateFlow<ZoeyUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureStarterPlaylist()
            repository.playlistFlow.collect { items ->
                _uiState.update { state ->
                    val current = state.activeVideo?.let { active ->
                        items.find { it.videoId == active.videoId }
                    } ?: items.firstOrNull()

                    PlaybackStateBridge.updateSnapshot(current, items, state.isPlaying)
                    state.copy(playlist = items, activeVideo = current)
                }
            }
        }

        // Dengarkan perintah Play / Pause / Next / Previous dari layar media Android Auto
        viewModelScope.launch {
            PlaybackStateBridge.commands.collect { command ->
                when (command) {
                    RemoteMediaCommand.Play -> requestPlaybackToggle(true)
                    RemoteMediaCommand.Pause -> requestPlaybackToggle(false)
                    RemoteMediaCommand.Next -> selectNextVideo()
                    RemoteMediaCommand.Previous -> selectPreviousVideo()
                    is RemoteMediaCommand.SelectVideoId -> {
                        val target = _uiState.value.playlist.find { it.videoId == command.videoId }
                        if (target != null) selectVideo(target)
                    }
                }
            }
        }
    }

    fun confirmPassenger() {
        _uiState.update { it.copy(isPassengerConfirmed = true) }
    }

    fun setTouchLock(locked: Boolean) {
        _uiState.update { it.copy(isTouchLocked = locked) }
    }

    fun selectVideo(item: PlaylistItemEntity) {
        _uiState.update { state ->
            PlaybackStateBridge.updateSnapshot(item, state.playlist, true)
            state.copy(
                activeVideo = item,
                isPlaying = true,
                requestedPlayState = true,
                playCommandNonce = state.playCommandNonce + 1
            )
        }
    }

    fun onWebViewPlaybackChanged(playing: Boolean) {
        _uiState.update { state ->
            PlaybackStateBridge.updateSnapshot(state.activeVideo, state.playlist, playing)
            state.copy(isPlaying = playing)
        }
    }

    fun requestPlaybackToggle(play: Boolean) {
        _uiState.update { state ->
            PlaybackStateBridge.updateSnapshot(state.activeVideo, state.playlist, play)
            state.copy(
                isPlaying = play,
                requestedPlayState = play,
                playCommandNonce = state.playCommandNonce + 1
            )
        }
    }

    fun selectNextVideo() {
        val state = _uiState.value
        if (state.playlist.isEmpty()) return
        val currentIdx = state.playlist.indexOfFirst { it.videoId == state.activeVideo?.videoId }
        val nextIdx = if (currentIdx < 0) 0 else (currentIdx + 1) % state.playlist.size
        selectVideo(state.playlist[nextIdx])
    }

    fun selectPreviousVideo() {
        val state = _uiState.value
        if (state.playlist.isEmpty()) return
        val currentIdx = state.playlist.indexOfFirst { it.videoId == state.activeVideo?.videoId }
        val prevIdx = if (currentIdx <= 0) state.playlist.lastIndex else currentIdx - 1
        selectVideo(state.playlist[prevIdx])
    }

    fun setAddVideoDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showAddVideoDialog = visible, inputError = null) }
    }

    fun addVideoFromUrlOrId(urlOrId: String, title: String, channel: String, category: String) {
        val videoId = YouTubeUrlParser.extractVideoId(urlOrId)
        if (videoId == null) {
            _uiState.update {
                it.copy(inputError = "Masukkan URL YouTube atau Video ID (11 karakter) yang valid.")
            }
            return
        }

        viewModelScope.launch {
            repository.addVideo(
                videoId = videoId,
                title = title.trim(),
                channelName = channel.trim(),
                category = category.trim()
            )
            _uiState.update { it.copy(showAddVideoDialog = false, inputError = null) }
        }
    }

    fun removeVideo(item: PlaylistItemEntity) {
        viewModelScope.launch {
            repository.deleteVideo(item)
        }
    }

    fun showMissingAppPrompt(app: StreamingApp?) {
        _uiState.update { it.copy(missingStreamingApp = app) }
    }
}

class ZoeyViewModelFactory(
    private val repository: PlaylistRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ZoeyViewModel::class.java)) {
            return ZoeyViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
