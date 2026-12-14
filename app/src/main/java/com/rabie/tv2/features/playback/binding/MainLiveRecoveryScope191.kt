package com.rabie.tv2.features.playback.binding
import com.rabie.tv2.core.ui.tasks.MainUiTasks191
import com.rabie.tv2.features.playback.session.MainRecoverySession191

import com.rabie.tv2.core.ui.AndroidBindingContext191
import com.rabie.tv2.core.ui.AndroidScreenHost191
import com.rabie.tv2.features.cast.ui.CastSessionOwner191
import com.rabie.tv2.features.playback.session.MainPlaybackResources191
import com.rabie.tv2.application.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.playback.FreezeGuard191
import com.rabie.tv2.domain.playback.Heartbeat191
import com.rabie.tv2.domain.playback.HeartbeatTaskOwner191
import com.rabie.tv2.domain.playback.SmartPlaybackState191
import com.rabie.tv2.domain.screen.LiveWatch191
import com.rabie.tv2.domain.sources.ServerVerification191
import com.rabie.tv2.domain.sources.ServerReachabilityProbe191
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.playback.player.MainPlayer.*
import com.rabie.tv2.presentation.catalogue.ScreenNavigationState191

/** Only actions required by MainLiveRecovery.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainLiveRecoveryScope191Actions {
    fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean
    fun addDebug(msg: kotlin.String): kotlin.Unit
    fun failoverTo(idx: kotlin.Int, label: kotlin.String): kotlin.Unit
    fun loadData(): kotlin.Unit
    fun maybeShowFirebaseWelcome(): kotlin.Unit
    fun reprepareCurrent(): kotlin.Unit
    fun showLoading(show: kotlin.Boolean): kotlin.Unit
    fun tryBackupForCurrent(): kotlin.Boolean
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainLiveRecoveryScope191(
    host: AndroidScreenHost191,
    private val provide_castOwner191: () -> com.rabie.tv2.features.cast.ui.CastSessionOwner191,
    private val provide_freezeGuard191: () -> com.rabie.tv2.domain.playback.FreezeGuard191<androidx.media3.exoplayer.ExoPlayer>,
    private val provide_heartbeatCoordinator191: () -> com.rabie.tv2.domain.playback.Heartbeat191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_heartbeatTaskOwner191: () -> com.rabie.tv2.domain.playback.HeartbeatTaskOwner191,
    private val provide_navigationState191: () -> com.rabie.tv2.presentation.catalogue.ScreenNavigationState191,
    private val provide_playbackResources191: () -> com.rabie.tv2.features.playback.session.MainPlaybackResources191,
    private val provide_recoverySession191: () -> com.rabie.tv2.features.playback.session.MainRecoverySession191,
    private val provide_recoveryWatch191: () -> com.rabie.tv2.domain.screen.LiveWatch191,
    private val provide_serverVerification191: () -> com.rabie.tv2.domain.sources.ServerVerification191,
    private val provide_serverReachabilityProbe191: () -> com.rabie.tv2.domain.sources.ServerReachabilityProbe191,
    private val provide_smartPlayback191: () -> com.rabie.tv2.domain.playback.SmartPlaybackState191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_uiTasks191: () -> com.rabie.tv2.core.ui.tasks.MainUiTasks191,
    private val actions: MainLiveRecoveryScope191Actions
) : AndroidBindingContext191(host) {
    internal val castOwner191: com.rabie.tv2.features.cast.ui.CastSessionOwner191 get() = provide_castOwner191()
    internal val freezeGuard191: com.rabie.tv2.domain.playback.FreezeGuard191<androidx.media3.exoplayer.ExoPlayer> get() = provide_freezeGuard191()
    internal val heartbeatCoordinator191: com.rabie.tv2.domain.playback.Heartbeat191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_heartbeatCoordinator191()
    internal val heartbeatTaskOwner191: com.rabie.tv2.domain.playback.HeartbeatTaskOwner191 get() = provide_heartbeatTaskOwner191()
    internal val navigationState191: com.rabie.tv2.presentation.catalogue.ScreenNavigationState191 get() = provide_navigationState191()
    internal val playbackResources191: com.rabie.tv2.features.playback.session.MainPlaybackResources191 get() = provide_playbackResources191()
    internal val recoverySession191: com.rabie.tv2.features.playback.session.MainRecoverySession191 get() = provide_recoverySession191()
    internal val recoveryWatch191: com.rabie.tv2.domain.screen.LiveWatch191 get() = provide_recoveryWatch191()
    internal val serverVerification191: com.rabie.tv2.domain.sources.ServerVerification191 get() = provide_serverVerification191()
    internal val serverReachabilityProbe191: com.rabie.tv2.domain.sources.ServerReachabilityProbe191 get() = provide_serverReachabilityProbe191()
    internal val smartPlayback191: com.rabie.tv2.domain.playback.SmartPlaybackState191 get() = provide_smartPlayback191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal val uiTasks191: com.rabie.tv2.core.ui.tasks.MainUiTasks191 get() = provide_uiTasks191()
    internal fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = actions.sourceActivationLease(expectedServerId = expectedServerId)
    internal fun addDebug(msg: kotlin.String): kotlin.Unit = actions.addDebug(msg = msg)
    internal fun failoverTo(idx: kotlin.Int, label: kotlin.String): kotlin.Unit = actions.failoverTo(idx = idx, label = label)
    internal fun loadData(): kotlin.Unit = actions.loadData()
    internal fun maybeShowFirebaseWelcome(): kotlin.Unit = actions.maybeShowFirebaseWelcome()
    internal fun reprepareCurrent(): kotlin.Unit = actions.reprepareCurrent()
    internal fun showLoading(show: kotlin.Boolean): kotlin.Unit = actions.showLoading(show = show)
    internal fun tryBackupForCurrent(): kotlin.Boolean = actions.tryBackupForCurrent()
}
