package com.rabie.tv2.di.composition.main

import android.net.Uri
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.sources.CatalogueReplySource191
import com.rabie.tv2.domain.sources.XtreamSessionState191
import com.rabie.tv2.domain.sources.TextRequestTransport
import com.rabie.tv2.domain.sources.CancellableTextRequestTransport
import com.rabie.tv2.features.sources.binding.*
import com.rabie.tv2.features.sources.xtream.CatalogueJson135
import com.rabie.tv2.data.sources.*
import com.rabie.tv2.data.sources.xtream.*
import com.rabie.tv2.data.sources.stalker.*
import com.rabie.tv2.data.repositories.*

/** Compatibility facade; protocol workflows are implemented by independent collaborators. */
internal class XtreamDataPortAdapter191 : XtreamDataPort191 {
    private val requestsPort: XtreamRequestPort191 = XtreamHttpRequestAdapter191()
    private val cataloguePort: XtreamCataloguePort191 = XtreamCatalogueDataAdapter191()
    private val episodePort: XtreamEpisodePort191 = XtreamEpisodeDataAdapter191()

    override fun fetch(session: XtreamSessionState191, requests: SourceRequests191, ttlMillis: Long,
        online: () -> Boolean, nowMillis: () -> Long, valid: () -> Boolean, encode: (String) -> String,
        action: String?, params: MutableMap<String, String>?, onSuccess: (String) -> Unit, onError: (String?) -> Unit) =
        requestsPort.fetch(session, requests, ttlMillis, online, nowMillis, valid, encode, action, params, onSuccess, onError)

    override fun categoryResponse(kind: String, response: String?, session: XtreamSessionState191,
        catalogue: CatalogueStore191<ChannelRecord>, replySource: CatalogueReplySource191, allow: (ChannelRecord) -> Boolean) =
        cataloguePort.categoryResponse(kind, response, session, catalogue, replySource, allow)

    override fun entryResponse(kind: String, response: String?, session: XtreamSessionState191,
        catalogue: CatalogueStore191<ChannelRecord>, replySource: CatalogueReplySource191, allow: (ChannelRecord) -> Boolean) =
        cataloguePort.entryResponse(kind, response, session, catalogue, replySource, allow)

    override fun readEpisodes(response: String?, session: XtreamSessionState191, seriesId: String,
        genreName: String, coverImage: String, encode: (String) -> String, seasonFolderId: (String) -> String,
        exists: (String) -> Boolean, nextOrder: () -> Int, allow: (ChannelRecord) -> Boolean, emit: (ChannelRecord) -> Unit) =
        episodePort.readEpisodes(response, session, seriesId, genreName, coverImage, encode, seasonFolderId, exists, nextOrder, allow, emit)
}

/** HTTP request workflow only. */
internal class XtreamHttpRequestAdapter191 : XtreamRequestPort191 {
    override fun fetch(session: XtreamSessionState191, requests: SourceRequests191, ttlMillis: Long,
        online: () -> Boolean, nowMillis: () -> Long, valid: () -> Boolean, encode: (String) -> String,
        action: String?, params: MutableMap<String, String>?, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
        // A response belongs to the source generation active when this request was dispatched.
        // Source replacement invalidates the ticket before Volley cancellation is attempted.
        val sourceLease = requests.coordinator.captureRequest(com.rabie.tv2.domain.sources.SourceRequestCoordinator191.Protocol.XTREAM)
        val sourceStillCurrent = { valid() && sourceLease.isCurrent }
        val upstream = VolleyCatalogueTransport(requests.requestQueue, requests.requestTag)
        val leasedTransport = object : TextRequestTransport {
            override fun get(url: String, success: (String) -> Unit, failure: (String?) -> Unit) {
                if (upstream is CancellableTextRequestTransport) {
                    val cancellation = upstream.getCancellable(url,
                        { body ->
                            if (sourceStillCurrent()) success(body) else sourceLease.complete()
                        },
                        { error ->
                            if (sourceStillCurrent()) failure(error) else sourceLease.complete()
                        })
                    sourceLease.attachCancellation { cancellation.cancel() }
                } else {
                    upstream.get(url,
                        { body ->
                            if (sourceStillCurrent()) success(body) else sourceLease.complete()
                        },
                        { error ->
                            if (sourceStillCurrent()) failure(error) else sourceLease.complete()
                        })
                }
            }
        }
        try {
            XtreamSource191(session = session,
                transport = leasedTransport,
                ttlMillis = ttlMillis, online = online, nowMillis = nowMillis,
                valid = sourceStillCurrent, encode = encode
            ).fetch(action, params, { body ->
                sourceLease.deliverIfCurrent {
                    sourceLease.complete()
                    if (valid()) onSuccess(body)
                }
            }, { error ->
                sourceLease.deliverIfCurrent {
                    sourceLease.complete()
                    if (valid()) onError(error)
                }
            })
        } catch (error: RuntimeException) {
            // Synchronous URL/transport setup failures must not leave a live request lease behind.
            sourceLease.complete()
            throw error
        }
    }
}

/** Category and entry decoding; deliberately independent of HTTP execution. */
internal class XtreamCatalogueDataAdapter191 : XtreamCataloguePort191 {
    override fun categoryResponse(kind: String, response: String?, session: XtreamSessionState191,
        catalogue: CatalogueStore191<ChannelRecord>, replySource: CatalogueReplySource191, allow: (ChannelRecord) -> Boolean) {
        content(session, catalogue, replySource, allow).categoryResponse(kind, response)
    }
    override fun entryResponse(kind: String, response: String?, session: XtreamSessionState191,
        catalogue: CatalogueStore191<ChannelRecord>, replySource: CatalogueReplySource191, allow: (ChannelRecord) -> Boolean) {
        content(session, catalogue, replySource, allow).entryResponse(kind, response)
    }
    private fun content(session: XtreamSessionState191, catalogue: CatalogueStore191<ChannelRecord>,
        replySource: CatalogueReplySource191, allow: (ChannelRecord) -> Boolean) = XtreamCatalogueContent191(
        session = session, catalogue = catalogue,
        parser = { XtreamCatalogueParser(createEntry = { ChannelRecord() },
            elements = { json -> CatalogueJson135.elements(json, replySource) }, encode = { Uri.encode(it) }) }, allow = allow)
}

/** Series episode and season mapping only. */
internal class XtreamEpisodeDataAdapter191 : XtreamEpisodePort191 {
    override fun readEpisodes(response: String?, session: XtreamSessionState191, seriesId: String,
        genreName: String, coverImage: String, encode: (String) -> String, seasonFolderId: (String) -> String,
        exists: (String) -> Boolean, nextOrder: () -> Int, allow: (ChannelRecord) -> Boolean, emit: (ChannelRecord) -> Unit) {
        XtreamEpisodeParser({ ChannelRecord() }, encode).read(response, session.xtreamHost, session.xtreamUsername,
            session.xtreamPassword, seriesId, genreName, coverImage, seasonFolderId, exists, nextOrder, allow, emit)
    }
}
