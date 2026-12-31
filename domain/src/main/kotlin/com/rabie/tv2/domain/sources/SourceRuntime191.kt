package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.model.ServerRecord;
import com.rabie.tv2.domain.failover.FailoverState
import com.rabie.tv2.domain.account.*
/** Owns one screen's active identity and shared activation/failover revision.
 * Platform cancellation is synchronous and stays before invalidation and assignment, including
 * reentrant/throwing callbacks. Equal IDs do not cancel or revoke. No disposal/reset policy added.
 */
class SourceRuntime191<S : ServerRecord>(private val beforeSourceChange: () -> Unit) {
    val activationScope = SourceActivationScope()
    val failover = FailoverState<S>(activationScope)
    var activeServerId: String = ""
        set(value) {
            if (field != value) beforeSourceChange()
            activationScope.sourceChanged(field, value)
            field = value
        }
}
