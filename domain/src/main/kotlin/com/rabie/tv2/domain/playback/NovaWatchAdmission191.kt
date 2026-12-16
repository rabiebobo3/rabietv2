package com.rabie.tv2.domain.playback

/** Only local watchdogs are gated here; receiver playback and link resolution are separate. */
object NovaWatchAdmission191 {
    fun mayInspect(foreground: Boolean, hasPlayer: Boolean, playWhenReady: Boolean): Boolean =
        foreground && hasPlayer && playWhenReady
}

/** Timeout only after a continuous interval of foreground local play intent. */
class NovaActiveTimeout191(private val timeoutMillis: Long) {
    private var since: Long? = null
    fun elapsed(now: Long, eligible: Boolean): Boolean {
        if (!eligible) { since = null; return false }
        val start = since
        if (start == null || now < start) { since = now; return false }
        return now - start >= timeoutMillis
    }
}

/** Receiver retries retain their legacy path; local retries wait for explicit resume and foreground. */
object NovaRetryAdmission191 {
    fun mayRun(receiverConnected: Boolean, foreground: Boolean, userPaused: Boolean): Boolean =
        receiverConnected || (foreground && !userPaused)
}
