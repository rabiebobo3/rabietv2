package com.rabie.tv2.features.dlna.binding

import com.rabie.tv2.core.common.ui.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.features.dlna.live.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.domain.sources.StalkerSessionState191
import com.rabie.tv2.features.dlna.control.DlnaControlTransport191

/** Only actions required by MainMovieDlna174.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainMovieDlna174Scope191Actions {
    fun dlnaLanIp(): kotlin.String
    fun isStalkerServer(): kotlin.Boolean
    fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean
    fun ultimate187Headers(url: kotlin.String): kotlin.collections.Map<kotlin.String, kotlin.String>?
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainMovieDlna174Scope191(
    host: AndroidScreenHost191,
    private val provide_dlnaControl191: () -> com.rabie.tv2.features.dlna.control.DlnaControlTransport191,
    private val provide_sourceRequests191: () -> com.rabie.tv2.features.sources.servers.SourceRequests191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_stalkerSessionState: () -> com.rabie.tv2.domain.sources.StalkerSessionState191,
    private val actions: MainMovieDlna174Scope191Actions
) : AndroidBindingContext191(host) {
    internal val dlnaControl191: com.rabie.tv2.features.dlna.control.DlnaControlTransport191 get() = provide_dlnaControl191()
    internal val sourceRequests191: com.rabie.tv2.features.sources.servers.SourceRequests191 get() = provide_sourceRequests191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal val stalkerSessionState: com.rabie.tv2.domain.sources.StalkerSessionState191 get() = provide_stalkerSessionState()
    internal fun dlnaLanIp(): kotlin.String = actions.dlnaLanIp()
    internal fun isStalkerServer(): kotlin.Boolean = actions.isStalkerServer()
    internal fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = actions.sourceActivationLease(expectedServerId = expectedServerId)
    internal fun ultimate187Headers(url: kotlin.String): kotlin.collections.Map<kotlin.String, kotlin.String>? = actions.ultimate187Headers(url = url)
}
