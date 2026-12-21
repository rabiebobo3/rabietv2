package com.rabie.tv2.features.dlna.binding

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.playback.session.PlaybackResourcesAccess191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.features.dlna.movie.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.storage.ScreenPreferences191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.features.dlna.control.DlnaControlTransport191
import com.rabie.tv2.features.dlna.discovery.DlnaDiscovery191
import com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState

/** Only actions required by MainDlna.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainDlnaScope191Actions {
    fun dlnaMovie174(ctrl: kotlin.String, source: kotlin.String, title: kotlin.String): kotlin.Unit
    fun dlnaMovie174(ctrl: kotlin.String, source: kotlin.String, title: kotlin.String, prepared187: kotlin.Boolean): kotlin.Unit
    fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainDlnaScope191(
    host: AndroidScreenHost191,
    private val provide_catalogueScreenState: () -> com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_dlnaControl191: () -> com.rabie.tv2.features.dlna.control.DlnaControlTransport191,
    private val provide_dlnaDiscovery191: () -> com.rabie.tv2.features.dlna.discovery.DlnaDiscovery191,
    private val provide_playbackResources191: () -> com.rabie.tv2.playback.session.PlaybackResourcesAccess191,
    private val provide_screenPreferences191: () -> com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_sourceRequests191: () -> com.rabie.tv2.features.sources.servers.SourceRequests191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val actions: MainDlnaScope191Actions
) : AndroidBindingContext191(host) {
    internal val catalogueScreenState: com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueScreenState()
    internal val dlnaControl191: com.rabie.tv2.features.dlna.control.DlnaControlTransport191 get() = provide_dlnaControl191()
    internal val dlnaDiscovery191: com.rabie.tv2.features.dlna.discovery.DlnaDiscovery191 get() = provide_dlnaDiscovery191()
    internal val playbackResources191: com.rabie.tv2.playback.session.PlaybackResourcesAccess191 get() = provide_playbackResources191()
    internal val screenPreferences191: com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_screenPreferences191()
    internal val sourceRequests191: com.rabie.tv2.features.sources.servers.SourceRequests191 get() = provide_sourceRequests191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal fun dlnaMovie174(ctrl: kotlin.String, source: kotlin.String, title: kotlin.String): kotlin.Unit = actions.dlnaMovie174(ctrl = ctrl, source = source, title = title)
    internal fun dlnaMovie174(ctrl: kotlin.String, source: kotlin.String, title: kotlin.String, prepared187: kotlin.Boolean): kotlin.Unit = actions.dlnaMovie174(ctrl = ctrl, source = source, title = title, prepared187 = prepared187)
    internal fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = actions.sourceActivationLease(expectedServerId = expectedServerId)
}
