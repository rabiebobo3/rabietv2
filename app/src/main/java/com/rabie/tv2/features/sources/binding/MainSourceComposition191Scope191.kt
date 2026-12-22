package com.rabie.tv2.features.sources.binding

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.sources.SourceRuntime191

/** Host-backed source activation actions owned by the Sources adapter composition. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainSourceComposition191Scope191Actions {
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainSourceComposition191Scope191(
    host: AndroidScreenHost191,
    private val provide_sourceRequests191: () -> com.rabie.tv2.features.sources.servers.SourceRequests191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val actions: MainSourceComposition191Scope191Actions
) : AndroidBindingContext191(host) {
    internal val sourceRequests191: com.rabie.tv2.features.sources.servers.SourceRequests191 get() = provide_sourceRequests191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
}
