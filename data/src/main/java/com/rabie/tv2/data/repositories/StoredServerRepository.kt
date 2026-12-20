package com.rabie.tv2.data.repositories

import com.rabie.tv2.domain.sources.ServerRepository;
import com.rabie.tv2.domain.storage.ListCodec;
import com.rabie.tv2.domain.storage.TextStore;

/**
 * Storage-only server repository. Keeps the existing key and Gson null fallback.
 * Deliberately propagates corrupt-input errors as before: a bad read must not
 * silently become an empty list that a caller might persist over recoverable data.
 */
class StoredServerRepository<T>(
    private val store: TextStore,
    private val codec: ListCodec<T>
) : ServerRepository<T> {
    override fun load(): MutableList<T> {
        val json = store.read(KEY, "[]") ?: ""
        return codec.decode(json) ?: ArrayList()
    }

    override fun save(servers: List<T>) {
        store.write(KEY, codec.encode(servers))
    }

    companion object {
        const val KEY = "servers_list"
    }
}
