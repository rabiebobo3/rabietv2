package com.rabie.tv2.di.composition.main

import com.rabie.tv2.domain.sources.TextRequestTransport
import com.rabie.tv2.domain.sources.CancellableTextRequestTransport
import com.rabie.tv2.features.sources.binding.StalkerTransportPort191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.data.sources.VolleyCatalogueTransport
import com.rabie.tv2.data.sources.stalker.VolleyStalkerTransport

/** Android/Volley boundary for Stalker HTTP traffic. No parsing or session policy lives here. */
internal class StalkerHttpTransportAdapter191(private val requests: SourceRequests191) : StalkerTransportPort191 {
    override fun transport(tag: Any, timeoutMillis: Int, headers: () -> Map<String, String>): TextRequestTransport =
        generationBound(VolleyStalkerTransport(requests.requestQueue, tag, timeoutMillis, headers))

    override fun catalogueTransport(tag: Any, timeoutMillis: Int, retries: Int, headers: () -> Map<String, String>): TextRequestTransport =
        generationBound(VolleyCatalogueTransport(requests.requestQueue, tag, timeoutMillis, retries, headers))

    override fun portalTransport(tag: Any, timeoutMillis: Int, headers: () -> Map<String, String>): TextRequestTransport =
        generationBound(VolleyStalkerTransport(requests.portalRequestQueue, tag, timeoutMillis, headers))

    override fun cancellableTransport(tag: Any, timeoutMillis: Int, headers: () -> Map<String, String>): CancellableTextRequestTransport =
        VolleyStalkerTransport(requests.requestQueue, tag, timeoutMillis, headers)

    /** Drops both success and error callbacks once the source generation has been revoked. */
    private fun generationBound(delegate: TextRequestTransport): TextRequestTransport =
        object : TextRequestTransport {
            override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
                val lease = requests.coordinator.captureRequest(com.rabie.tv2.domain.sources.SourceRequestCoordinator191.Protocol.STALKER)
                val success: (String) -> Unit = { body ->
                    lease.deliverIfCurrent {
                        lease.complete()
                        onSuccess(body)
                    }
                }
                val failure: (String?) -> Unit = { error ->
                    lease.deliverIfCurrent {
                        lease.complete()
                        onError(error)
                    }
                }
                try {
                    if (delegate is CancellableTextRequestTransport) {
                        val cancellation = delegate.getCancellable(url, success, failure)
                        lease.attachCancellation { cancellation.cancel() }
                    } else {
                        delegate.get(url, success, failure)
                    }
                } catch (error: RuntimeException) {
                    lease.complete()
                    throw error
                }
            }
        }
}
