package com.rabie.tv2.features.playback.session

import android.view.View;
import android.widget.TextView;
import androidx.media3.exoplayer.ExoPlayer;
import com.rabie.tv2.domain.playback.PlaybackPlayerOwner191;
import com.rabie.tv2.core.playback.PlaybackResourcesAccess191;
import com.rabie.tv2.domain.account.*
import com.rabie.tv2.domain.model.ChannelRecord

/** Android player, surface-transition, lock and HUD resources; scoped to one Activity. */
internal class MainPlaybackResources191(internal val playerOwner191: PlaybackPlayerOwner191<ExoPlayer> = PlaybackPlayerOwner191()) : PlaybackResourcesAccess191 {
    /** Compatibility view; the actual active player is owned by PlaybackPlayerOwner191. */
    override var exoPlayer: ExoPlayer?
        get() = playerOwner191.active
        set(value) = playerOwner191.setActive(value)
    var smartHud: android.widget.LinearLayout? = null
    var smartHudTv: TextView? = null
    var smartHudBar: View? = null
    var smartTS: androidx.media3.exoplayer.trackselection.DefaultTrackSelector? = null
    var smartWake: android.os.PowerManager.WakeLock? = null
    var smartWifi: android.net.wifi.WifiManager.WifiLock? = null
    override var toolsBtn: android.widget.TextView? = null
    var sleepPending: Runnable? = null
    override var speedChip: android.widget.TextView? = null
    var smartMeter: androidx.media3.exoplayer.upstream.DefaultBandwidthMeter? = null
    var smartDsFactory: androidx.media3.datasource.DataSource.Factory? = null
    var streamHttpF: androidx.media3.datasource.DefaultHttpDataSource.Factory? = null
    override var savedPosition: Long = 0
    override var savedIsPlaying: Boolean = false
    override var stayFull: Boolean = false
    override var noRelinkUntil9: Long = 0
    var bridgeAt9: Long = 0
    var bridgePos9: Long = 0
    override var wasPlayB4Stop9: Boolean = false
    override var swapN9: Int = 0
    lateinit override var currentCh: com.rabie.tv2.domain.model.ChannelRecord
    override val channelReady get() = this::currentCh.isInitialized
    override var skipSmartCacheOnce: Boolean = false
    override var lastPlayedChannelId: String = ""
    var pendingResumePos: Long = 0
    var gatePendCh: com.rabie.tv2.domain.model.ChannelRecord? = null
    var gatePendPos: Int = 0
    var gatePendDbl: Boolean = false
    override var vodReady116: Boolean = false
    override var seriesReady116: Boolean = false
    var zapBroken122: Boolean = true
}
