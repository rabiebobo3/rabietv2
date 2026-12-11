package com.rabie.tv2

import android.view.View;
import android.widget.TextView;
import androidx.media3.exoplayer.ExoPlayer;

/** Android player, surface-transition, lock and HUD resources; scoped to one Activity. */
internal class MainPlaybackResources191 {
    var exoPlayer: ExoPlayer? = null
    var smartHud: android.widget.LinearLayout? = null
    var smartHudTv: TextView? = null
    var smartHudBar: View? = null
    var smartTS: androidx.media3.exoplayer.trackselection.DefaultTrackSelector? = null
    var smartWake: android.os.PowerManager.WakeLock? = null
    var smartWifi: android.net.wifi.WifiManager.WifiLock? = null
    var toolsBtn: android.widget.TextView? = null
    var sleepPending: Runnable? = null
    var speedChip: android.widget.TextView? = null
    var smartMeter: androidx.media3.exoplayer.upstream.DefaultBandwidthMeter? = null
    var smartDsFactory: androidx.media3.datasource.DataSource.Factory? = null
    var streamHttpF: androidx.media3.datasource.DefaultHttpDataSource.Factory? = null
    var savedPosition: Long = 0
    var savedIsPlaying: Boolean = false
    var stayFull: Boolean = false
    var noRelinkUntil9: Long = 0
    var bridgeAt9: Long = 0
    var bridgePos9: Long = 0
    var wasPlayB4Stop9: Boolean = false
    var swapN9: Int = 0
    lateinit var currentCh: com.rabie.tv2.domain.model.ChannelRecord
    val channelReady get() = this::currentCh.isInitialized
    var skipSmartCacheOnce: Boolean = false
    var lastPlayedChannelId: String = ""
    var pendingResumePos: Long = 0
    var gatePendCh: com.rabie.tv2.domain.model.ChannelRecord? = null
    var gatePendPos: Int = 0
    var gatePendDbl: Boolean = false
    var vodReady116: Boolean = false
    var seriesReady116: Boolean = false
    var zapBroken122: Boolean = true
}
