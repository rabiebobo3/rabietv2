package com.rabie.tv2.playback.session

import android.widget.TextView
import androidx.media3.exoplayer.ExoPlayer
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.account.*

/**
 * Narrow application-level port for features that coordinate with the active playback session.
 *
 * Feature packages depend on this contract rather than the Playback feature's concrete resource
 * holder. The concrete implementation remains owned by the Playback session package.
 */
internal interface PlaybackResourcesAccess191 {
    val channelReady: Boolean
    val currentCh: ChannelRecord
    var exoPlayer: ExoPlayer?

    var skipSmartCacheOnce: Boolean
    var vodReady116: Boolean
    var seriesReady116: Boolean

    var stayFull: Boolean
    var wasPlayB4Stop9: Boolean
    var lastPlayedChannelId: String
    var noRelinkUntil9: Long
    var savedIsPlaying: Boolean
    var savedPosition: Long
    var speedChip: TextView?
    var swapN9: Int
    var toolsBtn: TextView?
}
