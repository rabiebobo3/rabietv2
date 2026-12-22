package com.rabie.tv2.features.sources.binding
import com.rabie.tv2.core.common.ui.tasks.MainUiTasks191
import com.rabie.tv2.playback.session.NovaSessionAccess191
import com.rabie.tv2.playback.session.RecoverySessionAccess191
import com.rabie.tv2.presentation.screen.MainViewBindings191

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.playback.session.PlaybackResourcesAccess191
import com.rabie.tv2.application.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.core.storage.ScreenPreferences191
import com.rabie.tv2.domain.catalogue.CatalogueRefreshState191
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.domain.sources.ServerReachabilityProbe191
import com.rabie.tv2.domain.playback.SmartPlaybackState191
import com.rabie.tv2.domain.sources.StalkerSessionState191
import com.rabie.tv2.domain.playback.PlaybackCommandOwner191
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.features.sources.m3u.*
import com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

/** Only actions required by MainFailover.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainFailoverScope191Actions {
    fun activateServerForFailover(server: com.rabie.tv2.domain.model.ServerRecord, scopeReady: (() -> kotlin.Boolean) -> kotlin.Unit): kotlin.Unit
    fun actuallyPlayChannel(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean, forcedPos: kotlin.Long): kotlin.Unit
    fun bindPlayerSurface191(player: androidx.media3.exoplayer.ExoPlayer?): kotlin.Unit
    fun addDebug(msg: kotlin.String): kotlin.Unit
    fun cancelSourceRequests(): kotlin.Unit
    fun clearLinkCache(): kotlin.Unit
    fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>
    fun finishRefresh151(success: kotlin.Boolean): kotlin.Unit
    fun getServersList(): kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord>
    fun liveKey136(): kotlin.String
    fun loadData(): kotlin.Unit
    fun novaStopGuard9(): kotlin.Unit
    fun playChannel(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit
    fun prepareSmart(url: kotlin.String, resumePos: kotlin.Long): kotlin.Unit
    fun primaryLive151(): kotlin.Boolean
    fun reprepareCurrent(): kotlin.Unit
    fun saveServersList(list: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord>): kotlin.Unit
    fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean
    fun showLoading(show: kotlin.Boolean): kotlin.Unit
    fun signalLive151(): kotlin.Unit
    fun signalLive151(started: kotlin.Long): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainFailoverScope191(
    host: AndroidScreenHost191,
    private val provide_catalogueRefreshState191: () -> com.rabie.tv2.domain.catalogue.CatalogueRefreshState191,
    private val provide_catalogueStore191: () -> com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_navigationState191: () -> com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191,
    private val provide_novaSession191: () -> com.rabie.tv2.playback.session.NovaSessionAccess191,
    private val provide_playbackResources191: () -> com.rabie.tv2.playback.session.PlaybackResourcesAccess191,
    private val provide_playbackCommands191: () -> com.rabie.tv2.domain.playback.PlaybackCommandOwner191,
    private val provide_recoverySession191: () -> com.rabie.tv2.playback.session.RecoverySessionAccess191,
    private val provide_screenPreferences191: () -> com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_screenViews191: () -> com.rabie.tv2.presentation.screen.MainViewBindings191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_serverReachabilityProbe191: () -> com.rabie.tv2.domain.sources.ServerReachabilityProbe191,
    private val provide_smartPlayback191: () -> com.rabie.tv2.domain.playback.SmartPlaybackState191,
    private val provide_stalkerSessionState: () -> com.rabie.tv2.domain.sources.StalkerSessionState191,
    private val provide_uiTasks191: () -> com.rabie.tv2.core.common.ui.tasks.MainUiTasks191,
    private val actions: MainFailoverScope191Actions
) : AndroidBindingContext191(host) {
    internal val catalogueRefreshState191: com.rabie.tv2.domain.catalogue.CatalogueRefreshState191 get() = provide_catalogueRefreshState191()
    internal val catalogueStore191: com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueStore191()
    internal val navigationState191: com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191 get() = provide_navigationState191()
    internal val novaSession191: com.rabie.tv2.playback.session.NovaSessionAccess191 get() = provide_novaSession191()
    internal val playbackResources191: com.rabie.tv2.playback.session.PlaybackResourcesAccess191 get() = provide_playbackResources191()
    internal val playbackCommands191: com.rabie.tv2.domain.playback.PlaybackCommandOwner191 get() = provide_playbackCommands191()
    internal val recoverySession191: com.rabie.tv2.playback.session.RecoverySessionAccess191 get() = provide_recoverySession191()
    internal val screenPreferences191: com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_screenPreferences191()
    internal val screenViews191: com.rabie.tv2.presentation.screen.MainViewBindings191 get() = provide_screenViews191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal val serverReachabilityProbe191: com.rabie.tv2.domain.sources.ServerReachabilityProbe191 get() = provide_serverReachabilityProbe191()
    internal val smartPlayback191: com.rabie.tv2.domain.playback.SmartPlaybackState191 get() = provide_smartPlayback191()
    internal val stalkerSessionState: com.rabie.tv2.domain.sources.StalkerSessionState191 get() = provide_stalkerSessionState()
    internal val uiTasks191: com.rabie.tv2.core.common.ui.tasks.MainUiTasks191 get() = provide_uiTasks191()
    internal fun activateServerForFailover(server: com.rabie.tv2.domain.model.ServerRecord, scopeReady: (() -> kotlin.Boolean) -> kotlin.Unit): kotlin.Unit = actions.activateServerForFailover(server = server, scopeReady = scopeReady)
    internal fun actuallyPlayChannel(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean, forcedPos: kotlin.Long): kotlin.Unit = actions.actuallyPlayChannel(c = c, pos = pos, doubleClick = doubleClick, forcedPos = forcedPos)
    internal fun bindPlayerSurface191(player: androidx.media3.exoplayer.ExoPlayer?): kotlin.Unit = actions.bindPlayerSurface191(player)
    internal fun addDebug(msg: kotlin.String): kotlin.Unit = actions.addDebug(msg = msg)
    internal fun cancelSourceRequests(): kotlin.Unit = actions.cancelSourceRequests()
    internal fun clearLinkCache(): kotlin.Unit = actions.clearLinkCache()
    internal fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = actions.databaseSnapshot136()
    internal fun finishRefresh151(success: kotlin.Boolean): kotlin.Unit = actions.finishRefresh151(success = success)
    internal fun getServersList(): kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord> = actions.getServersList()
    internal fun liveKey136(): kotlin.String = actions.liveKey136()
    internal fun loadData(): kotlin.Unit = actions.loadData()
    internal fun novaStopGuard9(): kotlin.Unit = actions.novaStopGuard9()
    internal fun playChannel(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit = actions.playChannel(c = c, pos = pos, doubleClick = doubleClick)
    internal fun prepareSmart(url: kotlin.String, resumePos: kotlin.Long): kotlin.Unit = actions.prepareSmart(url = url, resumePos = resumePos)
    internal fun primaryLive151(): kotlin.Boolean = actions.primaryLive151()
    internal fun reprepareCurrent(): kotlin.Unit = actions.reprepareCurrent()
    internal fun saveServersList(list: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord>): kotlin.Unit = actions.saveServersList(list = list)
    internal fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = actions.sourceActivationLease(expectedServerId = expectedServerId)
    internal fun showLoading(show: kotlin.Boolean): kotlin.Unit = actions.showLoading(show = show)
    internal fun signalLive151(): kotlin.Unit = actions.signalLive151()
    internal fun signalLive151(started: kotlin.Long): kotlin.Unit = actions.signalLive151(started = started)
}
