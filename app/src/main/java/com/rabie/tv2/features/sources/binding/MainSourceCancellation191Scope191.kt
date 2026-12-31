package com.rabie.tv2.features.sources.binding

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.domain.search.SearchSession191
import com.rabie.tv2.domain.sources.SourceCancellation191

/** Narrow host capabilities needed by the Sources cancellation composition. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainSourceCancellation191Scope191Actions {
    fun invalidateSourceActivation(): kotlin.Unit
    fun cancelCrossSourceSearch191(): kotlin.Unit
    fun cancelDlnaCommand(): kotlin.Unit
    fun cancelMovieRelayCommands(): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainSourceCancellation191Scope191(
    host: AndroidScreenHost191,
    private val provide_searchSession191: () -> com.rabie.tv2.domain.search.SearchSession191,
    private val provide_sourceCancellation191: () -> com.rabie.tv2.domain.sources.SourceCancellation191,
    private val provide_sourceRequests191: () -> com.rabie.tv2.features.sources.servers.SourceRequests191,
    private val actions: MainSourceCancellation191Scope191Actions
) : AndroidBindingContext191(host) {
    internal val searchSession191: com.rabie.tv2.domain.search.SearchSession191 get() = provide_searchSession191()
    internal val sourceCancellation191: com.rabie.tv2.domain.sources.SourceCancellation191 get() = provide_sourceCancellation191()
    internal val sourceRequests191: com.rabie.tv2.features.sources.servers.SourceRequests191 get() = provide_sourceRequests191()
    internal fun invalidateSourceActivation(): kotlin.Unit = actions.invalidateSourceActivation()
    internal fun cancelCrossSourceSearch191(): kotlin.Unit = actions.cancelCrossSourceSearch191()
    internal fun cancelDlnaCommand(): kotlin.Unit = actions.cancelDlnaCommand()
    internal fun cancelMovieRelayCommands(): kotlin.Unit = actions.cancelMovieRelayCommands()
}
