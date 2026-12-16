package com.rabie.tv2.domain.sources

/** Owns the current live-link flight and at most one deferred local completion.
 * Prepared receiver media belongs to the portal host, not this local queue. */
class LiveLinkFlight {
    private var owner: Int? = null
    private var deferred: (() -> Unit)? = null
    private var received = false
    @Synchronized fun begin(selection: Int) { owner = selection; deferred = null; received = false }
    @Synchronized fun finish(selection: Int) { if (owner == selection) { owner = null; deferred = null; received = false } }
    @Synchronized fun pending(selection: Int): Boolean = owner == selection
    @Synchronized fun defer(selection: Int, action: () -> Unit): Boolean {
        if (owner != selection) return false
        deferred = action
        return true
    }
    /** Delay only local completion while backgrounded, retaining the flight so lifecycle
     * reprepare cannot race it. Validity is checked both at receipt and at resume. */
    fun completeWhenForeground(selection: Int, valid: () -> Boolean, foreground: () -> Boolean, action: () -> Unit) {
        // The first completion owns this flight. Duplicate callbacks cannot start
        // the decoder twice, or replace an already deferred outcome.
        val accepted = synchronized(this) {
            if (owner != selection || received) false else { received = true; true }
        }
        if (!accepted) return
        lateinit var deliver: () -> Unit
        deliver = {
            when {
                !valid() -> finish(selection)
                !foreground() -> defer(selection, deliver)
                else -> {
                    val claimed = synchronized(this) {
                        if (owner != selection || !received) false
                        else { owner = null; deferred = null; received = false; true }
                    }
                    if (claimed && valid() && foreground()) action()
                }
            }
        }
        deliver()
    }

    fun resumeDeferred() {
        val action = synchronized(this) { deferred.also { deferred = null } }
        action?.invoke()
    }
    @Synchronized fun clear() { owner = null; deferred = null; received = false }
}
