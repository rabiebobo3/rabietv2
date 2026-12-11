package com.rabie.tv2.portal

/** One accepted credential renewal shared by catalogue and media consumers.
 * A caller with an older revision reuses the current accepted revision; it must not
 * handshake again or overwrite a newer token. Cancelled owners cannot publish late renewals. */
class PortalRecoveryGate(
    private val sessions: PortalSessionStore,
    private val renew: (SessionContext, (SessionContext?) -> Unit) -> Unit,
    private val accepted: (SessionContext) -> Unit = {}
) {
    private var version = 0L
    private var inFlight: SessionLease? = null
    private val waiters = ArrayList<(SessionContext?) -> Unit>()

    @Synchronized fun cancel() { version++; inFlight = null; waiters.clear() }

    fun recover(previous: SessionContext, done: (SessionContext?) -> Unit) {
        var immediate = false
        var current: SessionContext? = null
        var start = false
        var request = 0L
        synchronized(this) {
            current = sessions.current()
            when {
                current?.lease?.key != previous.lease.key -> { current = null; immediate = true }
                current?.lease != previous.lease -> immediate = true
                inFlight != null && inFlight != previous.lease -> { current = null; immediate = true }
                else -> {
                    waiters.add(done)
                    if (inFlight == null) { inFlight = previous.lease; request = ++version; start = true }
                }
            }
        }
        if (immediate) { done(current); return }
        if (!start) return
        val completion: (SessionContext?) -> Unit = finish@{ next ->
            val callbacks: List<(SessionContext?) -> Unit>
            val result: SessionContext?
            synchronized(this) {
                if (version != request || inFlight != previous.lease) return@finish
                result = next?.takeIf { it.lease.key == previous.lease.key && sessions.current()?.lease == it.lease }
                callbacks = waiters.toList(); waiters.clear(); inFlight = null
            }
            if (result != null) accepted(result)
            for (callback in callbacks) callback(result)
        }
        try { renew(previous, completion) } catch (_: Exception) { completion(null) }
    }
}
