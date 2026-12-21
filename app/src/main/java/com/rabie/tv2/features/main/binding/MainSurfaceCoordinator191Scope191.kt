package com.rabie.tv2.features.main.binding
import com.rabie.tv2.core.common.ui.tasks.MainUiTasks191
import com.rabie.tv2.playback.session.RecoverySessionAccess191
import com.rabie.tv2.presentation.screen.MainViewBindings191

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.playback.session.PlaybackResourcesAccess191
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.playback.SmartPlaybackState191
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

/** Only actions required by MainSurfaceCoordinator191.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainSurfaceCoordinator191Scope191Actions {
    fun applyBoxN(v: androidx.media3.ui.PlayerView, rm: kotlin.Int, ratio: kotlin.Float): kotlin.Unit
    fun aspectMode(): kotlin.Int
    fun bridge9(toFull: kotlin.Boolean, why: kotlin.String): kotlin.Unit
    fun refreshFullSideList(): kotlin.Unit
    fun reprepareCurrent(): kotlin.Unit
    fun showOverlay(): kotlin.Unit
    fun startFloatingTextTimer(): kotlin.Unit
    fun startHeartbeat(): kotlin.Unit
    fun stopFloatingTextTimer(): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainSurfaceCoordinator191Scope191(
    host: AndroidScreenHost191,
    private val provide_catalogueScreenState: () -> com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_playbackResources191: () -> com.rabie.tv2.playback.session.PlaybackResourcesAccess191,
    private val provide_recoverySession191: () -> com.rabie.tv2.playback.session.RecoverySessionAccess191,
    private val provide_screenViews191: () -> com.rabie.tv2.presentation.screen.MainViewBindings191,
    private val provide_smartPlayback191: () -> com.rabie.tv2.domain.playback.SmartPlaybackState191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_uiTasks191: () -> com.rabie.tv2.core.common.ui.tasks.MainUiTasks191,
    private val actions: MainSurfaceCoordinator191Scope191Actions
) : AndroidBindingContext191(host) {
    internal val catalogueScreenState: com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueScreenState()
    internal val playbackResources191: com.rabie.tv2.playback.session.PlaybackResourcesAccess191 get() = provide_playbackResources191()
    internal val recoverySession191: com.rabie.tv2.playback.session.RecoverySessionAccess191 get() = provide_recoverySession191()
    internal val screenViews191: com.rabie.tv2.presentation.screen.MainViewBindings191 get() = provide_screenViews191()
    internal val smartPlayback191: com.rabie.tv2.domain.playback.SmartPlaybackState191 get() = provide_smartPlayback191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal val uiTasks191: com.rabie.tv2.core.common.ui.tasks.MainUiTasks191 get() = provide_uiTasks191()
    internal fun applyBoxN(v: androidx.media3.ui.PlayerView, rm: kotlin.Int, ratio: kotlin.Float): kotlin.Unit = actions.applyBoxN(v = v, rm = rm, ratio = ratio)
    internal fun aspectMode(): kotlin.Int = actions.aspectMode()
    internal fun bridge9(toFull: kotlin.Boolean, why: kotlin.String): kotlin.Unit = actions.bridge9(toFull = toFull, why = why)
    internal fun refreshFullSideList(): kotlin.Unit = actions.refreshFullSideList()
    internal fun reprepareCurrent(): kotlin.Unit = actions.reprepareCurrent()
    internal fun showOverlay(): kotlin.Unit = actions.showOverlay()
    internal fun startFloatingTextTimer(): kotlin.Unit = actions.startFloatingTextTimer()
    internal fun startHeartbeat(): kotlin.Unit = actions.startHeartbeat()
    internal fun stopFloatingTextTimer(): kotlin.Unit = actions.stopFloatingTextTimer()
}
