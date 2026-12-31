package com.rabie.tv2.domain.recovery

/**
 * Monotonic owner for delayed recovery attempts. A completion from an older attempt cannot
 * release the busy state belonging to a newer attempt.
 */
class RecoveryAttemptOwner191 {
    private val monitor = Any()
    private var sequence = 0L

    fun begin(): Long = synchronized(monitor) { ++sequence }

    /** Invalidates every outstanding callback without creating a new active attempt. */
    fun invalidate(): Long = synchronized(monitor) { ++sequence }

    fun isCurrent(attempt: Long): Boolean = synchronized(monitor) { attempt == sequence }

    /** Returns false without changing ownership when a stale callback tries to finish. */
    fun finishIfCurrent(attempt: Long, finish: () -> Unit): Boolean = synchronized(monitor) {
        if (attempt != sequence) return@synchronized false
        finish()
        true
    }
}
