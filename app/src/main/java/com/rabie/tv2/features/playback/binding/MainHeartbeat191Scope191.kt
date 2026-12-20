package com.rabie.tv2.features.playback.binding
import com.rabie.tv2.features.playback.session.MainNovaSession191
import com.rabie.tv2.features.playback.session.MainRecoverySession191

import com.rabie.tv2.core.ui.AndroidBindingContext191
import com.rabie.tv2.core.ui.AndroidScreenHost191
import com.rabie.tv2.features.playback.session.MainPlaybackResources191
import com.rabie.tv2.application.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.domain.catalogue.CatalogueRefreshState191
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.playback.HeartbeatTaskOwner191
import com.rabie.tv2.domain.playback.PlaybackLinkCache191
import com.rabie.tv2.domain.playback.SmartPlaybackState191
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.playback.player.MainPlayer.*
import com.rabie.tv2.features.playback.recovery.*
import com.rabie.tv2.features.sources.servers.MainFailover.*
import com.rabie.tv2.presentation.catalogue.ScreenNavigationState191

/** Only actions required by MainHeartbeat191.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainHeartbeat191Scope191Actions {
    fun addDebug(msg: kotlin.String): kotlin.Unit
    fun applySmartQ(): kotlin.Unit
    fun failoverNext(reason: kotlin.String): kotlin.Unit
    fun isStalkerServer(): kotlin.Boolean
    fun pictureFrozen135(): kotlin.Boolean
    fun playStalkerEpisode(episode: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit
    fun playStalkerMovie(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit
    fun primaryLive151(): kotlin.Boolean
    fun recoverLive135(): kotlin.Boolean
    fun reprepareCurrent(): kotlin.Unit
    fun showLoading(show: kotlin.Boolean): kotlin.Unit
    fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean
    fun startMirrorRace(): kotlin.Unit
    fun swapStreamFmt(u: kotlin.String): kotlin.String
    fun tryReturnToPrimary(): kotlin.Unit
    fun updateSmartHud(): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainHeartbeat191Scope191(
    host: AndroidScreenHost191,
    private val provide_catalogueRefreshState191: () -> com.rabie.tv2.domain.catalogue.CatalogueRefreshState191,
    private val provide_catalogueStore191: () -> com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_heartbeatTaskOwner191: () -> com.rabie.tv2.domain.playback.HeartbeatTaskOwner191,
    private val provide_navigationState191: () -> com.rabie.tv2.presentation.catalogue.ScreenNavigationState191,
    private val provide_novaSession191: () -> com.rabie.tv2.features.playback.session.MainNovaSession191,
    private val provide_playbackLinkCache191: () -> com.rabie.tv2.domain.playback.PlaybackLinkCache191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_playbackResources191: () -> com.rabie.tv2.features.playback.session.MainPlaybackResources191,
    private val provide_recoverySession191: () -> com.rabie.tv2.features.playback.session.MainRecoverySession191,
    private val provide_smartPlayback191: () -> com.rabie.tv2.domain.playback.SmartPlaybackState191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val actions: MainHeartbeat191Scope191Actions
) : AndroidBindingContext191(host) {
    internal val catalogueRefreshState191: com.rabie.tv2.domain.catalogue.CatalogueRefreshState191 get() = provide_catalogueRefreshState191()
    internal val catalogueStore191: com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueStore191()
    internal val heartbeatTaskOwner191: com.rabie.tv2.domain.playback.HeartbeatTaskOwner191 get() = provide_heartbeatTaskOwner191()
    internal val navigationState191: com.rabie.tv2.presentation.catalogue.ScreenNavigationState191 get() = provide_navigationState191()
    internal val novaSession191: com.rabie.tv2.features.playback.session.MainNovaSession191 get() = provide_novaSession191()
    internal val playbackLinkCache191: com.rabie.tv2.domain.playback.PlaybackLinkCache191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_playbackLinkCache191()
    internal val playbackResources191: com.rabie.tv2.features.playback.session.MainPlaybackResources191 get() = provide_playbackResources191()
    internal val recoverySession191: com.rabie.tv2.features.playback.session.MainRecoverySession191 get() = provide_recoverySession191()
    internal val smartPlayback191: com.rabie.tv2.domain.playback.SmartPlaybackState191 get() = provide_smartPlayback191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal fun addDebug(msg: kotlin.String): kotlin.Unit = actions.addDebug(msg = msg)
    internal fun applySmartQ(): kotlin.Unit = actions.applySmartQ()
    internal fun failoverNext(reason: kotlin.String): kotlin.Unit = actions.failoverNext(reason = reason)
    internal fun isStalkerServer(): kotlin.Boolean = actions.isStalkerServer()
    internal fun pictureFrozen135(): kotlin.Boolean = actions.pictureFrozen135()
    internal fun playStalkerEpisode(episode: com.rabie.tv2.domain.model.ChannelRecord): kotlin.Unit = actions.playStalkerEpisode(episode = episode)
    internal fun playStalkerMovie(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit = actions.playStalkerMovie(c = c, pos = pos, doubleClick = doubleClick)
    internal fun primaryLive151(): kotlin.Boolean = actions.primaryLive151()
    internal fun recoverLive135(): kotlin.Boolean = actions.recoverLive135()
    internal fun reprepareCurrent(): kotlin.Unit = actions.reprepareCurrent()
    internal fun showLoading(show: kotlin.Boolean): kotlin.Unit = actions.showLoading(show = show)
    internal fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = actions.sourceActivationLease(expectedServerId = expectedServerId)
    internal fun startMirrorRace(): kotlin.Unit = actions.startMirrorRace()
    internal fun swapStreamFmt(u: kotlin.String): kotlin.String = actions.swapStreamFmt(u = u)
    internal fun tryReturnToPrimary(): kotlin.Unit = actions.tryReturnToPrimary()
    internal fun updateSmartHud(): kotlin.Unit = actions.updateSmartHud()
}
