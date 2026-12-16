package com.rabie.tv2.domain.sources

import java.util.concurrent.atomic.AtomicLong

/**
 * Gives each live-group credential refresh a generation lease.
 * Starting a newer refresh or invalidating the owner retires every older lease,
 * so late handshake/profile/settings callbacks cannot mutate the active session.
 */
class StalkerLiveGroupRefreshOwnership191 {
    class Lease internal constructor(val generation: Long, internal val issuer: Any)

    private val generation = AtomicLong(0L)
    private val issuer = Any()

    fun begin(): Lease = Lease(generation.incrementAndGet(), issuer)

    fun isCurrent(lease: Lease): Boolean = lease.issuer === issuer && generation.get() == lease.generation

    fun invalidate() {
        generation.incrementAndGet()
    }
}
