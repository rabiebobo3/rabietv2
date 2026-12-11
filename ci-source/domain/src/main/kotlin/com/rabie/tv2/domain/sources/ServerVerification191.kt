package com.rabie.tv2.domain.sources

/** Owns compatibility verification state and synchronous loader admission, not network authentication. */
class ServerVerification191 {
    var verified = false
    var lastAttemptAt = 0L
    var inFlight = false
        private set

    fun start(closed: Boolean, cached: Boolean, loaded: Boolean, now: Long, load: () -> Unit): Boolean {
        if (closed || inFlight) return false
        lastAttemptAt = now
        if (cached && loaded) return false
        inFlight = true
        try { load() } finally { inFlight = false }
        return true
    }
    fun sourceChanged() { verified = false; lastAttemptAt = 0L }
}
