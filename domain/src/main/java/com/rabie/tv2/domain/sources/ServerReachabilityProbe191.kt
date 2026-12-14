package com.rabie.tv2.domain.sources

/**
 * Platform-neutral asynchronous reachability probe used by failover policy.
 * The implementation owns transport resources and must suppress callbacks after close().
 */
interface ServerReachabilityProbe191 : AutoCloseable {
    fun probe(
        url: String,
        method: String,
        connectTimeoutMillis: Int,
        readTimeoutMillis: Int,
        callback: (Int?) -> Unit
    )

    override fun close()
}
