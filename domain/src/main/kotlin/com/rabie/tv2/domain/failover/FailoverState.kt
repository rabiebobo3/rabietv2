package com.rabie.tv2.domain.failover

import com.rabie.tv2.domain.model.ServerRecord;
import com.rabie.tv2.domain.sources.SourceActivationScope
import com.rabie.tv2.domain.account.*
/**
 * One mutable runtime owner per screen instance. Not persisted, singleton or independently reset.
 * Preserves the original state machine's mutability and list identity; adds no thread policy.
 */
class FailoverState<T : ServerRecord>(
    private val activationScope: SourceActivationScope = SourceActivationScope()
) {

    /** Compatibility entry: shared activation invalidation without resetting flags or lists. */
    fun invalidateReadiness() { activationScope.invalidate() }

    /** A new activation owns its own flags; only failover activations retain the active attempt. */
    fun activationStarted(ownedByFailover: Boolean) {
        invalidateReadiness()
        if (!ownedByFailover) {
            busy = false
            silent = false
        }
    }

    /** A revoked lease can never become current again, including server A -> B -> A. */
    fun readinessLease(): () -> Boolean = activationScope.lease()

    var servers: MutableList<T> = ArrayList()
    var index: Int = 0
    var busy: Boolean = false
    var silent: Boolean = false
    var earliestAt: Long = 0
    var quietUntil: Long = 0
    var attempts: Int = 0
    var lastAttempt: Long = 0
}
