package com.rabie.tv2.features.sources.session

import com.rabie.tv2.data.sources.HttpServerReachabilityProbe191
import com.rabie.tv2.domain.sources.ServerReachabilityProbe191
import com.rabie.tv2.domain.sources.ServerVerification191
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.domain.sources.StalkerSessionState191
import com.rabie.tv2.domain.sources.XtreamSessionState191
import com.rabie.tv2.features.sources.servers.ServerScreenResources191
import com.rabie.tv2.features.sources.servers.SourceRequests191

/** App-host adapter bundle composed with the framework-free Sources session owner. */
internal class SourceFeatureSession191(
    onSourceChanged: (SourceFeatureSession191) -> Unit
) : AutoCloseable {
    val requests = SourceRequests191()
    /** Dialog and picker resources are tied to Android's source screen. */
    val screenResources = ServerScreenResources191()
    val reachabilityProbe: ServerReachabilityProbe191 = HttpServerReachabilityProbe191()
    private val protocol = SourceProtocolFeatureSession191 { onSourceChanged(this) }

    val stalker: StalkerSessionState191 get() = protocol.stalker
    val xtream: XtreamSessionState191 get() = protocol.xtream
    val verification: ServerVerification191 get() = protocol.verification
    val runtime: SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = protocol.runtime

    override fun close() {
        try { reachabilityProbe.close() } finally { screenResources.close() }
    }
}
