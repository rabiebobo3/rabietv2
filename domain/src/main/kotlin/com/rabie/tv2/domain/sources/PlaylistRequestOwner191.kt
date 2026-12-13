package com.rabie.tv2.domain.sources
import com.rabie.tv2.domain.account.*
/**
 * Serializes playlist request ownership independently of the Activity and downloader.
 * Registration, replacement, cancellation and release all share one short critical section;
 * network I/O and cancellation callbacks always run outside that section.
 */
class PlaylistRequestOwner191 {
    private val lock = Any()
    private var nextId = 0L
    private var active: Request? = null

    inner class Request internal constructor(
        val requestId: Long,
        private val generation: Int,
        private val currentGeneration: () -> Int,
        private val sourceLease: () -> Boolean
    ) {
        private var cancelAction: (() -> Unit)? = null

        fun isCurrent(): Boolean = synchronized(lock) {
            active === this && generation == currentGeneration() && sourceLease()
        }

        /**
         * Atomically installs this request's cancellation handle only while it owns the slot.
         * A stale worker cancels only the resource it just created, never the current request.
         */
        fun attachCancellation(cancel: () -> Unit): Boolean {
            val accepted = synchronized(lock) {
                if (active === this && cancelAction == null && generation == currentGeneration() && sourceLease()) {
                    cancelAction = cancel
                    true
                } else false
            }
            if (!accepted) safelyCancel(cancel)
            return accepted
        }

        /** A finishing request may release only its own slot. */
        fun complete() {
            synchronized(lock) {
                if (active === this) {
                    active = null
                    cancelAction = null
                }
            }
        }

        internal fun takeCancellationLocked(): (() -> Unit)? {
            val action = cancelAction
            cancelAction = null
            return action
        }
    }

    /** Replace ownership atomically, then interrupt the previous work outside the lock. */
    fun begin(generation: Int, currentGeneration: () -> Int, sourceLease: () -> Boolean): Request {
        val replacement = synchronized(lock) {
            val request = Request(++nextId, generation, currentGeneration, sourceLease)
            // The caller may be delayed after allocating its generation. Revalidate while
            // holding the ownership lock so a late older begin cannot displace a newer request.
            if (generation != currentGeneration() || !sourceLease()) {
                return@synchronized Triple(request, null, false)
            }
            val previous = active
            val previousCancel = previous?.takeCancellationLocked()
            active = request
            Triple(request, previousCancel, true)
        }
        if (replacement.third) replacement.second?.let(::safelyCancel)
        return replacement.first
    }

    /** Revoke the active request before invoking its potentially blocking cancellation callback. */
    fun cancelCurrent() {
        val cancellation = synchronized(lock) {
            val previous = active
            active = null
            previous?.takeCancellationLocked()
        }
        cancellation?.let(::safelyCancel)
    }

    private fun safelyCancel(action: () -> Unit) {
        try { action() } catch (_: Exception) { /* ownership is already revoked */ }
    }
}
