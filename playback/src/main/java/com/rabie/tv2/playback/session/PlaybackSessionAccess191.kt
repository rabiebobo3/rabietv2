package com.rabie.tv2.playback.session

import androidx.media3.exoplayer.ExoPlayer
import com.rabie.tv2.domain.recovery.LiveRecovery151

/** Cross-feature ports for the screen-scoped Playback sessions. */
internal interface NovaSessionAccess191 {
    var novaOn9: Boolean
    var novaSeq9: Int
    var novaStartRun9: Runnable?
    var novaPendPlayer9: ExoPlayer?
    var oldFailN9: Int
    fun cancelCrossSourceSearch191()
    fun takePendingPlayer(): ExoPlayer?
}

/** Only the recovery state consumed outside Playback is exposed across the feature boundary. */
internal interface RecoverySessionAccess191 {
    val videoFrameAt135: Long
    var liveForeground151: Boolean
    var liveSelectedAt151: Long
    var liveLastPos151: Long
    var liveProgressAt151: Long
    var liveRetry151: Boolean
    var liveUserPaused151: Boolean
    var rescuePlaybackUrl135: String
    var rescuePlaybackKey135: String
    var backupBusy116: Boolean
    var backupName116: String
    var backupIdx116: Int
    var backupUrls116: java.util.ArrayList<String>
    var backupRequestGeneration136: Int
    var backupRequestKey136: String
    var bufferingStartTime: Long
    var stallCount: Int
    var stallStage: Int
    val liveGate151: LiveRecovery151
}
