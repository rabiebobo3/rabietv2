package com.rabie.tv2.features.sources.session

import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.sources.ServerVerification191
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.domain.sources.StalkerSessionState191
import com.rabie.tv2.domain.sources.XtreamSessionState191

/**
 * Framework-free protocol and activation state owned by one Sources feature session.
 * Android request queues, dialogs, reachability implementations, and callbacks remain host adapters.
 */
class SourceProtocolFeatureSession191(onSourceChanged: () -> Unit) {
    val stalker = StalkerSessionState191()
    val xtream = XtreamSessionState191()
    val verification = ServerVerification191()
    val runtime = SourceRuntime191<ServerRecord> { onSourceChanged() }
}
