package com.rabie.tv2.domain.catalogue

import com.rabie.tv2.domain.model.ChannelRecord

/** Merges the late full-live snapshot with groups loaded while it was in flight.
 * Both writers use the same database lock and retain existing objects and hidden entries. */
class StalkerLiveMerge191<T : ChannelRecord>(
    private val store: CatalogueStore191<T>,
    private val valid: () -> Boolean,
    private val hidden: (T) -> Boolean
) {
    private val seen = HashSet<Pair<String, String>>()
    private var scanned = 0

    fun accept(item: T): Boolean = synchronized(store.database) {
        if (!valid() || hidden(item)) return@synchronized false
        // The group loader may have appended records since the previous item. Rescan only
        // the appended tail; if a concurrent clear/removal occurred rebuild the index.
        if (scanned > store.database.size) { scanned = 0; seen.clear() }
        while (scanned < store.database.size) {
            val old = store.database[scanned++]
            if (old.pid == "root" && old.id.isNotEmpty() && old.isF != "1" &&
                old.streamType != "movie" && old.streamType != "series" &&
                old.streamType != "episode" && old.streamType != "season")
                seen.add(old.g to old.id)
        }
        val key = item.g to item.id
        if (item.id.isNotEmpty() && !seen.add(key)) return@synchronized false
        item.order = store.database.size
        store.database.add(item)
        scanned++
        synchronized(store.live) {
            store.live.getOrPut(item.g) { java.util.Collections.synchronizedList(ArrayList()) }.add(item)
        }
        true
    }
}
