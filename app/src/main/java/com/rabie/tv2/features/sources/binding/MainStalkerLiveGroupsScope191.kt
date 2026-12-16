package com.rabie.tv2.features.sources.binding
import com.rabie.tv2.core.ui.tasks.MainUiTasks191

import com.rabie.tv2.core.ui.AndroidBindingContext191
import com.rabie.tv2.core.ui.AndroidScreenHost191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.application.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.domain.sources.StalkerSessionState191

/** Only actions required by MainStalkerLiveGroups.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainStalkerLiveGroupsScope191Actions {
    fun liveGroupsDataPort191(): StalkerLiveGroupsDataPort191
    fun sourceActivationLease(expectedServerId: String): () -> Boolean
    fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): Boolean
    fun renderLivePreview191(items: List<com.rabie.tv2.domain.model.ChannelRecord>)
    fun stalkerTransportPort191(): StalkerTransportPort191
    fun stalkerDataPort191(): StalkerSessionDataPort191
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
    private val provide_catalogueScreenState: () -> com.rabie.tv2.presentation.catalogue.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_catalogueStore191: () -> com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_navigationState191: () -> com.rabie.tv2.presentation.catalogue.ScreenNavigationState191,
    private val provide_personalLibrary191: () -> com.rabie.tv2.domain.library.PersonalLibrary191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_sourceRequests191: () -> com.rabie.tv2.features.sources.servers.SourceRequests191,
    private val provide_stalkerSessionState: () -> com.rabie.tv2.domain.sources.StalkerSessionState191,
    private val provide_uiTasks191: () -> com.rabie.tv2.core.ui.tasks.MainUiTasks191,
    private val actions: MainStalkerLiveGroupsScope191Actions
) : AndroidBindingContext191(host) {
    internal val catalogueScreenState get() = provide_catalogueScreenState()
    internal val catalogueStore191 get() = provide_catalogueStore191()
    internal val navigationState191 get() = provide_navigationState191()
    internal val personalLibrary191 get() = provide_personalLibrary191()
    internal val sourceRuntime191 get() = provide_sourceRuntime191()
    internal val liveGroupGeneration191 = java.util.concurrent.atomic.AtomicInteger()
    internal val liveGroupRefreshOwnership191 = com.rabie.tv2.domain.sources.StalkerLiveGroupRefreshOwnership191()
    internal fun liveGroupsDataPort191() = actions.liveGroupsDataPort191()
    internal fun sourceActivationLease(expectedServerId: String) = actions.sourceActivationLease(expectedServerId)
    internal fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord) = actions.isAdultContent(c)
    internal fun renderLivePreview191(items: List<com.rabie.tv2.domain.model.ChannelRecord>) = actions.renderLivePreview191(items)
    internal val sourceRequests191: com.rabie.tv2.features.sources.servers.SourceRequests191 get() = provide_sourceRequests191()
    internal val stalkerSessionState: com.rabie.tv2.domain.sources.StalkerSessionState191 get() = provide_stalkerSessionState()
    internal val uiTasks191: com.rabie.tv2.core.ui.tasks.MainUiTasks191 get() = provide_uiTasks191()
    internal fun stalkerTransportPort191(): StalkerTransportPort191 = actions.stalkerTransportPort191()
    internal fun stalkerDataPort191(): StalkerSessionDataPort191 = actions.stalkerDataPort191()
    internal fun clearLinkCache(): kotlin.Unit = actions.clearLinkCache()
    internal fun renderGallery(pid: kotlin.String): kotlin.Unit = actions.renderGallery(pid = pid)
    internal fun showLoading(show: kotlin.Boolean): kotlin.Unit = actions.showLoading(show = show)
    internal fun stalkerApi9(): kotlin.String = actions.stalkerApi9()
    internal fun stalkerApi9(base: kotlin.String?): kotlin.String = actions.stalkerApi9(base = base)
}
