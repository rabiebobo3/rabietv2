package com.rabie.tv2.features.sources.binding

import com.android.volley.RequestQueue
import com.google.gson.JsonElement
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.sources.CatalogueReplySource191
import com.rabie.tv2.domain.sources.XtreamSessionState191

/** Feature-facing Xtream port. Concrete HTTP and provider parsers are supplied by the composition root. */
internal interface XtreamDataPort191 {
    fun fetch(
        session: XtreamSessionState191, requests: SourceRequests191, ttlMillis: Long,
        online: () -> Boolean, nowMillis: () -> Long, valid: () -> Boolean,
        encode: (String) -> String, action: String?, params: MutableMap<String, String>?,
        onSuccess: (String) -> Unit, onError: (String?) -> Unit
    )
    fun categoryResponse(
        kind: String, response: String?, session: XtreamSessionState191,
        catalogue: CatalogueStore191<ChannelRecord>, replySource: CatalogueReplySource191,
        allow: (ChannelRecord) -> Boolean
    )
    fun entryResponse(
        kind: String, response: String?, session: XtreamSessionState191,
        catalogue: CatalogueStore191<ChannelRecord>, replySource: CatalogueReplySource191,
        allow: (ChannelRecord) -> Boolean
    )
    fun readEpisodes(
        response: String?, session: XtreamSessionState191, seriesId: String,
        genreName: String, coverImage: String, encode: (String) -> String,
        seasonFolderId: (String) -> String, exists: (String) -> Boolean,
        nextOrder: () -> Int, allow: (ChannelRecord) -> Boolean,
        emit: (ChannelRecord) -> Unit
    )
}
