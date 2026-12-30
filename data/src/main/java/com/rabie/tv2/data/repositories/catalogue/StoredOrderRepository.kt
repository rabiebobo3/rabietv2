package com.rabie.tv2.data.repositories.catalogue

import com.rabie.tv2.domain.catalogue.OrderPolicy;
import com.rabie.tv2.domain.catalogue.OrderRepository;
import com.rabie.tv2.domain.storage.ListCodec;
import com.rabie.tv2.domain.storage.TextStore;

/** Non-destructive legacy fallback, same keys, no removals or storage migrations. */
class StoredOrderRepository(
    private val store: TextStore,
    private val codec: ListCodec<String>,
    private val onInvalidScopedValue: () -> Unit
) : OrderRepository {
    private fun key(serverId: String, legacyKey: String): String =
        "order156_" + codec.encode(listOf(serverId, legacyKey))

    override fun read(serverId: String, legacyKey: String): List<String> {
        val scoped = store.read(key(serverId, legacyKey), null)
        if (scoped != null) try {
            return OrderPolicy.unique(codec.decode(scoped) ?: emptyList())
        } catch (_: Exception) {
            onInvalidScopedValue()
        }
        return OrderPolicy.legacy(store.read(legacyKey, "") ?: "")
    }

    override fun write(serverId: String, legacyKey: String, visible: List<String>, refreshing: Boolean) {
        if (visible.isEmpty() || refreshing) return
        val combined = OrderPolicy.retainMissing(visible, read(serverId, legacyKey))
        store.write(key(serverId, legacyKey), codec.encode(combined))
    }
}
