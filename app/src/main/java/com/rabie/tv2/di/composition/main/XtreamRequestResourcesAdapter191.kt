package com.rabie.tv2.di.composition.main

import com.rabie.tv2.data.sources.VolleyCatalogueTransport
import com.rabie.tv2.domain.sources.SourceRequestCoordinator191
import com.rabie.tv2.domain.sources.TextRequestTransport
import com.rabie.tv2.features.sources.binding.XtreamRequestResources191
import com.rabie.tv2.features.sources.servers.SourceRequests191

/** Adapts host-owned Volley queues and Domain request leases to the Sources capability. */
internal class XtreamRequestResourcesAdapter191(
    private val requests: SourceRequests191
) : XtreamRequestResources191 {
    override fun transport(): TextRequestTransport =
        VolleyCatalogueTransport(requests.requestQueue, requests.requestTag)

    override fun captureRequest(): SourceRequestCoordinator191.RequestLease =
        requests.coordinator.captureRequest(SourceRequestCoordinator191.Protocol.XTREAM)
}
