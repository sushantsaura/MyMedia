package com.appdhara.mymedia

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun PlayerScreen(
    viewModel: PlayerViewModel = viewModel()
) {
    // collectAsState() makes the composable re-render whenever uiState changes
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        // Song Info
        Text(
            text = uiState.currentTitle,
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = uiState.currentArtist,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Progress Bar
        if (uiState.duration > 0) {
            Slider(
                value = uiState.currentPosition.toFloat(),
                valueRange = 0f..uiState.duration.toFloat(),
                onValueChange = { viewModel.seekTo(it.toLong()) },
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(formatMillis(uiState.currentPosition))
                Text(formatMillis(uiState.duration))
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Playback Controls
        PlayerControls(
            isPlaying = uiState.isPlaying,
            hasPrevious = uiState.hasPreviousSong,
            hasNext = uiState.hasNextSong,
            onPlayPause = { viewModel.togglePlayPause() },
            onPrevious = { viewModel.skipToPrevious() },
            onNext = { viewModel.skipToNext() }
        )
    }
}

fun formatMillis(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}

