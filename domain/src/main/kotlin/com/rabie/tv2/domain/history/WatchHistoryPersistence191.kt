package com.rabie.tv2.domain.history

import com.rabie.tv2.domain.model.ChannelRecord

/** Persistence boundary for the watch-history feature; implementations belong to Data. */
interface WatchHistoryPersistence191<T : ChannelRecord> {
    fun load(): MutableList<T>
    fun save(records: List<T>)
}
