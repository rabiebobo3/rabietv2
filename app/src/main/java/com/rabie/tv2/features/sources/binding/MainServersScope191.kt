package com.rabie.tv2.features.sources.binding

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.playback.session.PlaybackResourcesAccess191
import com.rabie.tv2.features.sources.servers.ServerScreenResources191
import com.rabie.tv2.application.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.core.storage.ScreenPreferences191
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.sources.ServerVerification191
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.features.sources.m3u.*
import com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191
import com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191

/** Only actions required by MainServers.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainServersScope191Actions {
    fun addDebug(msg: kotlin.String): kotlin.Unit
    fun animateDialogShow(d: android.app.Dialog): kotlin.Unit
    fun clearLinkCache(): kotlin.Unit
    fun createServerAdapter191(servers: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord>): com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191<com.rabie.tv2.domain.model.ServerRecord>
    fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>
    fun failoverActivationStarted(ownedByFailover: kotlin.Boolean): kotlin.Unit
    fun loadData(): kotlin.Unit
    fun saveCurrentPlaybackTime(): kotlin.Unit
    fun showLoading(show: kotlin.Boolean): kotlin.Unit
    fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean
    fun startLiveVerify(cacheShown: kotlin.Boolean): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainServersScope191(
    host: AndroidScreenHost191,
    private val provide_catalogueStore191: () -> com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_navigationState191: () -> com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191,
    private val provide_playbackResources191: () -> com.rabie.tv2.playback.session.PlaybackResourcesAccess191,
    private val provide_screenPreferences191: () -> com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_serverScreen191: () -> com.rabie.tv2.features.sources.servers.ServerScreenResources191,
    private val provide_serverVerification191: () -> com.rabie.tv2.domain.sources.ServerVerification191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val actions: MainServersScope191Actions
) : AndroidBindingContext191(host) {
    internal val catalogueStore191: com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueStore191()
    internal val navigationState191: com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191 get() = provide_navigationState191()
    internal val playbackResources191: com.rabie.tv2.playback.session.PlaybackResourcesAccess191 get() = provide_playbackResources191()
    internal val screenPreferences191: com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_screenPreferences191()
    internal val serverScreen191: com.rabie.tv2.features.sources.servers.ServerScreenResources191 get() = provide_serverScreen191()
    internal val serverVerification191: com.rabie.tv2.domain.sources.ServerVerification191 get() = provide_serverVerification191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal fun addDebug(msg: kotlin.String): kotlin.Unit = actions.addDebug(msg = msg)
    internal fun animateDialogShow(d: android.app.Dialog): kotlin.Unit = actions.animateDialogShow(d = d)
    internal fun clearLinkCache(): kotlin.Unit = actions.clearLinkCache()
    internal fun createServerAdapter191(servers: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord>): com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191<com.rabie.tv2.domain.model.ServerRecord> = actions.createServerAdapter191(servers = servers)
    internal fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = actions.databaseSnapshot136()
    internal fun failoverActivationStarted(ownedByFailover: kotlin.Boolean): kotlin.Unit = actions.failoverActivationStarted(ownedByFailover = ownedByFailover)
    internal fun loadData(): kotlin.Unit = actions.loadData()
    internal fun saveCurrentPlaybackTime(): kotlin.Unit = actions.saveCurrentPlaybackTime()
    internal fun showLoading(show: kotlin.Boolean): kotlin.Unit = actions.showLoading(show = show)
    internal fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = actions.sourceActivationLease(expectedServerId = expectedServerId)
    internal fun startLiveVerify(cacheShown: kotlin.Boolean): kotlin.Unit = actions.startLiveVerify(cacheShown = cacheShown)
}
