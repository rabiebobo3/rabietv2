package com.rabie.tv2.application.composition.main

import android.net.Uri
import com.rabie.tv2.data.sources.StalkerLiveGroupRepository
import com.rabie.tv2.data.sources.StalkerRenewOnceTransport
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.sources.ScopedTextTransport191
import com.rabie.tv2.domain.sources.TextRequestTransport
import com.rabie.tv2.features.sources.binding.StalkerLiveGroupsDataPort191

internal class StalkerLiveGroupsDataAdapter191 : StalkerLiveGroupsDataPort191 {
    override fun load(api: String, genre: String, name: String, transport: TextRequestTransport,
                      valid: () -> Boolean, renew: ((Boolean) -> Unit) -> Unit,
                      allow: (ChannelRecord) -> Boolean, page: (List<ChannelRecord>) -> Unit,
                      complete: () -> Unit, failure: () -> Unit) {
        val retry = StalkerRenewOnceTransport(transport, valid, renew)
        val scoped = ScopedTextTransport191(retry, valid)
        StalkerLiveGroupRepository(scoped, { Uri.encode(it) }, { ChannelRecord() }, valid)
            .loadProgressively(api, genre, name, allow, page, complete) { failure() }
    }
}
