package com.rabie.tv2.features.downloads.ui

import android.content.Context
import android.net.Uri
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import com.rabie.tv2.features.downloads.core.OfflinePlaybackSession148

/** Creates only a local-file player; app resources and error presentation remain with the host. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
object OfflineLocalPlayer148 {
    fun create(
        context: Context,
        entry: OfflinePlaybackSession148.Entry,
        onPlaybackError: (PlaybackException) -> Unit
    ): ExoPlayer {
        val player = ExoPlayer.Builder(context)
            .setRenderersFactory(DefaultRenderersFactory(context).setEnableDecoderFallback(true))
            .setHandleAudioBecomingNoisy(true)
            .build()
        try {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .build(),
                true
            )
            player.addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) = onPlaybackError(error)
            })
            player.setMediaItem(MediaItem.fromUri(Uri.fromFile(entry.file)))
            player.seekTo(entry.resumePositionMs)
            player.prepare()
            player.playWhenReady = true
            return player
        } catch (error: Exception) {
            player.release()
            throw error
        }
    }
}
