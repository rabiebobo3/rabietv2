package com.rabie.tv2.domain.catalogue

/** Explicit server scope prevents presentation state leaking between sources. */
interface OrderRepository {
    fun read(serverId: String, legacyKey: String): List<String>
    fun write(serverId: String, legacyKey: String, visible: List<String>, refreshing: Boolean)
}
