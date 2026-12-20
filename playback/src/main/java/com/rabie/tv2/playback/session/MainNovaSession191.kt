package com.rabie.tv2.playback.session
import androidx.media3.exoplayer.ExoPlayer
import com.rabie.tv2.domain.model.ChannelRecord as Ch
import com.rabie.tv2.domain.playback.PlaybackPlayerOwner191
import com.rabie.tv2.domain.recovery.RecoveryAttemptOwner191
import com.rabie.tv2.domain.search.CrossSourceSearchCancellation191
import com.rabie.tv2.playback.session.NovaSessionAccess191


/** One Activity-owned Nova session. Existing execution and retry policies remain unchanged. */
internal class MainNovaSession191(internal val playerOwner191: PlaybackPlayerOwner191<ExoPlayer> = PlaybackPlayerOwner191()) : NovaSessionAccess191 {
    override var novaOn9: Boolean = false
        set(value) {
            if (field != value) {
                field = value
                if (!value) {
                    // Stopping Nova retires every delayed recovery callback immediately.
                    novaRecoveryAttemptOwner191.invalidate()
                    novaRecoverBusy9 = false
                }
            }
        }
    override var novaSeq9: Int = 0
        set(value) {
            if (field != value) {
                field = value
                // A new Nova selection retires delayed recovery work immediately, not only
                // when its Handler callback eventually wakes up.
                novaRecoveryAttemptOwner191.invalidate()
                novaRecoverBusy9 = false
            }
        }
    var novaQ9: MutableList<String> = java.util.ArrayList<String>()
    var novaCand9: Int = 0
    var novaPend9: Int = -1
    var novaRenewed9: Boolean = false
    var novaStarted9: Boolean = false
    var novaQuick9: Int = 0
    var novaRefillBusy9: Boolean = false
    var novaRefillAt9: Long = 0
    var novaRefillN9: Int = 0
    var novaJumpN9: Int = 0
    var novaJumpAt9: Long = 0
    var novaStallStep9: Int = 0
    var novaRecoverBusy9: Boolean = false
    /** Monotonic domain owner for delayed recovery attempts. */
    val novaRecoveryAttemptOwner191 = RecoveryAttemptOwner191()
    var novaBufFrom9: Long = 0
    var novaPosVal9: Long = -1
    var novaPosAt9: Long = 0
    var novaGuardOn9: Boolean = false
    /** Invalidates already-dispatched watchdog callbacks when the guard is stopped/re-armed. */
    val novaGuardAttemptOwner191 = RecoveryAttemptOwner191()
    override var novaStartRun9: Runnable? = null
    var novaCh9: Ch? = null
    var novaPosI9: Int = 0
    /** Compatibility view; the actual pending player is owned by PlaybackPlayerOwner191. */
    override var novaPendPlayer9: ExoPlayer?
        get() = playerOwner191.pending
        set(value) = playerOwner191.setPending(value)

    fun promotePendingForCurrentSelection(): PlaybackPlayerOwner191.Promotion<ExoPlayer>? =
        playerOwner191.promotePending(novaPendSeq9, novaSeq9)

    override fun takePendingPlayer(): ExoPlayer? = playerOwner191.takePending()
    var novaPendReady9: Boolean = false
    var novaPendSeq9: Int = 0
    var novaRetryN9: Int = 0
    var novaHiddenHost9: String = ""
    var novaExpStr9: Long = 0L
    var novaShadowQ9: MutableList<Ch> = ArrayList<Ch>()
    var novaShadowI9: Int = 0
    var novaShadowFam9: String = ""
    var novaXQ9: MutableList<Ch> = ArrayList<Ch>()
    var novaXI9: Int = 0
    var novaXBuilt9: Boolean = false
    var novaXbusy9: Boolean = false
    /** Active cross-source HTTP lookup; cancelled whenever Nova selection ownership advances. */
    @Volatile var crossSourceSearchCancellation191: CrossSourceSearchCancellation191? = null
    override fun cancelCrossSourceSearch191() {
        crossSourceSearchCancellation191?.cancel()
        crossSourceSearchCancellation191 = null
    }
    override var oldFailN9: Int = 0
    var oldLastErr9: String = ""
    var oldReportShown9: Boolean = false
    var novaPhase9: String = ""
    var novaClosedAt9: Long = 0
    var novaLastErr9: String = ""
}
