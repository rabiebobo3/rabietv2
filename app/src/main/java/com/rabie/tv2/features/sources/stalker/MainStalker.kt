package com.rabie.tv2.features.sources.stalker

import com.rabie.tv2.features.sources.binding.MainStalkerScope191

import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import java.io.*;
import java.util.*;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.ui.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.domain.sources.StalkerPlaybackCommand
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.presentation.adapters.*
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

// ═══════════════════════════════════════════════════════════════════
// MainStalker.kt — سيرفرات Stalker/MAC: الجلب والتشغيل والحلقات
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

// Responsibility group: MainStalker.kt — declarations moved verbatim; compatibility package retained.

internal fun MainStalkerScope191.playStalkerMovie(c: Ch, pos: Int, doubleClick: Boolean) =
    playUltimateMovie187(c, pos, doubleClick)

internal fun MainStalkerScope191.playStalkerEpisode(episode: Ch) {
    when (com.rabie.tv2.domain.sources.StalkerEpisodePlaybackRoutePolicy191.route(episode)) {
        com.rabie.tv2.domain.sources.StalkerEpisodePlaybackRoutePolicy191.Route.IGNORE -> return
        com.rabie.tv2.domain.sources.StalkerEpisodePlaybackRoutePolicy191.Route.DIRECT_MOVIE -> playStalkerMovie(episode, 0, true)
        com.rabie.tv2.domain.sources.StalkerEpisodePlaybackRoutePolicy191.Route.LOAD_EPISODE ->
            loadAndPlayEpisode(episode, stalkerSessionState.token, stalkerSessionState.mac)
        com.rabie.tv2.domain.sources.StalkerEpisodePlaybackRoutePolicy191.Route.PLAY_CHANNEL -> playChannel(episode, 0, true)
    }
}

internal fun MainStalkerScope191.loadAndPlayEpisode(episodeCh: Ch, currentToken: String, macAddress: String) { val playbackTicket = playbackCommands191.beginSwitch(episodeCh.id ?: episodeCh.streamId ?: "stalker-episode"); val selected = sourceRequests191.generations.issuePortalPlayback(); val source = sourceActivationLease(sourceRuntime191.activeServerId); val valid = { playbackCommands191.isCurrent(playbackTicket) && source() && sourceRequests191.generations.isPortalPlaybackCurrent(selected) }; if (episodeCh == null) return; ; if (stalkerSessionState.basePath == null || stalkerSessionState.basePath.isEmpty()) { reconnectStalkerIfNeeded(); Toast.makeText(this,       "🔄 جاري تجديد الاتصال بالسيرفر... أعد المحاولة بعد لحظة"      , Toast.LENGTH_SHORT).show(); return; }; var seriesId: String = episodeCh.movieId; var seasonId: String = episodeCh.seasonId; var episodeNumber: String = episodeCh.streamId; if (seriesId.isEmpty() || episodeNumber.isEmpty()) { playChannel(episodeCh, 0, true); return; }; var lkE: String =  "e:"       + seriesId.trim() +       ":"       + ((if (seasonId == null)     ""     else seasonId.trim())) +       ":"       + episodeNumber.trim(); var resE: Boolean = com.rabie.tv2.core.settings.SettingsFeatureAccess191.readLong(screenPreferences191.settingsPref, "pos_" + posKey(episodeCh), 0L) > 10000; var cuE: String? = (if (resE) null else getCachedLink(lkE)); if (cuE != null) { playbackLinkCache191.linkCacheUsed = true; playbackLinkCache191.linkCacheLastKey = lkE; playbackLinkCache191.linkCacheOriginCh = episodeCh; var pcE: Ch = Ch(); pcE.n = episodeCh.n; pcE.u = cuE; pcE.cmd = cuE; pcE.g = episodeCh.g; pcE.l = episodeCh.l; pcE.id = episodeCh.id; pcE.pid = episodeCh.pid; pcE.isF = episodeCh.isF; pcE.streamType = episodeCh.streamType; pcE.streamId = episodeCh.streamId; pcE.movieId = episodeCh.movieId; pcE.seasonId = episodeCh.seasonId; pcE.desc = episodeCh.desc; pcE.rating = episodeCh.rating; pcE.year = episodeCh.year; pcE.order = episodeCh.order; playChannel(pcE, 0, true); return; }; playbackLinkCache191.linkCacheUsed = false; playbackLinkCache191.linkCacheLastKey = lkE; playbackLinkCache191.linkCacheOriginCh = episodeCh; showLoading(true); var base64Cmd: String? = null; try { val episodeIdentity191 = com.rabie.tv2.domain.sources.StalkerEpisodeIdentityPolicy191.parse(seriesId, seasonId); var cleanSeriesId: String = episodeIdentity191.seriesId; var cleanSeasonNumber: String = episodeIdentity191.seasonNumber; base64Cmd = stalkerDataPort191().encodeEpisodeCommand191(cleanSeriesId, cleanSeasonNumber); } catch (e: Exception) { showLoading(false); playChannel(episodeCh, 0, true); return; }; var url: String = stalkerSessionState.basePath +       "/server/load.php?action=create_link&type=vod&cmd="       + Uri.encode(base64Cmd) +       "&series="       + Uri.encode(episodeNumber) +       "&JsHttpRequest=1-xml"      ; var playbackCancellation: com.rabie.tv2.domain.playback.PlaybackCommandOwner191.CancellationRegistration? = null
    val requestCancelled = java.util.concurrent.atomic.AtomicBoolean(false)
    val requestHandle = java.util.concurrent.atomic.AtomicReference<com.rabie.tv2.domain.sources.RequestCancellation191?>(null)
    val transport = stalkerDataPort191().cancellableTransport(sourceRequests191.requestTag, 300000) {
        stalkerDataPort191().episodeLinkHeaders(
            stalkerSessionState.headers, currentToken, stalkerSessionState.token,
            stalkerSessionState.cookie, stalkerSessionState.basePath
        )
    }
    playbackCancellation = playbackCommands191.registerCancellationHandle(playbackTicket) {
        requestCancelled.set(true)
        requestHandle.get()?.cancel()
    }
    if (playbackCancellation == null) return
    val request = transport.getCancellable(url, { response ->
        playbackCancellation?.close(); playbackCancellation = null
        if (!valid()) return@getCancellable
        showLoading(false)
        var playCmd: String? = extractUrlFromResponse(response)
        val extractedCmd = playCmd
        if (playCmd == null || playCmd.isEmpty()) playCmd = episodeCh.cmd ?: episodeCh.u
        if (!extractedCmd.isNullOrEmpty()) putCachedLink(lkE, extractedCmd)
        if (playCmd.isNullOrEmpty()) { playChannel(episodeCh, 0, true); return@getCancellable }
        val playCh = Ch()
        playCh.n = episodeCh.n; playCh.u = playCmd; playCh.cmd = playCmd
        playCh.g = episodeCh.g; playCh.l = episodeCh.l; playCh.id = episodeCh.id
        playCh.pid = episodeCh.pid; playCh.isF = episodeCh.isF; playCh.streamType = episodeCh.streamType
        playCh.movieId = episodeCh.movieId; playCh.seasonId = episodeCh.seasonId; playCh.streamId = episodeCh.streamId
        playCh.desc = episodeCh.desc; playCh.rating = episodeCh.rating; playCh.year = episodeCh.year; playCh.order = episodeCh.order
        playChannel(playCh, 0, true)
    }, {
        playbackCancellation?.close(); playbackCancellation = null
        if (!valid()) return@getCancellable
        showLoading(false)
        playChannel(episodeCh, 0, true)
    })
    requestHandle.set(request)
    if (requestCancelled.get() || !valid()) request.cancel()
}

internal fun MainStalkerScope191.playStalkerLive(c: Ch, pos: Int, doubleClick: Boolean) {
val rawCommand = if (c.cmd.isNotBlank()) c.cmd else c.u
val direct = com.rabie.tv2.domain.sources.StalkerPlaybackCommand.direct(rawCommand)
if (direct != null) sourceRequests191.generations.issuePortalPlayback()
if (direct == null && deferPortalPlayback { playStalkerLive(c, pos, doubleClick) }) return;
// ═══ v102: كل قناة MAC حية تدخل محرك NovaPlay الحرفي — لا مسار قديم بعد اليوم ═══
try { playNovaPlay(c, pos) } catch (eNv: Exception) { try { playChannel(c, pos, doubleClick) } catch (eNv2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eNv2) } }
}
