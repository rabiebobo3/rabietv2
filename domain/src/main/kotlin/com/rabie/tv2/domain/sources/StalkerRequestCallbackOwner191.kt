package com.rabie.tv2.domain.sources

import java.util.concurrent.atomic.AtomicBoolean

/**
 * One request/operation may receive competing or duplicated terminal callbacks.
 * The first caller claims delivery; all later callers are ignored.
 * Kept deliberately small so transport adapters can share the same ownership rule.
 */
class StalkerRequestCallbackOwner191 {
    private val claimed = AtomicBoolean(false)

    fun claim(): Boolean = claimed.compareAndSet(false, true)

    fun isClaimed(): Boolean = claimed.get()
}
