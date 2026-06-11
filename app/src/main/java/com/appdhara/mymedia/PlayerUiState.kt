package com.appdhara.mymedia

data class PlayerUiState(
    val isPlaying: Boolean = false,
    val currentTitle: String = "No song loaded",
    val currentArtist: String = "",
    val currentPosition: Long = 0L,
    val duration: Long = 0L,
    val hasPreviousSong: Boolean = false,
    val hasNextSong: Boolean = false
)
