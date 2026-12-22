package com.rabie.tv2.features.sources.binding

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.application.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.core.storage.ScreenPreferences191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.playback.PlaybackLinkCache191
import com.rabie.tv2.domain.playback.PlaybackCommandOwner191
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.domain.sources.StalkerSessionState191
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

/** Only actions required by MainStalker.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainStalkerScope191Actions {
    fun deferPortalPlayback(resume: () -> kotlin.Unit): kotlin.Boolean
    fun getCachedLink(key: kotlin.String): kotlin.String?
    fun playChannel(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit
    fun playNovaPlay(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int): kotlin.Unit
    fun playUltimateMovie187(channel: com.rabie.tv2.domain.model.ChannelRecord, position: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit
    fun posKey(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.String
    fun putCachedLink(key: kotlin.String, url: kotlin.String): kotlin.Unit
    fun reconnectStalkerIfNeeded(): kotlin.Unit
    fun reconnectStalkerIfNeeded(force: kotlin.Boolean): kotlin.Unit
    fun showLoading(show: kotlin.Boolean): kotlin.Unit
    fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean
    fun stalkerDataPort191(): com.rabie.tv2.features.sources.binding.StalkerSeriesWorkflowPort191
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainStalkerScope191(
    host: AndroidScreenHost191,
    private val provide_playbackLinkCache191: () -> com.rabie.tv2.domain.playback.PlaybackLinkCache191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_screenPreferences191: () -> com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_sourceRequests191: () -> com.rabie.tv2.features.sources.servers.SourceRequests191,
    private val provide_playbackCommands191: () -> com.rabie.tv2.domain.playback.PlaybackCommandOwner191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_stalkerSessionState: () -> com.rabie.tv2.domain.sources.StalkerSessionState191,
    private val actions: MainStalkerScope191Actions
) : AndroidBindingContext191(host) {
    internal val playbackLinkCache191: com.rabie.tv2.domain.playback.PlaybackLinkCache191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_playbackLinkCache191()
    internal val screenPreferences191: com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_screenPreferences191()
    internal val sourceRequests191: com.rabie.tv2.features.sources.servers.SourceRequests191 get() = provide_sourceRequests191()
    internal val playbackCommands191: com.rabie.tv2.domain.playback.PlaybackCommandOwner191 get() = provide_playbackCommands191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal val stalkerSessionState: com.rabie.tv2.domain.sources.StalkerSessionState191 get() = provide_stalkerSessionState()
    internal fun deferPortalPlayback(resume: () -> kotlin.Unit): kotlin.Boolean = actions.deferPortalPlayback(resume = resume)
    internal fun getCachedLink(key: kotlin.String): kotlin.String? = actions.getCachedLink(key = key)
    internal fun playChannel(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit = actions.playChannel(c = c, pos = pos, doubleClick = doubleClick)
    internal fun playNovaPlay(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int): kotlin.Unit = actions.playNovaPlay(c = c, pos = pos)
    internal fun playUltimateMovie187(channel: com.rabie.tv2.domain.model.ChannelRecord, position: kotlin.Int, doubleClick: kotlin.Boolean): kotlin.Unit = actions.playUltimateMovie187(channel = channel, position = position, doubleClick = doubleClick)
    internal fun posKey(c: com.rabie.tv2.domain.model.ChannelRecord): kotlin.String = actions.posKey(c = c)
    internal fun putCachedLink(key: kotlin.String, url: kotlin.String): kotlin.Unit = actions.putCachedLink(key = key, url = url)
    internal fun reconnectStalkerIfNeeded(): kotlin.Unit = actions.reconnectStalkerIfNeeded()
    internal fun reconnectStalkerIfNeeded(force: kotlin.Boolean): kotlin.Unit = actions.reconnectStalkerIfNeeded(force = force)
    internal fun showLoading(show: kotlin.Boolean): kotlin.Unit = actions.showLoading(show = show)
    internal fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = actions.sourceActivationLease(expectedServerId = expectedServerId)
    internal fun stalkerDataPort191(): com.rabie.tv2.features.sources.binding.StalkerSeriesWorkflowPort191 = actions.stalkerDataPort191()
}
