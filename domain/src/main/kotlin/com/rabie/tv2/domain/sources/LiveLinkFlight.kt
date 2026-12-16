package com.rabie.tv2.domain.sources

/** Owns the current live-link flight and at most one deferred local completion.
 * Prepared receiver media belongs to the portal host, not this local queue. */
class LiveLinkFlight {
    private var owner: Int? = null
    private var deferred: (() -> Unit)? = null
    @Synchronized fun begin(selection: Int) { owner = selection; deferred = null }
    @Synchronized fun finish(selection: Int) { if (owner == selection) { owner = null; deferred = null } }
    @Synchronized fun pending(selection: Int): Boolean = owner == selection
    @Synchronized fun defer(selection: Int, action: () -> Unit): Boolean {
        if (owner != selection) return false
        deferred = action
        return true
    }
    /** Delay only local completion while backgrounded, retaining the flight so lifecycle
     * reprepare cannot race it. Validity is checked both at receipt and at resume. */
    fun completeWhenForeground(selection: Int, valid: () -> Boolean, foreground: () -> Boolean, action: () -> Unit) {
        val deliver = {
            finish(selection)
            if (valid() && foreground()) action()
        }
        if (valid() && !foreground()) defer(selection, deliver) else deliver()
    }
    fun resumeDeferred() {
        val action = synchronized(this) { deferred.also { deferred = null } }
        action?.invoke()
    }
    @Synchronized fun clear() { owner = null; deferred = null }
}
