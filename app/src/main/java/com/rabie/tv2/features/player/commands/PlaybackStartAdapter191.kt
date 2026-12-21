package com.rabie.tv2.features.player.commands

import com.rabie.tv2.core.settings.SettingsFeatureAccess191
import android.view.View;
import com.rabie.tv2.R

import com.rabie.tv2.features.player.binding.PlaybackStartAdapter191Scope191

import com.bumptech.glide.Glide;
import com.rabie.tv2.domain.model.ChannelRecord;
import com.rabie.tv2.domain.playback.PlaybackStartCoordinator191;
import com.rabie.tv2.domain.playback.PlaybackEngine191;
import com.rabie.tv2.domain.playback.PlaybackCommandOwner191;
import com.rabie.tv2.features.cast.ui.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.features.favorites.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.features.sources.m3u.*
import com.rabie.tv2.core.common.ui.getT

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun PlaybackStartAdapter191Scope191.createPlaybackStart191(): PlaybackStartCoordinator191<ChannelRecord> {
    val screen = this
    val engine = PlaybackEngine191<ChannelRecord>(screen.playbackCommands191, object : PlaybackEngine191.Port<ChannelRecord> {
        override fun play() { screen.playbackResources191.exoPlayer!!.play() }
        override fun pause() { screen.playbackResources191.exoPlayer?.pause() }
        override fun stop() { screen.playbackResources191.exoPlayer?.stop() }
    })
    var commandTicket: PlaybackCommandOwner191.Ticket? = null
    return PlaybackStartCoordinator191(object : PlaybackStartCoordinator191.Port<ChannelRecord> {
        override fun assign(channel: ChannelRecord) { commandTicket = engine.select(channel.id); screen.playbackResources191.currentCh = channel; screen.navigationState191.sideExpandId = null; screen.playbackResources191.lastPlayedChannelId = channel.id }
        override fun resetNova() { with(screen) { novaSession191.novaOn9 = false; novaStopGuard9(); novaSession191.oldFailN9 = 0; novaSession191.oldReportShown9 = false; novaSession191.oldLastErr9 = "" } }
        override fun inspectOrigin(channel: ChannelRecord) {
            try { android.net.Uri.parse(channel.u).host } catch (e: Exception) { error(e) }
        }
        override fun loading() = screen.showLoading(true)
        override fun quieten() { with(screen) { sourceRuntime191.failover.quietUntil = System.currentTimeMillis() + 2500L; recoverySession191.stallCount = 0; recoverySession191.stallStage = 0; recoverySession191.bufferingStartTime = 0; smartPlayback191.smartLowStreak = 0 } }
        override fun freeze() = screen.freezeStart9()
        override fun deferFailover() { screen.sourceRuntime191.failover.earliestAt = System.currentTimeMillis() + 60000L }
        override fun savePrevious() = screen.saveCurrentPlaybackTime()
        override fun history(channel: ChannelRecord) = screen.addToWatchHistory(channel)
        override fun floating() = screen.updateFloatingPermanent()
        override fun info(channel: ChannelRecord) = screen.updateInfoPanel(channel)
        override fun logo(channel: ChannelRecord) { if (screen.screenViews191.ready_fullChLogo) Glide.with(screen).load(channel.l).placeholder(R.drawable.app_logo).error(R.drawable.app_logo).into(screen.screenViews191.fullChLogo) }
        override fun favoriteIcons() { screen.updateFavIcon(); screen.updateFavPanelButton() }
        override fun isLive(channel: ChannelRecord) = com.rabie.tv2.core.common.ui.getT(channel) == "live"
        override fun needsMetadata(channel: ChannelRecord) = channel.desc == null || channel.desc.isEmpty()
        override fun metadata(channel: ChannelRecord) = screen.fetchTMDBInfo(channel)
        override fun epgAvailable() = screen.xtreamSessionState191.xtreamHost.isNotEmpty()
        override fun epg(channel: ChannelRecord) = screen.fetchShortEpg(channel)
        override fun savedPosition(channel: ChannelRecord) = SettingsFeatureAccess191.readLong(screen.screenPreferences191.settingsPref, "pos_" + screen.posKey(channel), 0L)
        override fun resumeBadges(position: Long, live: Boolean) { with(screen) {
            if (screenViews191.ready_tResumeInfo) screenViews191.tResumeInfo.text = if (position > 10000 && !live) "▶ متابعة: " + formatTime(position) else ""
            if (screenViews191.ready_tFullResume) screenViews191.tFullResume.text = if (position > 10000 && !live) "▶ متابعة من " + formatTime(position) else ""
        } }
        override fun hasPlayer() = screen.playbackResources191.exoPlayer != null
        override fun alignSurface(doubleClick: Boolean) = screen.alignPlaybackStartSurface191(doubleClick, screen.playbackResources191.exoPlayer)
        override fun seekPolicy(live: Boolean) { screen.playbackResources191.exoPlayer!!.setSeekParameters(if (live) androidx.media3.exoplayer.SeekParameters.CLOSEST_SYNC else androidx.media3.exoplayer.SeekParameters.EXACT) }
        override fun prepare(channel: ChannelRecord, position: Long) { val ticket = commandTicket ?: return; engine.runIfCurrent(ticket) { screen.prepareSmart(channel.u, position, false) } }
        override fun bindSurface(doubleClick: Boolean) = screen.bindPlaybackStartSurface191(doubleClick, screen.playbackResources191.exoPlayer)
        override fun hasCast() = screen.activeCast167() != null
        override fun cast() { val ticket = commandTicket; if (ticket != null) engine.executePlay(ticket) { screen.castCurrent() } }
        override fun play() { val ticket = commandTicket; if (ticket != null) engine.executePlay(ticket) }
        override fun heartbeat() = screen.startHeartbeat()
        override fun hud() { if (screen.smartPlayback191.smartRadar) screen.showSmartHud() }
        override fun stayFull() = screen.playbackResources191.stayFull
        override fun fullscreen() = screen.toggleFull(true)
        override fun error(error: Exception) = com.rabie.tv2.core.common.diagnostics.Diag.swallowed(error)
    })
}
