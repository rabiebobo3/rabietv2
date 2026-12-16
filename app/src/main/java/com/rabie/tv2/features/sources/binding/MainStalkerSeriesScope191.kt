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
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.presentation.catalogue.CatalogueScreenState
import com.rabie.tv2.presentation.catalogue.ScreenNavigationState191

/** Only actions required by MainStalkerSeries.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainStalkerSeriesScope191Actions {
    fun stalkerTransportPort191(): StalkerTransportPort191
    fun stalkerDataPort191(): StalkerSeriesDataPort191
    fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>
    fun findChById(id: kotlin.String): com.rabie.tv2.domain.model.ChannelRecord?
    fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean
    fun legacyStalkerText191(): com.rabie.tv2.domain.sources.TextRequestTransport
    fun legacyStalkerText191(timeoutMillis: kotlin.Int): com.rabie.tv2.domain.sources.TextRequestTransport
    fun renewStalkerLive186(valid: () -> Boolean, done: (Boolean) -> Unit)
    fun renderGallery(pid: kotlin.String): kotlin.Unit
    fun showLoading(show: kotlin.Boolean): kotlin.Unit
    fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean
    fun startCatLoading(label: kotlin.String): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainStalkerSeriesScope191(
    host: AndroidScreenHost191,
    private val provide_catalogueScreenState: () -> com.rabie.tv2.presentation.catalogue.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_catalogueStore191: () -> com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_navigationState191: () -> com.rabie.tv2.presentation.catalogue.ScreenNavigationState191,
    private val provide_sourceRequests191: () -> com.rabie.tv2.features.sources.servers.SourceRequests191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_stalkerSessionState: () -> com.rabie.tv2.domain.sources.StalkerSessionState191,
    private val actions: MainStalkerSeriesScope191Actions
) : AndroidBindingContext191(host) {
    internal val catalogueScreenState: com.rabie.tv2.presentation.catalogue.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueScreenState()
    internal val catalogueStore191: com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueStore191()
    internal val navigationState191: com.rabie.tv2.presentation.catalogue.ScreenNavigationState191 get() = provide_navigationState191()
    internal val sourceRequests191: com.rabie.tv2.features.sources.servers.SourceRequests191 get() = provide_sourceRequests191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal val stalkerSessionState: com.rabie.tv2.domain.sources.StalkerSessionState191 get() = provide_stalkerSessionState()
    internal fun stalkerTransportPort191(): StalkerTransportPort191 = actions.stalkerTransportPort191()
    internal fun stalkerDataPort191(): StalkerSeriesDataPort191 = actions.stalkerDataPort191()
    internal fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = actions.databaseSnapshot136()
    internal fun findChById(id: kotlin.String): com.rabie.tv2.domain.model.ChannelRecord? = actions.findChById(id = id)
    internal fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = actions.isAdultContent(c = c)
    internal fun legacyStalkerText191(): com.rabie.tv2.domain.sources.TextRequestTransport = actions.legacyStalkerText191()
    internal fun legacyStalkerText191(timeoutMillis: kotlin.Int): com.rabie.tv2.domain.sources.TextRequestTransport = actions.legacyStalkerText191(timeoutMillis = timeoutMillis)
    internal fun renewStalkerLive186(valid: () -> Boolean, done: (Boolean) -> Unit) = actions.renewStalkerLive186(valid, done)
    internal fun renderGallery(pid: kotlin.String): kotlin.Unit = actions.renderGallery(pid = pid)
    internal fun showLoading(show: kotlin.Boolean): kotlin.Unit = actions.showLoading(show = show)
    internal fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = actions.sourceActivationLease(expectedServerId = expectedServerId)
    internal fun startCatLoading(label: kotlin.String): kotlin.Unit = actions.startCatLoading(label = label)
}
