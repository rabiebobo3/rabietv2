package com.rabie.tv2.features.sources.binding

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.application.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.domain.catalogue.CatalogueRefreshState191
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.playback.SmartPlaybackState191
import com.rabie.tv2.domain.sources.CancellablePlaylistDownloader191
import com.rabie.tv2.domain.sources.SourceLoadCoordinator191
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191

/** Only actions required by MainM3u.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainM3uScope191Actions {
    fun createSourceLoader191(): com.rabie.tv2.domain.sources.SourceLoadCoordinator191
    fun finishRefresh151(success: kotlin.Boolean): kotlin.Unit
    fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean
    fun setModeAfterLoad(): kotlin.Unit
    fun showLoading(show: kotlin.Boolean): kotlin.Unit
    fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainM3uScope191(
    host: AndroidScreenHost191,
    private val provide_playlistDownloader191: () -> com.rabie.tv2.domain.sources.CancellablePlaylistDownloader191,
    private val provide_catalogueRefreshState191: () -> com.rabie.tv2.domain.catalogue.CatalogueRefreshState191,
    private val provide_catalogueStore191: () -> com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_navigationState191: () -> com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191,
    private val provide_smartPlayback191: () -> com.rabie.tv2.domain.playback.SmartPlaybackState191,
    private val provide_sourceRequests191: () -> com.rabie.tv2.features.sources.servers.SourceRequests191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val actions: MainM3uScope191Actions
) : AndroidBindingContext191(host) {
    internal fun createPlaylistDownloader191(): com.rabie.tv2.domain.sources.CancellablePlaylistDownloader191 = provide_playlistDownloader191()
    internal val catalogueRefreshState191: com.rabie.tv2.domain.catalogue.CatalogueRefreshState191 get() = provide_catalogueRefreshState191()
    internal val catalogueStore191: com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueStore191()
    internal val navigationState191: com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191 get() = provide_navigationState191()
    internal val smartPlayback191: com.rabie.tv2.domain.playback.SmartPlaybackState191 get() = provide_smartPlayback191()
    internal val sourceRequests191: com.rabie.tv2.features.sources.servers.SourceRequests191 get() = provide_sourceRequests191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal fun createSourceLoader191(): com.rabie.tv2.domain.sources.SourceLoadCoordinator191 = actions.createSourceLoader191()
    internal fun finishRefresh151(success: kotlin.Boolean): kotlin.Unit = actions.finishRefresh151(success = success)
    internal fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = actions.isAdultContent(c = c)
    internal fun setModeAfterLoad(): kotlin.Unit = actions.setModeAfterLoad()
    internal fun showLoading(show: kotlin.Boolean): kotlin.Unit = actions.showLoading(show = show)
    internal fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = actions.sourceActivationLease(expectedServerId = expectedServerId)
}
