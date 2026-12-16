package com.rabie.tv2.features.playback.binding
import com.rabie.tv2.core.ui.tasks.MainUiTasks191
import com.rabie.tv2.features.playback.session.MainNovaSession191
import com.rabie.tv2.features.playback.session.MainRecoverySession191
import com.rabie.tv2.presentation.screen.MainViewBindings191

import com.rabie.tv2.core.ui.AndroidBindingContext191
import com.rabie.tv2.core.ui.AndroidScreenHost191
import com.rabie.tv2.features.playback.session.MainPlaybackResources191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.core.contracts.XtreamCallback191
import com.rabie.tv2.application.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.core.storage.ScreenPreferences191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.playback.FreezeGuard191
import com.rabie.tv2.domain.playback.PlaybackLinkCache191
import com.rabie.tv2.domain.playback.PlaybackStartCoordinator191
import com.rabie.tv2.domain.playback.SmartPlaybackState191
import com.rabie.tv2.domain.sources.LiveLinkFlight
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.playback.player.*
import com.rabie.tv2.features.playback.player.Media3Preparation191
import com.rabie.tv2.features.playback.recovery.*
import com.rabie.tv2.features.sources.servers.MainFailover.*
import com.rabie.tv2.features.sources.xtream.*
import com.rabie.tv2.presentation.catalogue.CatalogueScreenState
import com.rabie.tv2.presentation.catalogue.ScreenNavigationState191

/** Only actions required by MainPlayer.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainPlayerScope191Actions {
    fun addDebug(msg: kotlin.String): kotlin.Unit
    fun applyResizeN(): kotlin.Unit
    fun createMedia3Preparation191(): com.rabie.tv2.features.playback.player.Media3Preparation191
    fun createPlaybackStart191(): com.rabie.tv2.domain.playback.PlaybackStartCoordinator191<com.rabie.tv2.domain.model.ChannelRecord>
    fun failoverNext(reason: kotlin.String): kotlin.Unit
    fun fetchXtreamApi(action: kotlin.String?, params: kotlin.collections.MutableMap<kotlin.String, kotlin.String>?, callback: com.rabie.tv2.core.contracts.XtreamCallback191): kotlin.Unit
    fun handleLiveError136(): kotlin.Boolean
    fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean
    fun isStalkerServer(): kotlin.Boolean
    fun novaError9(error: androidx.media3.common.PlaybackException): kotlin.Unit
    fun playNovaPlay(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int): kotlin.Unit
    fun playStalkerEpisode(episode: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit
    fun playStalkerLive(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit
    fun playStalkerMovie(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit
    fun primaryLive151(): kotlin.Boolean
    fun reconnectStalkerIfNeeded(): kotlin.Unit
    fun reconnectStalkerIfNeeded(force: kotlin.Boolean): kotlin.Unit
    fun showLoading(show: kotlin.Boolean): kotlin.Unit
    fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean
    fun tryBackupForCurrent(): kotlin.Boolean
    fun zapCardHide116(): kotlin.Unit
    fun zapCardShow116(nm: kotlin.String, logo: kotlin.String): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainPlayerScope191(
    host: AndroidScreenHost191,
    private val provide_castConnected191: () -> Boolean,
    private val provide_playbackCommands191: () -> com.rabie.tv2.domain.playback.PlaybackCommandOwner191,
    private val provide_catalogueScreenState: () -> com.rabie.tv2.presentation.catalogue.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_freezeGuard191: () -> com.rabie.tv2.domain.playback.FreezeGuard191<androidx.media3.exoplayer.ExoPlayer>,
    private val provide_navigationState191: () -> com.rabie.tv2.presentation.catalogue.ScreenNavigationState191,
    private val provide_novaLinkFlight9: () -> com.rabie.tv2.domain.sources.LiveLinkFlight,
    private val provide_novaSession191: () -> com.rabie.tv2.features.playback.session.MainNovaSession191,
    private val provide_playbackLinkCache191: () -> com.rabie.tv2.domain.playback.PlaybackLinkCache191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_playbackResources191: () -> com.rabie.tv2.features.playback.session.MainPlaybackResources191,
    private val provide_recoverySession191: () -> com.rabie.tv2.features.playback.session.MainRecoverySession191,
    private val provide_screenPreferences191: () -> com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_screenViews191: () -> com.rabie.tv2.presentation.screen.MainViewBindings191,
    private val provide_smartPlayback191: () -> com.rabie.tv2.domain.playback.SmartPlaybackState191,
    private val provide_sourceRequests191: () -> com.rabie.tv2.features.sources.servers.SourceRequests191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_uiTasks191: () -> com.rabie.tv2.core.ui.tasks.MainUiTasks191,
    private val actions: MainPlayerScope191Actions
) : AndroidBindingContext191(host) {
    internal val castConnected191 get() = provide_castConnected191()
    internal val playbackCommands191 get() = provide_playbackCommands191()
    internal val catalogueScreenState: com.rabie.tv2.presentation.catalogue.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueScreenState()
    internal val freezeGuard191: com.rabie.tv2.domain.playback.FreezeGuard191<androidx.media3.exoplayer.ExoPlayer> get() = provide_freezeGuard191()
    internal val navigationState191: com.rabie.tv2.presentation.catalogue.ScreenNavigationState191 get() = provide_navigationState191()
    internal val novaLinkFlight9: com.rabie.tv2.domain.sources.LiveLinkFlight get() = provide_novaLinkFlight9()
    internal val novaSession191: com.rabie.tv2.features.playback.session.MainNovaSession191 get() = provide_novaSession191()
    internal val playbackLinkCache191: com.rabie.tv2.domain.playback.PlaybackLinkCache191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_playbackLinkCache191()
    internal val playbackResources191: com.rabie.tv2.features.playback.session.MainPlaybackResources191 get() = provide_playbackResources191()
    internal val recoverySession191: com.rabie.tv2.features.playback.session.MainRecoverySession191 get() = provide_recoverySession191()
    internal val screenPreferences191: com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_screenPreferences191()
    internal val screenViews191: com.rabie.tv2.presentation.screen.MainViewBindings191 get() = provide_screenViews191()
    internal val smartPlayback191: com.rabie.tv2.domain.playback.SmartPlaybackState191 get() = provide_smartPlayback191()
    internal val sourceRequests191: com.rabie.tv2.features.sources.servers.SourceRequests191 get() = provide_sourceRequests191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal val uiTasks191: com.rabie.tv2.core.ui.tasks.MainUiTasks191 get() = provide_uiTasks191()
    internal fun addDebug(msg: kotlin.String): kotlin.Unit = actions.addDebug(msg = msg)
    internal fun applyResizeN(): kotlin.Unit = actions.applyResizeN()
    internal fun createMedia3Preparation191(): com.rabie.tv2.features.playback.player.Media3Preparation191 = actions.createMedia3Preparation191()
    internal fun createPlaybackStart191(): com.rabie.tv2.domain.playback.PlaybackStartCoordinator191<com.rabie.tv2.domain.model.ChannelRecord> = actions.createPlaybackStart191()
    internal fun failoverNext(reason: kotlin.String): kotlin.Unit = actions.failoverNext(reason = reason)
    internal fun fetchXtreamApi(action: kotlin.String?, params: kotlin.collections.MutableMap<kotlin.String, kotlin.String>?, callback: com.rabie.tv2.core.contracts.XtreamCallback191): kotlin.Unit = actions.fetchXtreamApi(action = action, params = params, callback = callback)
    internal fun handleLiveError136(): kotlin.Boolean = actions.handleLiveError136()
    internal fun isAdultContent(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Boolean = actions.isAdultContent(c = c)
    internal fun isStalkerServer(): kotlin.Boolean = actions.isStalkerServer()
    internal fun novaError9(error: androidx.media3.common.PlaybackException): kotlin.Unit = actions.novaError9(error = error)
    internal fun playNovaPlay(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int): kotlin.Unit = actions.playNovaPlay(c = c, pos = pos)
    internal fun playStalkerEpisode(episode: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = actions.playStalkerEpisode(episode = episode)
    internal fun playStalkerLive(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit = actions.playStalkerLive(c = c, pos = pos, doubleClick = doubleClick)
    internal fun playStalkerMovie(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit = actions.playStalkerMovie(c = c, pos = pos, doubleClick = doubleClick)
    internal fun primaryLive151(): kotlin.Boolean = actions.primaryLive151()
    internal fun reconnectStalkerIfNeeded(): kotlin.Unit = actions.reconnectStalkerIfNeeded()
    internal fun reconnectStalkerIfNeeded(force: kotlin.Boolean): kotlin.Unit = actions.reconnectStalkerIfNeeded(force = force)
    internal fun showLoading(show: kotlin.Boolean): kotlin.Unit = actions.showLoading(show = show)
    internal fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = actions.sourceActivationLease(expectedServerId = expectedServerId)
    internal fun tryBackupForCurrent(): kotlin.Boolean = actions.tryBackupForCurrent()
    internal fun zapCardHide116(): kotlin.Unit = actions.zapCardHide116()
    internal fun zapCardShow116(nm: kotlin.String, logo: kotlin.String): kotlin.Unit = actions.zapCardShow116(nm = nm, logo = logo)
}
