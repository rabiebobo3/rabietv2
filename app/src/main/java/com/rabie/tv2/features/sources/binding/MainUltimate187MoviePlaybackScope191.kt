package com.rabie.tv2.features.sources.binding

import com.rabie.tv2.core.ui.AndroidBindingContext191
import com.rabie.tv2.core.ui.AndroidScreenHost191
import com.rabie.tv2.core.contracts.PortalScreenSnapshot191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.features.sources.stalker.Ultimate187Host
import com.rabie.tv2.application.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.playback.PlaybackLinkCache191
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.playback.player.MainPlayer.*
import com.rabie.tv2.portal.SessionKey

/** Only actions required by MainUltimate187MoviePlayback.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainUltimate187MoviePlaybackScope191Actions {
    fun createUltimate187Host191(): com.rabie.tv2.features.sources.stalker.Ultimate187Host
    fun deferPortalPlayback(resume: () -> kotlin.Unit): kotlin.Boolean
    fun playResolvedChannel(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean, selection: Int): kotlin.Unit
    fun showLoading(show: kotlin.Boolean): kotlin.Unit
    fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean
    fun ultimate187Key(): com.rabie.tv2.portal.SessionKey
    fun ultimate187Snapshot191(): com.rabie.tv2.core.contracts.PortalScreenSnapshot191
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainUltimate187MoviePlaybackScope191(
    host: AndroidScreenHost191,
    private val provide_playbackCommands191: () -> com.rabie.tv2.domain.playback.PlaybackCommandOwner191,
    private val provide_playbackLinkCache191: () -> com.rabie.tv2.domain.playback.PlaybackLinkCache191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_sourceRequests191: () -> com.rabie.tv2.features.sources.servers.SourceRequests191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val actions: MainUltimate187MoviePlaybackScope191Actions
) : AndroidBindingContext191(host) {
    internal val playbackCommands191 get() = provide_playbackCommands191()
    internal val playbackLinkCache191: com.rabie.tv2.domain.playback.PlaybackLinkCache191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_playbackLinkCache191()
    internal val sourceRequests191: com.rabie.tv2.features.sources.servers.SourceRequests191 get() = provide_sourceRequests191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal fun createUltimate187Host191(): com.rabie.tv2.features.sources.stalker.Ultimate187Host = actions.createUltimate187Host191()
    internal fun deferPortalPlayback(resume: () -> kotlin.Unit): kotlin.Boolean = actions.deferPortalPlayback(resume = resume)
    internal fun playResolvedChannel(c: com.rabie.tv2.domain.model.ChannelRecord, pos: kotlin.Int, doubleClick: kotlin.Boolean, selection: Int): kotlin.Unit = actions.playResolvedChannel(c, pos, doubleClick, selection)
    internal fun showLoading(show: kotlin.Boolean): kotlin.Unit = actions.showLoading(show = show)
    internal fun sourceActivationLease(expectedServerId: kotlin.String): () -> kotlin.Boolean = actions.sourceActivationLease(expectedServerId = expectedServerId)
    internal fun ultimate187Key(): com.rabie.tv2.portal.SessionKey = actions.ultimate187Key()
    internal fun ultimate187Snapshot191(): com.rabie.tv2.core.contracts.PortalScreenSnapshot191 = actions.ultimate187Snapshot191()
}
