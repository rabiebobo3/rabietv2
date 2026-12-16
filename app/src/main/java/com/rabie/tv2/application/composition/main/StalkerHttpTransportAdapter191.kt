package com.rabie.tv2.application.composition.main

import com.rabie.tv2.domain.sources.TextRequestTransport
import com.rabie.tv2.features.sources.binding.StalkerTransportPort191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.data.sources.VolleyCatalogueTransport
import com.rabie.tv2.data.sources.VolleyStalkerTransport

/** Android/Volley boundary for Stalker HTTP traffic. No parsing or session policy lives here. */
internal class StalkerHttpTransportAdapter191(private val requests: SourceRequests191) : StalkerTransportPort191 {
    override fun renewOnce(upstream: TextRequestTransport, valid: () -> Boolean, renew: ((Boolean) -> Unit) -> Unit): TextRequestTransport =
        com.rabie.tv2.data.sources.StalkerRenewOnceTransport(upstream, valid, renew)

    override fun transport(tag: Any, timeoutMillis: Int, headers: () -> Map<String, String>): TextRequestTransport =
        VolleyStalkerTransport(requests.requestQueue, tag, timeoutMillis, headers)

    override fun catalogueTransport(tag: Any, timeoutMillis: Int, retries: Int, headers: () -> Map<String, String>): TextRequestTransport =
        VolleyCatalogueTransport(requests.requestQueue, tag, timeoutMillis, retries, headers)

    override fun portalTransport(tag: Any, timeoutMillis: Int, headers: () -> Map<String, String>): TextRequestTransport =
        VolleyStalkerTransport(requests.portalRequestQueue, tag, timeoutMillis, headers)
}
