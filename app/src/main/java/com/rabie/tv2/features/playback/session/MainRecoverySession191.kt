package com.rabie.tv2.features.playback.session
import com.rabie.tv2.domain.playback.LiveFailureBudget136
import com.rabie.tv2.domain.playback.LiveRecovery151
import com.rabie.tv2.domain.playback.PlaybackCommandOwner191
import com.rabie.tv2.domain.playback.PlaybackRecovery191
import com.rabie.tv2.domain.playback.LiveRecoveryWindow191
import com.rabie.tv2.core.playback.RecoverySessionAccess191


/** Stable recovery and rescue state per Activity; never replace during a request. */
internal class MainRecoverySession191(commands: PlaybackCommandOwner191 = PlaybackCommandOwner191()) : RecoverySessionAccess191 {
    /** Recovery attempts are generation-scoped to the owning playback session. */
    val playbackRecovery191: PlaybackRecovery191 = PlaybackRecovery191(commands)
    @Volatile override var videoFrameAt135: Long = 0L
    override var liveForeground151: Boolean = false
    override var liveSelectedAt151: Long = 0L
    override var liveLastPos151: Long = -1L
    override var liveProgressAt151: Long = 0L
    override var liveRetry151: Boolean = false
    override var liveUserPaused151: Boolean = false
    override var rescuePlaybackUrl135: String = ""
    override var rescuePlaybackKey135: String = ""
    /** Domain-owned watchdog cooldown/window/rescue decision; scoped to this screen. */
    val liveRecoveryWindow135: LiveRecoveryWindow191 = LiveRecoveryWindow191()
    var freezeRun9: Runnable? = null
    var freezePos9: Long = -1
    var freezeBad9: Int = 0
    var freezeFull9: Long = 0
    override var backupBusy116: Boolean = false
    override var backupName116: String = ""
    override var backupIdx116: Int = 0
    override var backupUrls116: java.util.ArrayList<String> = java.util.ArrayList()
    override var backupRequestGeneration136: Int = 0
    override var backupRequestKey136: String = ""
    override var bufferingStartTime: Long = 0
    override var stallCount: Int = 0
    override var stallStage: Int = 0
    override val liveGate151: LiveRecovery151 = LiveRecovery151()
    val liveErrors136: LiveFailureBudget136 = LiveFailureBudget136()
}
