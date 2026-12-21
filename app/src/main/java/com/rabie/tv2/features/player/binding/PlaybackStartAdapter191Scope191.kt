package com.rabie.tv2.features.player.binding
import com.rabie.tv2.playback.session.MainNovaSession191
import com.rabie.tv2.playback.session.MainRecoverySession191
import com.rabie.tv2.presentation.screen.MainViewBindings191

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.playback.session.MainPlaybackResources191
import com.rabie.tv2.application.*
import com.rabie.tv2.features.cast.ui.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.core.storage.ScreenPreferences191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.playback.SmartPlaybackState191
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.domain.sources.XtreamSessionState191
import com.rabie.tv2.features.favorites.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

/** Only actions required by PlaybackStartAdapter191.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface PlaybackStartAdapter191Scope191Actions {
    fun activeCast167(): com.google.android.gms.cast.framework.CastSession?
    fun alignPlaybackStartSurface191(doubleClick: kotlin.Boolean, player: androidx.media3.exoplayer.ExoPlayer?): kotlin.Unit
    fun bindPlaybackStartSurface191(doubleClick: kotlin.Boolean, player: androidx.media3.exoplayer.ExoPlayer?): kotlin.Unit
    fun addToWatchHistory(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit
    fun castCurrent(): kotlin.Unit
    fun fetchShortEpg(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit
    fun fetchTMDBInfo(ch: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit
    fun formatTime(ms: kotlin.Long): kotlin.String
    fun freezeStart9(): kotlin.Unit
    fun novaStopGuard9(): kotlin.Unit
    fun posKey(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.String
    fun prepareSmart(url: kotlin.String, resumePos: kotlin.Long, autoPlay: kotlin.Boolean): kotlin.Unit
    fun saveCurrentPlaybackTime(): kotlin.Unit
    fun showLoading(show: kotlin.Boolean): kotlin.Unit
    fun showSmartHud(): kotlin.Unit
    fun startHeartbeat(): kotlin.Unit
    fun toggleFull(full: kotlin.Boolean): kotlin.Unit
    fun toggleSwapN(toFull: kotlin.Boolean): kotlin.Unit
    fun updateFavIcon(): kotlin.Unit
    fun updateFavPanelButton(): kotlin.Unit
    fun updateFloatingPermanent(): kotlin.Unit
    fun updateInfoPanel(ch: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class PlaybackStartAdapter191Scope191(
    host: AndroidScreenHost191,
    private val provide_navigationState191: () -> com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191,
    private val provide_novaSession191: () -> com.rabie.tv2.playback.session.MainNovaSession191,
    private val provide_playbackResources191: () -> com.rabie.tv2.playback.session.MainPlaybackResources191,
    private val provide_playbackCommands191: () -> com.rabie.tv2.domain.playback.PlaybackCommandOwner191,
    private val provide_recoverySession191: () -> com.rabie.tv2.playback.session.MainRecoverySession191,
    private val provide_screenPreferences191: () -> com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_screenViews191: () -> com.rabie.tv2.presentation.screen.MainViewBindings191,
    private val provide_smartPlayback191: () -> com.rabie.tv2.domain.playback.SmartPlaybackState191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_xtreamSessionState191: () -> com.rabie.tv2.domain.sources.XtreamSessionState191,
    private val actions: PlaybackStartAdapter191Scope191Actions
) : AndroidBindingContext191(host) {
    internal val navigationState191: com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191 get() = provide_navigationState191()
    internal val novaSession191: com.rabie.tv2.playback.session.MainNovaSession191 get() = provide_novaSession191()
    internal val playbackResources191: com.rabie.tv2.playback.session.MainPlaybackResources191 get() = provide_playbackResources191()
    internal val playbackCommands191 get() = provide_playbackCommands191()
    internal val recoverySession191: com.rabie.tv2.playback.session.MainRecoverySession191 get() = provide_recoverySession191()
    internal val screenPreferences191: com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_screenPreferences191()
    internal val screenViews191: com.rabie.tv2.presentation.screen.MainViewBindings191 get() = provide_screenViews191()
    internal val smartPlayback191: com.rabie.tv2.domain.playback.SmartPlaybackState191 get() = provide_smartPlayback191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal val xtreamSessionState191: com.rabie.tv2.domain.sources.XtreamSessionState191 get() = provide_xtreamSessionState191()
    internal fun activeCast167(): com.google.android.gms.cast.framework.CastSession? = actions.activeCast167()
    internal fun alignPlaybackStartSurface191(doubleClick: kotlin.Boolean, player: androidx.media3.exoplayer.ExoPlayer?) = actions.alignPlaybackStartSurface191(doubleClick, player)
    internal fun bindPlaybackStartSurface191(doubleClick: kotlin.Boolean, player: androidx.media3.exoplayer.ExoPlayer?) = actions.bindPlaybackStartSurface191(doubleClick, player)
    internal fun addToWatchHistory(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = actions.addToWatchHistory(c = c)
    internal fun castCurrent(): kotlin.Unit = actions.castCurrent()
    internal fun fetchShortEpg(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = actions.fetchShortEpg(c = c)
    internal fun fetchTMDBInfo(ch: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = actions.fetchTMDBInfo(ch = ch)
    internal fun formatTime(ms: kotlin.Long): kotlin.String = actions.formatTime(ms = ms)
    internal fun freezeStart9(): kotlin.Unit = actions.freezeStart9()
    internal fun novaStopGuard9(): kotlin.Unit = actions.novaStopGuard9()
    internal fun posKey(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.String = actions.posKey(c = c)
    internal fun prepareSmart(url: kotlin.String, resumePos: kotlin.Long, autoPlay: kotlin.Boolean): kotlin.Unit = actions.prepareSmart(url = url, resumePos = resumePos, autoPlay = autoPlay)
    internal fun saveCurrentPlaybackTime(): kotlin.Unit = actions.saveCurrentPlaybackTime()
    internal fun showLoading(show: kotlin.Boolean): kotlin.Unit = actions.showLoading(show = show)
    internal fun showSmartHud(): kotlin.Unit = actions.showSmartHud()
    internal fun startHeartbeat(): kotlin.Unit = actions.startHeartbeat()
    internal fun toggleFull(full: kotlin.Boolean): kotlin.Unit = actions.toggleFull(full = full)
    internal fun toggleSwapN(toFull: kotlin.Boolean): kotlin.Unit = actions.toggleSwapN(toFull = toFull)
    internal fun updateFavIcon(): kotlin.Unit = actions.updateFavIcon()
    internal fun updateFavPanelButton(): kotlin.Unit = actions.updateFavPanelButton()
    internal fun updateFloatingPermanent(): kotlin.Unit = actions.updateFloatingPermanent()
    internal fun updateInfoPanel(ch: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = actions.updateInfoPanel(ch = ch)
}
