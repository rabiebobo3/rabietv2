package com.rabie.tv2.features.playback.binding
import com.rabie.tv2.features.playback.session.MainNovaSession191

import com.rabie.tv2.core.ui.AndroidBindingContext191
import com.rabie.tv2.core.ui.AndroidScreenHost191
import com.rabie.tv2.core.contracts.PortalScreenSnapshot191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.features.sources.stalker.Ultimate187Host
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.core.storage.ScreenPreferences191
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.search.SearchSession191
import com.rabie.tv2.domain.sources.LiveLinkFlight
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.domain.sources.StalkerSessionState191
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.playback.player.*
import com.rabie.tv2.features.playback.player.MainPlayer.*

/** Only actions required by NovaSourceAdapter191.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface NovaSourceAdapter191Scope191Actions {
    fun catalogueSnapshot136(map: kotlin.collections.Map<kotlin.String, kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>>): kotlin.collections.Map<kotlin.String, kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>>
    fun cleanChName(raw: kotlin.String): kotlin.String
    fun createUltimate187Host191(): com.rabie.tv2.features.sources.stalker.Ultimate187Host
    fun getServersList(): kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord>
    fun novaFail9(msg: kotlin.String): kotlin.Unit
    fun novaResolve9(): kotlin.Unit
    fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean
    fun swapStreamFmt(u: kotlin.String): kotlin.String
    fun ultimate187Headers(url: kotlin.String): kotlin.collections.Map<kotlin.String, kotlin.String>?
    fun ultimate187Snapshot191(): com.rabie.tv2.core.contracts.PortalScreenSnapshot191
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class NovaSourceAdapter191Scope191(
    host: AndroidScreenHost191,
    private val provide_castConnected191: () -> Boolean,
    private val provide_catalogueStore191: () -> com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_playbackCommands191: () -> com.rabie.tv2.domain.playback.PlaybackCommandOwner191,
    private val provide_recoverySession191: () -> com.rabie.tv2.features.playback.session.MainRecoverySession191,
    private val provide_novaLinkFlight9: () -> com.rabie.tv2.domain.sources.LiveLinkFlight,
    private val provide_novaSession191: () -> com.rabie.tv2.features.playback.session.MainNovaSession191,
    private val provide_screenPreferences191: () -> com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_searchSession191: () -> com.rabie.tv2.domain.search.SearchSession191,
    private val provide_sourceRequests191: () -> com.rabie.tv2.features.sources.servers.SourceRequests191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_stalkerSessionState: () -> com.rabie.tv2.domain.sources.StalkerSessionState191,
    private val actions: NovaSourceAdapter191Scope191Actions
) : AndroidBindingContext191(host) {
    internal val castConnected191 get() = provide_castConnected191()
    internal val catalogueStore191: com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueStore191()
    internal val playbackCommands191 get() = provide_playbackCommands191()
    internal val recoverySession191 get() = provide_recoverySession191()
    internal val novaLinkFlight9: com.rabie.tv2.domain.sources.LiveLinkFlight get() = provide_novaLinkFlight9()
    internal val novaSession191: com.rabie.tv2.features.playback.session.MainNovaSession191 get() = provide_novaSession191()
    internal val screenPreferences191: com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_screenPreferences191()
    internal val searchSession191: com.rabie.tv2.domain.search.SearchSession191 get() = provide_searchSession191()
    internal val sourceRequests191: com.rabie.tv2.features.sources.servers.SourceRequests191 get() = provide_sourceRequests191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal val stalkerSessionState: com.rabie.tv2.domain.sources.StalkerSessionState191 get() = provide_stalkerSessionState()
    internal fun catalogueSnapshot136(map: kotlin.collections.Map<kotlin.String, kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>>): kotlin.collections.Map<kotlin.String, kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>> = actions.catalogueSnapshot136(map = map)
    internal fun cleanChName(raw: kotlin.String): kotlin.String = actions.cleanChName(raw = raw)
    internal fun createUltimate187Host191(): com.rabie.tv2.features.sources.stalker.Ultimate187Host = actions.createUltimate187Host191()
    internal fun getServersList(): kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord> = actions.getServersList()
    internal fun novaFail9(msg: kotlin.String): kotlin.Unit = actions.novaFail9(msg = msg)
    internal fun novaResolve9(): kotlin.Unit = actions.novaResolve9()
    internal fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = actions.sourceActivationLease(expectedServerId = expectedServerId)
    internal fun swapStreamFmt(u: kotlin.String): kotlin.String = actions.swapStreamFmt(u = u)
    internal fun ultimate187Headers(url: kotlin.String): kotlin.collections.Map<kotlin.String, kotlin.String>? = actions.ultimate187Headers(url = url)
    internal fun ultimate187Snapshot191(): com.rabie.tv2.core.contracts.PortalScreenSnapshot191 = actions.ultimate187Snapshot191()
}
