package com.rabie.tv2.features.main.binding
import com.rabie.tv2.core.common.ui.tasks.MainUiTasks191
import com.rabie.tv2.playback.session.NovaSessionAccess191
import com.rabie.tv2.playback.session.RecoverySessionAccess191

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.playback.session.PlaybackResourcesAccess191
import com.rabie.tv2.application.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.features.sources.servers.MainFailover.*

/** Only actions required by MainLiveWatch191.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainLiveWatch191Scope191Actions {
    fun addDebug(msg: kotlin.String): kotlin.Unit
    fun liveKey136(): kotlin.String
    fun primaryLive151(): kotlin.Boolean
    fun reprepareCurrent(): kotlin.Unit
    fun showLoading(show: kotlin.Boolean): kotlin.Unit
    fun signalLive151(): kotlin.Unit
    fun signalLive151(started: kotlin.Long): kotlin.Unit
    fun tryBackupForCurrent(): kotlin.Boolean
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainLiveWatch191Scope191(
    host: AndroidScreenHost191,
    private val provide_novaSession191: () -> com.rabie.tv2.playback.session.NovaSessionAccess191,
    private val provide_playbackResources191: () -> com.rabie.tv2.playback.session.PlaybackResourcesAccess191,
    private val provide_recoverySession191: () -> com.rabie.tv2.playback.session.RecoverySessionAccess191,
    private val provide_uiTasks191: () -> com.rabie.tv2.core.common.ui.tasks.MainUiTasks191,
    private val actions: MainLiveWatch191Scope191Actions
) : AndroidBindingContext191(host) {
    internal val novaSession191: com.rabie.tv2.playback.session.NovaSessionAccess191 get() = provide_novaSession191()
    internal val playbackResources191: com.rabie.tv2.playback.session.PlaybackResourcesAccess191 get() = provide_playbackResources191()
    internal val recoverySession191: com.rabie.tv2.playback.session.RecoverySessionAccess191 get() = provide_recoverySession191()
    internal val uiTasks191: com.rabie.tv2.core.common.ui.tasks.MainUiTasks191 get() = provide_uiTasks191()
    internal fun addDebug(msg: kotlin.String): kotlin.Unit = actions.addDebug(msg = msg)
    internal fun liveKey136(): kotlin.String = actions.liveKey136()
    internal fun primaryLive151(): kotlin.Boolean = actions.primaryLive151()
    internal fun reprepareCurrent(): kotlin.Unit = actions.reprepareCurrent()
    internal fun showLoading(show: kotlin.Boolean): kotlin.Unit = actions.showLoading(show = show)
    internal fun signalLive151(): kotlin.Unit = actions.signalLive151()
    internal fun signalLive151(started: kotlin.Long): kotlin.Unit = actions.signalLive151(started = started)
    internal fun tryBackupForCurrent(): kotlin.Boolean = actions.tryBackupForCurrent()
}
