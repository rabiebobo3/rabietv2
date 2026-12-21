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
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.playback.SmartPlaybackState191
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

/** Only actions required by NovaMedia3Adapter191.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface NovaMedia3Adapter191Scope191Actions {
    fun activeCast167(): com.google.android.gms.cast.framework.CastSession?
    fun applyBoxN(v: androidx.media3.ui.PlayerView, rm: kotlin.Int, ratio: kotlin.Float): kotlin.Unit
    fun applyResizeN(): kotlin.Unit
    fun aspectMode(): kotlin.Int
    fun castCurrent(): kotlin.Unit
    fun detachPlayerSurfaces191(): kotlin.Unit
    fun bindPlayerSurface191(player: androidx.media3.exoplayer.ExoPlayer?): kotlin.Unit
    fun handleLiveError136(): kotlin.Boolean
    fun isStalkerServer(): kotlin.Boolean
    fun moveSurfaceN(toFull: kotlin.Boolean): kotlin.Unit
    fun novaArmGuard9(): kotlin.Unit
    fun novaArmStartWatch9(): kotlin.Unit
    fun novaError9(error: androidx.media3.common.PlaybackException): kotlin.Unit
    fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean): kotlin.Unit
    fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean, resolvedLive160: kotlin.String): kotlin.Unit
    fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean, prepared187: kotlin.Boolean): kotlin.Unit
    fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean, resolvedLive160: kotlin.String, prepared187: kotlin.Boolean): kotlin.Unit
    fun prepareSmart(url: kotlin.String, resumePos: kotlin.Long): kotlin.Unit
    fun prepareSmartCore(url: kotlin.String, resumePos: kotlin.Long): kotlin.Unit
    fun showLoading(show: kotlin.Boolean): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class NovaMedia3Adapter191Scope191(
    host: AndroidScreenHost191,
    private val provide_novaSession191: () -> com.rabie.tv2.playback.session.MainNovaSession191,
    private val provide_playbackResources191: () -> com.rabie.tv2.playback.session.MainPlaybackResources191,
    private val provide_recoverySession191: () -> com.rabie.tv2.playback.session.MainRecoverySession191,
    private val provide_screenViews191: () -> com.rabie.tv2.presentation.screen.MainViewBindings191,
    private val provide_smartPlayback191: () -> com.rabie.tv2.domain.playback.SmartPlaybackState191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val actions: NovaMedia3Adapter191Scope191Actions
) : AndroidBindingContext191(host) {
    internal val novaSession191: com.rabie.tv2.playback.session.MainNovaSession191 get() = provide_novaSession191()
    internal val playbackResources191: com.rabie.tv2.playback.session.MainPlaybackResources191 get() = provide_playbackResources191()
    internal val recoverySession191: com.rabie.tv2.playback.session.MainRecoverySession191 get() = provide_recoverySession191()
    internal val screenViews191: com.rabie.tv2.presentation.screen.MainViewBindings191 get() = provide_screenViews191()
    internal val smartPlayback191: com.rabie.tv2.domain.playback.SmartPlaybackState191 get() = provide_smartPlayback191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal fun activeCast167(): com.google.android.gms.cast.framework.CastSession? = actions.activeCast167()
    internal fun applyBoxN(v: androidx.media3.ui.PlayerView, rm: kotlin.Int, ratio: kotlin.Float): kotlin.Unit = actions.applyBoxN(v = v, rm = rm, ratio = ratio)
    internal fun applyResizeN(): kotlin.Unit = actions.applyResizeN()
    internal fun aspectMode(): kotlin.Int = actions.aspectMode()
    internal fun castCurrent(): kotlin.Unit = actions.castCurrent()
    internal fun detachPlayerSurfaces191(): kotlin.Unit = actions.detachPlayerSurfaces191()
    internal fun bindPlayerSurface191(player: androidx.media3.exoplayer.ExoPlayer?): kotlin.Unit = actions.bindPlayerSurface191(player)
    internal fun handleLiveError136(): kotlin.Boolean = actions.handleLiveError136()
    internal fun isStalkerServer(): kotlin.Boolean = actions.isStalkerServer()
    internal fun moveSurfaceN(toFull: kotlin.Boolean): kotlin.Unit = actions.moveSurfaceN(toFull = toFull)
    internal fun novaArmGuard9(): kotlin.Unit = actions.novaArmGuard9()
    internal fun novaArmStartWatch9(): kotlin.Unit = actions.novaArmStartWatch9()
    internal fun novaError9(error: androidx.media3.common.PlaybackException): kotlin.Unit = actions.novaError9(error = error)
    internal fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean): kotlin.Unit = actions.playOnCast(streamUrl = streamUrl, title = title, logo = logo, isLive = isLive)
    internal fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean, resolvedLive160: kotlin.String): kotlin.Unit = actions.playOnCast(streamUrl = streamUrl, title = title, logo = logo, isLive = isLive, resolvedLive160 = resolvedLive160)
    internal fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean, prepared187: kotlin.Boolean): kotlin.Unit = actions.playOnCast(streamUrl = streamUrl, title = title, logo = logo, isLive = isLive, prepared187 = prepared187)
    internal fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean, resolvedLive160: kotlin.String, prepared187: kotlin.Boolean): kotlin.Unit = actions.playOnCast(streamUrl = streamUrl, title = title, logo = logo, isLive = isLive, resolvedLive160 = resolvedLive160, prepared187 = prepared187)
    internal fun prepareSmart(url: kotlin.String, resumePos: kotlin.Long): kotlin.Unit = actions.prepareSmart(url = url, resumePos = resumePos)
    internal fun prepareSmartCore(url: kotlin.String, resumePos: kotlin.Long): kotlin.Unit = actions.prepareSmartCore(url = url, resumePos = resumePos)
    internal fun showLoading(show: kotlin.Boolean): kotlin.Unit = actions.showLoading(show = show)
}
