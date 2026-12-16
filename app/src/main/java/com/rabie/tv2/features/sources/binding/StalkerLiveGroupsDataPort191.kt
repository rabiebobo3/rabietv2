package com.rabie.tv2.features.sources.binding

import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.sources.TextRequestTransport

/** Protocol adapter for one live genre. Provisional pages must never be persisted as complete. */
internal interface StalkerLiveGroupsDataPort191 {
    fun load(api: String, genre: String, name: String, cacheIdentity: String, transport: TextRequestTransport,
             valid: () -> Boolean, renew: ((Boolean) -> Unit) -> Unit,
             allow: (ChannelRecord) -> Boolean, page: (List<ChannelRecord>) -> Unit,
             complete: (Boolean) -> Unit, failure: () -> Unit)
}
