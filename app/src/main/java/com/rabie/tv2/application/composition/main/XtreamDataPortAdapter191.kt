package com.rabie.tv2.application.composition.main

import android.net.Uri
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.sources.CatalogueReplySource191
import com.rabie.tv2.domain.sources.XtreamSessionState191
import com.rabie.tv2.features.sources.binding.XtreamDataPort191
import com.rabie.tv2.features.sources.xtream.CatalogueJson135
import com.rabie.tv2.data.sources.*

/** Data-layer wiring kept at the application composition boundary, never in the Xtream feature. */
internal class XtreamDataPortAdapter191(
    private val requestsProvider: () -> SourceRequests191
) : XtreamDataPort191 {
    override fun fetch(
        session: XtreamSessionState191, ttlMillis: Long,
        online: () -> Boolean, nowMillis: () -> Long, valid: () -> Boolean,
        encode: (String) -> String, action: String?, params: MutableMap<String, String>?,
        onSuccess: (String) -> Unit, onError: (String?) -> Unit
    ) {
        val requests = requestsProvider()
        XtreamSource191(
            session = session,
            transport = VolleyCatalogueTransport(requests.requestQueue, requests.requestTag),
            ttlMillis = ttlMillis, online = online, nowMillis = nowMillis,
            valid = valid, encode = encode
        ).fetch(action, params, onSuccess, onError)
    }

    override fun categoryResponse(
        kind: String, response: String?, session: XtreamSessionState191,
        catalogue: CatalogueStore191<ChannelRecord>, replySource: CatalogueReplySource191,
        allow: (ChannelRecord) -> Boolean
    ) {
        content(session, catalogue, replySource, allow).categoryResponse(kind, response)
    }

    override fun entryResponse(
        kind: String, response: String?, session: XtreamSessionState191,
        catalogue: CatalogueStore191<ChannelRecord>, replySource: CatalogueReplySource191,
        allow: (ChannelRecord) -> Boolean
    ) {
        content(session, catalogue, replySource, allow).entryResponse(kind, response)
    }

    private fun content(
        session: XtreamSessionState191, catalogue: CatalogueStore191<ChannelRecord>,
        replySource: CatalogueReplySource191, allow: (ChannelRecord) -> Boolean
    ) = XtreamCatalogueContent191(
        session = session, catalogue = catalogue,
        parser = {
            XtreamCatalogueParser(
                createEntry = { ChannelRecord() },
                elements = { json -> CatalogueJson135.elements(json, replySource) },
                encode = { Uri.encode(it) }
            )
        }, allow = allow
    )

    override fun readEpisodes(
        response: String?, session: XtreamSessionState191, seriesId: String,
        genreName: String, coverImage: String, encode: (String) -> String,
        seasonFolderId: (String) -> String, exists: (String) -> Boolean,
        nextOrder: () -> Int, allow: (ChannelRecord) -> Boolean,
        emit: (ChannelRecord) -> Unit
    ) {
        XtreamEpisodeParser({ ChannelRecord() }, encode).read(
            response, session.xtreamHost, session.xtreamUsername, session.xtreamPassword,
            seriesId, genreName, coverImage, seasonFolderId, exists, nextOrder, allow, emit
        )
    }
}
