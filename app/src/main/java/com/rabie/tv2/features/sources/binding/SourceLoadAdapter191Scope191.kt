package com.rabie.tv2.features.sources.binding

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.playback.SmartPlaybackState191
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.domain.sources.XtreamSessionState191
import com.rabie.tv2.features.sources.m3u.*
import com.rabie.tv2.features.sources.xtream.*
import com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191
import com.rabie.tv2.features.catalogue.presentation.StalkerScreenState191

/** Only actions required by SourceLoadAdapter191.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface SourceLoadAdapter191Scope191Actions {
    fun fetchM3U(url: kotlin.String): kotlin.Unit
    fun fetchStalkerMacPortal(portalUrl: kotlin.String): kotlin.Unit
    fun fetchXtreamData(serverUrl: kotlin.String, username: kotlin.String, password: kotlin.String): kotlin.Unit
    fun getServersList(): kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord>
    fun readLocalM3U(uri: android.net.Uri): kotlin.Unit
    fun setModeAfterLoad(): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class SourceLoadAdapter191Scope191(
    host: AndroidScreenHost191,
    private val provide_catalogueStore191: () -> com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_navigationState191: () -> com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191,
    private val provide_smartPlayback191: () -> com.rabie.tv2.domain.playback.SmartPlaybackState191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_stalkerScreen191: () -> com.rabie.tv2.features.catalogue.presentation.StalkerScreenState191,
    private val provide_xtreamSessionState191: () -> com.rabie.tv2.domain.sources.XtreamSessionState191,
    private val actions: SourceLoadAdapter191Scope191Actions
) : AndroidBindingContext191(host) {
    internal val catalogueStore191: com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueStore191()
    internal val navigationState191: com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191 get() = provide_navigationState191()
    internal val smartPlayback191: com.rabie.tv2.domain.playback.SmartPlaybackState191 get() = provide_smartPlayback191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal val stalkerScreen191: com.rabie.tv2.features.catalogue.presentation.StalkerScreenState191 get() = provide_stalkerScreen191()
    internal val xtreamSessionState191: com.rabie.tv2.domain.sources.XtreamSessionState191 get() = provide_xtreamSessionState191()
    internal fun fetchM3U(url: kotlin.String): kotlin.Unit = actions.fetchM3U(url = url)
    internal fun fetchStalkerMacPortal(portalUrl: kotlin.String): kotlin.Unit = actions.fetchStalkerMacPortal(portalUrl = portalUrl)
    internal fun fetchXtreamData(serverUrl: kotlin.String, username: kotlin.String, password: kotlin.String): kotlin.Unit = actions.fetchXtreamData(serverUrl = serverUrl, username = username, password = password)
    internal fun getServersList(): kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord> = actions.getServersList()
    internal fun readLocalM3U(uri: android.net.Uri): kotlin.Unit = actions.readLocalM3U(uri = uri)
    internal fun setModeAfterLoad(): kotlin.Unit = actions.setModeAfterLoad()
}
