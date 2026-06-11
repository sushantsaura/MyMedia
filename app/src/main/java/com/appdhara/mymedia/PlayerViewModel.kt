package com.appdhara.mymedia

import android.app.Application
import android.content.ComponentName
import androidx.concurrent.futures.await
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class PlayerViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private var mediaController: MediaController? = null
    private var positionUpdateJob: Job? = null

    init {
        connectToService()
    }

    private fun connectToService() {
        viewModelScope.launch {
            val sessionToken = SessionToken(
                getApplication(),
                ComponentName(getApplication(), MusicService::class.java)
            )

            // Connect to the MediaSession and get a controller
            mediaController = MediaController.Builder(getApplication(), sessionToken)
                .buildAsync()
                .await().apply {
                    addListener(playerListener)
                    syncState()
                }
        }
    }

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _uiState.update { it.copy(isPlaying = isPlaying) }
            if (isPlaying) startPositionUpdates() else stopPositionUpdates()
        }

        override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
            _uiState.update {
                it.copy(
                    currentTitle = mediaMetadata.title?.toString() ?: "Unknown Title",
                    currentArtist = mediaMetadata.artist?.toString() ?: "Unknown Artist"
                )
            }
        }

        override fun onEvents(player: Player, events: Player.Events) {
            // Update UI when something significant changes (track transition, etc)
            if (events.containsAny(
                    Player.EVENT_MEDIA_ITEM_TRANSITION,
                    Player.EVENT_PLAYBACK_STATE_CHANGED,
                    Player.EVENT_AVAILABLE_COMMANDS_CHANGED
                )
            ) {
                syncState()
            }
        }
    }

    private fun syncState() {
        val controller = mediaController ?: return
        _uiState.update {
            it.copy(
                isPlaying = controller.isPlaying,
                currentTitle = controller.mediaMetadata.title?.toString() ?: "No song loaded",
                currentArtist = controller.mediaMetadata.artist?.toString() ?: "",
                currentPosition = controller.currentPosition,
                duration = controller.duration.coerceAtLeast(0L),
                hasPreviousSong = controller.hasPreviousMediaItem(),
                hasNextSong = controller.hasNextMediaItem()
            )
        }
    }

    private fun startPositionUpdates() {
        positionUpdateJob?.cancel()
        positionUpdateJob = viewModelScope.launch {
            while (isActive) {
                _uiState.update { it.copy(currentPosition = mediaController?.currentPosition ?: 0L) }
                delay(1000) // Update every second
            }
        }
    }

    private fun stopPositionUpdates() {
        positionUpdateJob?.cancel()
        positionUpdateJob = null
    }

    // Actions
    fun togglePlayPause() {
        mediaController?.let {
            if (it.isPlaying) it.pause() else it.play()
        }
    }

    fun skipToNext() = mediaController?.seekToNextMediaItem()
    fun skipToPrevious() = mediaController?.seekToPreviousMediaItem()
    fun seekTo(positionMs: Long) = mediaController?.seekTo(positionMs)

    override fun onCleared() {
        stopPositionUpdates()
        mediaController?.removeListener(playerListener)
        mediaController?.release()
        super.onCleared()
    }
}
