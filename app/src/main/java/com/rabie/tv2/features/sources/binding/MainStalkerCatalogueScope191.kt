package com.rabie.tv2.features.sources.binding

import com.rabie.tv2.core.ui.AndroidBindingContext191
import com.rabie.tv2.core.ui.AndroidScreenHost191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.application.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.domain.sources.StalkerSessionState191
import com.rabie.tv2.domain.sources.TextRequestTransport
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.sources.m3u.*
import com.rabie.tv2.presentation.catalogue.ScreenNavigationState191
import com.rabie.tv2.presentation.catalogue.StalkerScreenState191

/** Only actions required by MainStalkerCatalogue.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainStalkerCatalogueScope191Actions {
    fun stalkerTransportPort191(): StalkerTransportPort191
    fun stalkerDataPort191(): StalkerCatalogueDataPort191
    fun bumpCatLoading(): kotlin.Unit
    fun extractStalkerUrl(cmd: kotlin.String, base: kotlin.String, streamId: kotlin.String): kotlin.String
    fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean
    fun legacyStalkerText191(): com.rabie.tv2.domain.sources.TextRequestTransport
    fun legacyStalkerText191(timeoutMillis: kotlin.Int): com.rabie.tv2.domain.sources.TextRequestTransport
    fun loadData(): kotlin.Unit
    fun renderGallery(pid: kotlin.String): kotlin.Unit
    fun showLoading(show: kotlin.Boolean): kotlin.Unit
    fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean
    fun startCatLoading(label: kotlin.String): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainStalkerCatalogueScope191(
    host: AndroidScreenHost191,
    private val provide_catalogueStore191: () -> com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_personalLibrary191: () -> com.rabie.tv2.domain.library.PersonalLibrary191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_navigationState191: () -> com.rabie.tv2.presentation.catalogue.ScreenNavigationState191,
    private val provide_sourceRequests191: () -> com.rabie.tv2.features.sources.servers.SourceRequests191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_stalkerScreen191: () -> com.rabie.tv2.presentation.catalogue.StalkerScreenState191,
    private val provide_stalkerSessionState: () -> com.rabie.tv2.domain.sources.StalkerSessionState191,
    private val actions: MainStalkerCatalogueScope191Actions
) : AndroidBindingContext191(host) {
    internal val catalogueStore191: com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueStore191()
    internal val personalLibrary191 get() = provide_personalLibrary191()
    internal val navigationState191: com.rabie.tv2.presentation.catalogue.ScreenNavigationState191 get() = provide_navigationState191()
    internal val sourceRequests191: com.rabie.tv2.features.sources.servers.SourceRequests191 get() = provide_sourceRequests191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal val stalkerScreen191: com.rabie.tv2.presentation.catalogue.StalkerScreenState191 get() = provide_stalkerScreen191()
    internal val stalkerSessionState: com.rabie.tv2.domain.sources.StalkerSessionState191 get() = provide_stalkerSessionState()
    internal fun stalkerTransportPort191(): StalkerTransportPort191 = actions.stalkerTransportPort191()
    internal fun stalkerDataPort191(): StalkerCatalogueDataPort191 = actions.stalkerDataPort191()
    internal fun bumpCatLoading(): kotlin.Unit = actions.bumpCatLoading()
    internal fun extractStalkerUrl(cmd: kotlin.String, base: kotlin.String, streamId: kotlin.String): kotlin.String = actions.extractStalkerUrl(cmd = cmd, base = base, streamId = streamId)
    internal fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = actions.isAdultContent(c = c)
    internal fun legacyStalkerText191(): com.rabie.tv2.domain.sources.TextRequestTransport = actions.legacyStalkerText191()
    internal fun legacyStalkerText191(timeoutMillis: kotlin.Int): com.rabie.tv2.domain.sources.TextRequestTransport = actions.legacyStalkerText191(timeoutMillis = timeoutMillis)
    internal fun loadData(): kotlin.Unit = actions.loadData()
    internal fun renderGallery(pid: kotlin.String): kotlin.Unit = actions.renderGallery(pid = pid)
    internal fun showLoading(show: kotlin.Boolean): kotlin.Unit = actions.showLoading(show = show)
    internal fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = actions.sourceActivationLease(expectedServerId = expectedServerId)
    internal fun startCatLoading(label: kotlin.String): kotlin.Unit = actions.startCatLoading(label = label)
}
