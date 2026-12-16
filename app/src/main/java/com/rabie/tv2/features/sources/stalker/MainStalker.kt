package com.rabie.tv2.features.sources.stalker

import com.rabie.tv2.features.sources.binding.MainStalkerScope191

import android.net.Uri;
import android.os.*;
import android.util.Base64;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import java.io.*;
import java.util.*;
import org.json.JSONObject;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.ui.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.diagnostics.Diag
import com.rabie.tv2.domain.sources.StalkerPlaybackCommand
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.playback.player.*
import com.rabie.tv2.features.playback.player.MainPlayer.*
import com.rabie.tv2.presentation.adapters.*

// ═══════════════════════════════════════════════════════════════════
// MainStalker.kt — سيرفرات Stalker/MAC: الجلب والتشغيل والحلقات
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

// Responsibility group: MainStalker.kt — declarations moved verbatim; compatibility package retained.

internal fun MainStalkerScope191.playStalkerMovie(c: Ch, pos: Int, doubleClick: Boolean) =
    playUltimateMovie187(c, pos, doubleClick)

internal fun MainStalkerScope191.playStalkerEpisode(episode: Ch) { if (episode == null) return; if (episode.u != null && !episode.u.isEmpty() && !episode.u.equals(      "null"      ) && (episode.u.startsWith(      "http"      ) || episode.u.startsWith(      "rtmp"      ) || episode.u.startsWith(      "ffmpeg"      ) || episode.u.startsWith(      "mms"      ))) { playStalkerMovie(episode, 0, true); return; }; if (episode.movieId != null && !episode.movieId.isEmpty() && episode.seasonId != null && !episode.seasonId.isEmpty()) { loadAndPlayEpisode(episode, stalkerSessionState.token, stalkerSessionState.mac); return; }; playChannel(episode, 0, true); }

internal fun MainStalkerScope191.loadAndPlayEpisode(episodeCh: Ch, currentToken: String, macAddress: String) { val playbackTicket191 = playbackCommands191.beginSwitch(episodeCh.id); val selected = sourceRequests191.generations.issuePortalPlayback(); val source = sourceActivationLease(sourceRuntime191.activeServerId); val valid = { source() && sourceRequests191.generations.isPortalPlaybackCurrent(selected) && playbackCommands191.isCurrent(playbackTicket191) }; if (episodeCh == null) return; ; if (stalkerSessionState.basePath == null || stalkerSessionState.basePath.isEmpty()) { reconnectStalkerIfNeeded(); Toast.makeText(this,       "🔄 جاري تجديد الاتصال بالسيرفر... أعد المحاولة بعد لحظة"      , Toast.LENGTH_SHORT).show(); return; }; var seriesId: String = episodeCh.movieId; var seasonId: String = episodeCh.seasonId; var episodeNumber: String = episodeCh.streamId; if (!com.rabie.tv2.domain.sources.StalkerEpisodeLink191.hasIdentity(seriesId, episodeNumber)) { playChannel(episodeCh, 0, true); return; }; var lkE: String = com.rabie.tv2.domain.sources.StalkerEpisodeLink191.cacheKey(seriesId, seasonId, episodeNumber); var resE: Boolean = screenPreferences191.settingsPref.getLong(      "pos_"       + posKey(episodeCh), 0) ?: 0L > 10000; var cuE: String? = (if (resE) null else getCachedLink(lkE)); if (cuE != null) { playbackLinkCache191.linkCacheUsed = true; playbackLinkCache191.linkCacheLastKey = lkE; playbackLinkCache191.linkCacheOriginCh = episodeCh; var pcE: Ch = Ch(); pcE.n = episodeCh.n; pcE.u = cuE; pcE.cmd = cuE; pcE.g = episodeCh.g; pcE.l = episodeCh.l; pcE.id = episodeCh.id; pcE.pid = episodeCh.pid; pcE.isF = episodeCh.isF; pcE.streamType = episodeCh.streamType; pcE.streamId = episodeCh.streamId; pcE.movieId = episodeCh.movieId; pcE.seasonId = episodeCh.seasonId; pcE.desc = episodeCh.desc; pcE.rating = episodeCh.rating; pcE.year = episodeCh.year; pcE.order = episodeCh.order; playChannel(pcE, 0, true); return; }; playbackLinkCache191.linkCacheUsed = false; playbackLinkCache191.linkCacheLastKey = lkE; playbackLinkCache191.linkCacheOriginCh = episodeCh; showLoading(true); var base64Cmd: String? = null; try { var cleanSeriesId: String = com.rabie.tv2.domain.sources.StalkerEpisodeLink191.cleanSeriesId(seriesId); var cleanSeasonNumber: String = com.rabie.tv2.domain.sources.StalkerEpisodeLink191.cleanSeasonNumber(seasonId); var jsonCmd: JSONObject = JSONObject(); jsonCmd.put("series_id", com.rabie.tv2.domain.sources.StalkerEpisodeLink191.jsonNumberOrText(cleanSeriesId)); jsonCmd.put("season_num", com.rabie.tv2.domain.sources.StalkerEpisodeLink191.jsonNumberOrText(cleanSeasonNumber)); jsonCmd.put(      "type"      ,       "series"      ); base64Cmd = Base64.encodeToString(jsonCmd.toString().toByteArray(), Base64.NO_WRAP); } catch (e: Exception) { showLoading(false); playChannel(episodeCh, 0, true); return; }; var url: String = com.rabie.tv2.domain.sources.StalkerEpisodeLink191.createLinkUrl(stalkerSessionState.basePath, Uri.encode(base64Cmd), Uri.encode(episodeNumber)); var req: StringRequest = object : StringRequest(Request.Method.GET, url, Response.Listener<String> { response -> if (!valid()) return@Listener; showLoading(false); var playCmd: String? = extractUrlFromResponse(response); var extractedCmd: String? = playCmd; if (playCmd == null || playCmd!!.isEmpty()) playCmd =(if (episodeCh.cmd != null) episodeCh.cmd else episodeCh.u); if (extractedCmd != null && !extractedCmd!!.isEmpty()) putCachedLink(lkE, extractedCmd); if (playCmd == null || playCmd!!.isEmpty()) { playChannel(episodeCh, 0, true); return@Listener; }; var playCh: Ch = Ch(); playCh.n = episodeCh.n; playCh.u = playCmd; playCh.cmd = playCmd; playCh.g = episodeCh.g; playCh.l = episodeCh.l; playCh.id = episodeCh.id; playCh.pid = episodeCh.pid; playCh.isF = episodeCh.isF; playCh.streamType = episodeCh.streamType; playCh.movieId = episodeCh.movieId; playCh.seasonId = episodeCh.seasonId; playCh.streamId = episodeCh.streamId; playCh.desc = episodeCh.desc; playCh.rating = episodeCh.rating; playCh.year = episodeCh.year; playCh.order = episodeCh.order; playChannel(playCh, 0, true); }, Response.ErrorListener { error -> if (!valid()) return@ErrorListener; showLoading(false); playChannel(episodeCh, 0, true); }) {override fun getHeaders(): Map<String, String> { var headers: MutableMap<String, String> = HashMap(stalkerSessionState.headers); if (currentToken != null && !currentToken.isEmpty()) headers.put(      "Authorization"      ,       "Bearer "       + currentToken); if (stalkerSessionState.token != null && !stalkerSessionState.token.isEmpty()) headers.put(      "Authorization"      ,       "Bearer "       + stalkerSessionState.token); if (stalkerSessionState.cookie != null && !stalkerSessionState.cookie.isEmpty()) headers.put(      "Cookie"      , stalkerSessionState.cookie); headers.put(      "Referer"      , stalkerSessionState.basePath +       "/c/"      ); headers.put(      "X-User-Agent"      ,       "Model: MAG322; Link: Ethernet"      ); headers.put(      "User-Agent"      ,       "Mozilla/5.0 (QtEmbedded; Linux; C)"      ); headers.put(      "Accept"      ,       "*/*"      ); return headers; } }; req.setTag(sourceRequests191.requestTag); req.setRetryPolicy(DefaultRetryPolicy(300000, 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); if (!playbackCommands191.registerCancellation(playbackTicket191) { req.cancel() }) { req.cancel(); return }; sourceRequests191.requestQueue.add(req); }

internal fun MainStalkerScope191.playStalkerLive(c: Ch, pos: Int, doubleClick: Boolean) {
// Session renewal may finish after the user has switched or stopped playback.
val playbackTicket191 = playbackCommands191.beginSwitch(c.id)
val rawCommand = if (c.cmd.isNotBlank()) c.cmd else c.u
val direct = com.rabie.tv2.domain.sources.StalkerPlaybackCommand.direct(rawCommand)
if (direct != null) sourceRequests191.generations.issuePortalPlayback()
if (direct == null && deferPortalPlayback {
    if (playbackCommands191.isCurrent(playbackTicket191)) playStalkerLive(c, pos, doubleClick)
}) return;
// ═══ v102: كل قناة MAC حية تدخل محرك NovaPlay الحرفي — لا مسار قديم بعد اليوم ═══
try { playNovaPlay(c, pos) } catch (eNv: Exception) { try { playChannel(c, pos, doubleClick) } catch (eNv2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eNv2) } }
}
