package com.rabie.tv2.features.sources.binding
import com.rabie.tv2.core.ui.tasks.MainUiTasks191

import com.rabie.tv2.core.ui.AndroidBindingContext191
import com.rabie.tv2.core.ui.AndroidScreenHost191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.application.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.domain.sources.StalkerSessionState191
import com.rabie.tv2.domain.sources.StalkerLiveGroupRefreshOwnership191

/** Only actions required by MainStalkerLiveGroups.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainStalkerLiveGroupsScope191Actions {
    fun stalkerTransportPort191(): StalkerTransportPort191
    fun stalkerSessionDataPort191(): StalkerSessionDataPort191
    fun clearLinkCache(): kotlin.Unit
    fun renderGallery(pid: kotlin.String): kotlin.Unit
    fun showLoading(show: kotlin.Boolean): kotlin.Unit
    fun stalkerApi9(): kotlin.String
    fun stalkerApi9(base: kotlin.String?): kotlin.String
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainStalkerLiveGroupsScope191(
    host: AndroidScreenHost191,
    private val provide_sourceRequests191: () -> com.rabie.tv2.features.sources.servers.SourceRequests191,
    private val provide_stalkerSessionState: () -> com.rabie.tv2.domain.sources.StalkerSessionState191,
    private val provide_uiTasks191: () -> com.rabie.tv2.core.ui.tasks.MainUiTasks191,
    private val actions: MainStalkerLiveGroupsScope191Actions
) : AndroidBindingContext191(host) {
    internal val sourceRequests191: com.rabie.tv2.features.sources.servers.SourceRequests191 get() = provide_sourceRequests191()
    /** Latest-refresh ownership is scoped to this source binding, not to an individual callback. */
    internal val liveGroupRefreshOwnership191 = StalkerLiveGroupRefreshOwnership191()
    internal val stalkerSessionState: com.rabie.tv2.domain.sources.StalkerSessionState191 get() = provide_stalkerSessionState()
    internal val uiTasks191: com.rabie.tv2.core.ui.tasks.MainUiTasks191 get() = provide_uiTasks191()
    internal fun stalkerTransportPort191(): StalkerTransportPort191 = actions.stalkerTransportPort191()
    internal fun stalkerSessionDataPort191(): StalkerSessionDataPort191 = actions.stalkerSessionDataPort191()
    internal fun clearLinkCache(): kotlin.Unit = actions.clearLinkCache()
    internal fun renderGallery(pid: kotlin.String): kotlin.Unit = actions.renderGallery(pid = pid)
    internal fun showLoading(show: kotlin.Boolean): kotlin.Unit = actions.showLoading(show = show)
    internal fun stalkerApi9(): kotlin.String = actions.stalkerApi9()
    internal fun stalkerApi9(base: kotlin.String?): kotlin.String = actions.stalkerApi9(base = base)
}
