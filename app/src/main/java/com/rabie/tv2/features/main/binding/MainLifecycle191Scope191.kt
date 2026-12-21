package com.rabie.tv2.features.main.binding

import com.rabie.tv2.domain.playback.PlaybackCommandOwner191
import com.rabie.tv2.core.common.ui.tasks.MainUiTasks191
import com.rabie.tv2.playback.session.NovaSessionAccess191
import com.rabie.tv2.playback.session.RecoverySessionAccess191

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.features.cast.ui.CastSessionOwner191
import com.rabie.tv2.playback.session.PlaybackResourcesAccess191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.domain.playback.HeartbeatTaskOwner191
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

/** Only actions required by MainLifecycle191.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainLifecycle191Scope191Actions {
    fun cancelSourceRequests(): kotlin.Unit
    fun freezeStop9(): kotlin.Unit
    fun hideSystemUI(): kotlin.Unit
    fun invalidateSourceActivation(): kotlin.Unit
    fun novaStopGuard9(): kotlin.Unit
    fun releaseSmartLocks(): kotlin.Unit
    fun reprepareCurrent(): kotlin.Unit
    fun saveCurrentPlaybackTime(): kotlin.Unit
    fun stopFloatingTextTimer(): kotlin.Unit
    fun stopHeartbeat(): kotlin.Unit
    fun traceNavigation158(event: kotlin.String): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainLifecycle191Scope191(
    host: AndroidScreenHost191,
    private val provide_castOwner191: () -> com.rabie.tv2.features.cast.ui.CastSessionOwner191,
    private val provide_heartbeatTaskOwner191: () -> com.rabie.tv2.domain.playback.HeartbeatTaskOwner191,
    private val provide_novaSession191: () -> com.rabie.tv2.playback.session.NovaSessionAccess191,
    private val provide_playbackResources191: () -> com.rabie.tv2.playback.session.PlaybackResourcesAccess191,
    private val provide_playbackCommands191: () -> com.rabie.tv2.domain.playback.PlaybackCommandOwner191,
    private val provide_recoverySession191: () -> com.rabie.tv2.playback.session.RecoverySessionAccess191,
    private val provide_sourceRequests191: () -> com.rabie.tv2.features.sources.servers.SourceRequests191,
    private val provide_uiTasks191: () -> com.rabie.tv2.core.common.ui.tasks.MainUiTasks191,
    private val actions: MainLifecycle191Scope191Actions
) : AndroidBindingContext191(host) {
    internal val castOwner191: com.rabie.tv2.features.cast.ui.CastSessionOwner191 get() = provide_castOwner191()
    internal val heartbeatTaskOwner191: com.rabie.tv2.domain.playback.HeartbeatTaskOwner191 get() = provide_heartbeatTaskOwner191()
    internal val novaSession191: com.rabie.tv2.playback.session.NovaSessionAccess191 get() = provide_novaSession191()
    internal val playbackResources191: com.rabie.tv2.playback.session.PlaybackResourcesAccess191 get() = provide_playbackResources191()
    internal val playbackCommands191 get() = provide_playbackCommands191()
    internal val recoverySession191: com.rabie.tv2.playback.session.RecoverySessionAccess191 get() = provide_recoverySession191()
    internal val sourceRequests191: com.rabie.tv2.features.sources.servers.SourceRequests191 get() = provide_sourceRequests191()
    internal val uiTasks191: com.rabie.tv2.core.common.ui.tasks.MainUiTasks191 get() = provide_uiTasks191()
    internal fun cancelSourceRequests(): kotlin.Unit = actions.cancelSourceRequests()
    internal fun freezeStop9(): kotlin.Unit = actions.freezeStop9()
    internal fun hideSystemUI(): kotlin.Unit = actions.hideSystemUI()
    internal fun invalidateSourceActivation(): kotlin.Unit = actions.invalidateSourceActivation()
    internal fun novaStopGuard9(): kotlin.Unit = actions.novaStopGuard9()
    internal fun releaseSmartLocks(): kotlin.Unit = actions.releaseSmartLocks()
    internal fun reprepareCurrent(): kotlin.Unit = actions.reprepareCurrent()
    internal fun saveCurrentPlaybackTime(): kotlin.Unit = actions.saveCurrentPlaybackTime()
    internal fun stopFloatingTextTimer(): kotlin.Unit = actions.stopFloatingTextTimer()
    internal fun stopHeartbeat(): kotlin.Unit = actions.stopHeartbeat()
    internal fun traceNavigation158(event: kotlin.String): kotlin.Unit = actions.traceNavigation158(event = event)
}
