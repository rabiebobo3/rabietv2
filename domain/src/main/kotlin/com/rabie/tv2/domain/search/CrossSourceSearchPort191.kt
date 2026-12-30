package com.rabie.tv2.domain.search

import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord

/** Cancellation capability owned by a playback search request, independent of its transport. */
interface CrossSourceSearchCancellation191 {
    fun cancel()
    fun cancelSource(sourceId: String)
    fun isCancelled(): Boolean
    fun isSourceCancelled(sourceId: String): Boolean
}

/** Port used by playback for optional cross-provider matching; network/parsing stay in Data. */
interface CrossSourceSearchPort191 {
    fun newCancellation(): CrossSourceSearchCancellation191

    fun find(
        servers: List<ServerRecord>, activeId: String, xtreamType: String, name: String,
        remembered: String, capacity: Int, cancellation: CrossSourceSearchCancellation191,
        current: () -> Boolean
    ): List<ChannelRecord>
}
