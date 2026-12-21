package com.rabie.tv2.features.player.binding
import com.rabie.tv2.core.common.ui.tasks.MainUiTasks191
import com.rabie.tv2.playback.session.MainNovaSession191
import com.rabie.tv2.domain.playback.PlaybackCommandOwner191

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.playback.session.MainPlaybackResources191
import com.rabie.tv2.application.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.core.storage.ScreenPreferences191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.domain.sources.StalkerSessionState191
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.features.sources.servers.MainFailover.*
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

/** Only actions required by NovaRecoveryAdapter191.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface NovaRecoveryAdapter191Scope191Actions {
    fun cleanChName(raw: kotlin.String): kotlin.String
    fun handleLiveError136(): kotlin.Boolean
    fun isStalkerServer(): kotlin.Boolean
    fun novaBuildCross9(msg: kotlin.String): kotlin.Unit
    fun novaFetchLink9(c: com.rabie.tv2.domain.model.ChannelRecord, quiet: kotlin.Boolean): kotlin.Unit
    fun novaResolve9(): kotlin.Unit
    fun novaStart9(u: kotlin.String): kotlin.Unit
    fun pictureFrozen135(): kotlin.Boolean
    fun playNovaPlay(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int): kotlin.Unit
    fun primaryLive151(): kotlin.Boolean
    fun reconnectStalkerIfNeeded(): kotlin.Unit
    fun reconnectStalkerIfNeeded(force: kotlin.Boolean): kotlin.Unit
    fun recoverLive135(): kotlin.Boolean
    fun showLoading(show: kotlin.Boolean): kotlin.Unit
    fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean
    fun tryBackupForCurrent(): kotlin.Boolean
    fun zapCardHide116(): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class NovaRecoveryAdapter191Scope191(
    host: AndroidScreenHost191,
    private val provide_novaSession191: () -> com.rabie.tv2.playback.session.MainNovaSession191,
    private val provide_playbackCommands191: () -> PlaybackCommandOwner191,
    private val provide_playbackResources191: () -> com.rabie.tv2.playback.session.MainPlaybackResources191,
    private val provide_screenPreferences191: () -> com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_stalkerSessionState: () -> com.rabie.tv2.domain.sources.StalkerSessionState191,
    private val provide_uiTasks191: () -> com.rabie.tv2.core.common.ui.tasks.MainUiTasks191,
    private val actions: NovaRecoveryAdapter191Scope191Actions
) : AndroidBindingContext191(host) {
    internal val novaSession191: com.rabie.tv2.playback.session.MainNovaSession191 get() = provide_novaSession191()
    internal val playbackCommands191: PlaybackCommandOwner191 get() = provide_playbackCommands191()
    internal val playbackResources191: com.rabie.tv2.playback.session.MainPlaybackResources191 get() = provide_playbackResources191()
    internal val screenPreferences191: com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_screenPreferences191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal val stalkerSessionState: com.rabie.tv2.domain.sources.StalkerSessionState191 get() = provide_stalkerSessionState()
    internal val uiTasks191: com.rabie.tv2.core.common.ui.tasks.MainUiTasks191 get() = provide_uiTasks191()
    internal fun cleanChName(raw: kotlin.String): kotlin.String = actions.cleanChName(raw = raw)
    internal fun handleLiveError136(): kotlin.Boolean = actions.handleLiveError136()
    internal fun isStalkerServer(): kotlin.Boolean = actions.isStalkerServer()
    internal fun novaBuildCross9(msg: kotlin.String): kotlin.Unit = actions.novaBuildCross9(msg = msg)
    internal fun novaFetchLink9(c: com.rabie.tv2.domain.model.ChannelRecord, quiet: kotlin.Boolean): kotlin.Unit = actions.novaFetchLink9(c = c, quiet = quiet)
    internal fun novaResolve9(): kotlin.Unit = actions.novaResolve9()
    internal fun novaStart9(u: kotlin.String): kotlin.Unit = actions.novaStart9(u = u)
    internal fun pictureFrozen135(): kotlin.Boolean = actions.pictureFrozen135()
    internal fun playNovaPlay(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int): kotlin.Unit = actions.playNovaPlay(c = c, pos = pos)
    internal fun primaryLive151(): kotlin.Boolean = actions.primaryLive151()
    internal fun reconnectStalkerIfNeeded(): kotlin.Unit = actions.reconnectStalkerIfNeeded()
    internal fun reconnectStalkerIfNeeded(force: kotlin.Boolean): kotlin.Unit = actions.reconnectStalkerIfNeeded(force = force)
    internal fun recoverLive135(): kotlin.Boolean = actions.recoverLive135()
    internal fun showLoading(show: kotlin.Boolean): kotlin.Unit = actions.showLoading(show = show)
    internal fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = actions.sourceActivationLease(expectedServerId = expectedServerId)
    internal fun tryBackupForCurrent(): kotlin.Boolean = actions.tryBackupForCurrent()
    internal fun zapCardHide116(): kotlin.Unit = actions.zapCardHide116()
}
