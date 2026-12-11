package com.rabie.tv2.domain.sources

import java.util.concurrent.atomic.AtomicReference;

/**
 * Revocable identity for one screen's source activation. No server, failover, Android or clock state.
 * Visibility of the identity is atomic; work executed after checking a lease is NOT a transaction.
 * The screen owns when to invalidate. Same-activation refreshes are deliberately not new scopes.
 */
class SourceActivationScope {
    private val revision = AtomicReference<Any>(Any())

    fun invalidate() { revision.set(Any()) }

    /** Direct source changes revoke old work too; equal IDs do not create a new activation. */
    fun sourceChanged(previousId: String, nextId: String) {
        if (previousId != nextId) invalidate()
    }

    /** Capture once before async/reentrant work. Revoked leases can never become valid again. */
    fun lease(): () -> Boolean {
        val captured = revision.get()
        return { revision.get() === captured }
    }
}
