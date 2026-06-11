package com.appdhara.mymedia

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

class MusicService : MediaSessionService() {

    private lateinit var player: ExoPlayer
    private lateinit var mediaSession: MediaSession

    override fun onCreate() {
        super.onCreate()
        player = ExoPlayer.Builder(this).build()
        mediaSession = MediaSession.Builder(this, player)
            .setId("MusicServiceSession")
            .build()

        // You can use MediaMetadata to define titles, artists, and artwork
        val playlist = listOf(
            MediaItem.Builder()
                .setMediaId("song_1")
                .setUri("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3")
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle("SoundHelix Song 1")
                        .setArtist("SoundHelix Artist")
                        .build()
                )
                .build(),
            MediaItem.Builder()
                .setMediaId("song_2")
                .setUri("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3")
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle("SoundHelix Song 2")
                        .setArtist("SoundHelix Artist")
                        .build()
                )
                .build()
        )

        player.setMediaItems(playlist)
        player.prepare()
        // player.play() // Uncomment if you want it to start immediately
    }

    override fun onGetSession(
        controllerInfo: MediaSession.ControllerInfo
    ): MediaSession = mediaSession

    override fun onDestroy() {
        mediaSession.release()
        player.release()
        super.onDestroy()
    }
}
