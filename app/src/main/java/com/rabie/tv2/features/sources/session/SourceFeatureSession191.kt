package com.rabie.tv2.features.sources.session

import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.features.sources.servers.ServerScreenResources191
import com.rabie.tv2.features.sources.servers.HttpServerReachabilityProbe191
import com.rabie.tv2.domain.sources.ServerReachabilityProbe191
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.sources.ServerVerification191
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.domain.sources.StalkerSessionState191
import com.rabie.tv2.domain.sources.XtreamSessionState191

/**
 * Owns source activation, request resources and protocol session state for one Main screen.
 *
 * Protocol credentials/session state stay with Sources rather than Catalogue. The callback is
 * supplied by the composition root because source replacement also invalidates dependent search
 * and DLNA work; it receives this owner so the verification state is never reached through a
 * second global holder.
 */
internal class SourceFeatureSession191(
    private val createReachabilityProbe: () -> ServerReachabilityProbe191 = { HttpServerReachabilityProbe191() },
    onSourceChanged: (SourceFeatureSession191) -> Unit
) : AutoCloseable {
    val requests = SourceRequests191()
    /** Android source-screen resources are owned by the same per-screen source session. */
    val screenResources = ServerScreenResources191()
    val reachabilityProbe: ServerReachabilityProbe191 by lazy { createReachabilityProbe() }
    val stalker = StalkerSessionState191()
    val xtream = XtreamSessionState191()
    val verification = ServerVerification191()
    val runtime = SourceRuntime191<ServerRecord> { onSourceChanged(this) }

    override fun close() {
        try { reachabilityProbe.close() } finally { screenResources.close() }
    }
}
