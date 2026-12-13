package com.rabie.tv2.domain.sources

/** Keeps legacy server identity and ordering; no activation or network side effects. */
interface ServerRepository<T> {
    fun load(): MutableList<T>
    fun save(servers: List<T>)
}
