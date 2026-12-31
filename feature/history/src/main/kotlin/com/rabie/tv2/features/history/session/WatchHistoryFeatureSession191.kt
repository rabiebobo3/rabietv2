package com.rabie.tv2.features.history.session

import com.rabie.tv2.domain.history.WatchHistory191
import com.rabie.tv2.domain.model.ChannelRecord

/**
 * Screen-scoped owner for watch-history state. Domain retains the URL identity, snapshot,
 * ordering and limit rules; this feature session controls lifetime and supplies persistence.
 * The exposed Domain owner can be shared with the legacy PersonalLibrary aggregate during migration.
 */
class WatchHistoryFeatureSession191<T : ChannelRecord>(
    create: () -> T,
    persist: () -> Unit,
    now: () -> Long = System::currentTimeMillis,
    limit: Int = WatchHistory191.DEFAULT_LIMIT
) {
    val domainOwner = WatchHistory191(create, persist, now, limit)

    var items: MutableList<T>
        get() = domainOwner.items
        set(value) { domainOwner.items = value }

    fun record(channel: T?) = domainOwner.record(channel)

    /** Restores a persisted snapshot without causing a write-back. */
    fun restore(records: List<T>) {
        items = records.toMutableList()
    }
}
