package com.rabie.tv2.features.player.player.MainPlayer

import android.content.DialogInterface;
import android.util.Base64;
import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.rabie.tv2.core.common.contracts.XtreamCallback191;
import org.json.JSONArray;

import com.rabie.tv2.features.player.binding.MainPlayerScope191

import android.os.*;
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
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.core.settings.SettingsFeatureAccess191
import com.rabie.tv2.domain.playback.PlaybackResumePolicy191
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.presentation.adapters.*
import com.rabie.tv2.core.common.ui.getT
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

// ═══════════════════════════════════════════════════════════════════
// MainPlayer.kt — المشغل: ExoPlayer، التحضير، التحكم، نسبة العرض، السجل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.playSmart(ch: Ch, pos: Int, dbl: Boolean) { recoverySession191.liveErrors136.reset(); recoverySession191.rescuePlaybackUrl135 = ""; recoverySession191.rescuePlaybackKey135 = ""; try { if (isStalkerServer() && getT(ch).equals("live") && !"movie".equals(ch.streamType) && !"episode".equals(ch.streamType)) { playStalkerLive(ch, pos, dbl); return } } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } ; playChannel(ch, pos, dbl) }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.playChannel(c: Ch, pos: Int, doubleClick: Boolean) {
val selection191 = sourceRequests191.generations.issuePortalPlayback()
val source191 = sourceActivationLease(sourceRuntime191.activeServerId)
val current191 = { source191() && sourceRequests191.generations.isPortalPlaybackCurrent(selection191) }
acquireSmartLocks();
if (c == null || c.u == null || c.u.isEmpty()) { Toast.makeText(this,       "❌ لا يوجد رابط"      , Toast.LENGTH_SHORT).show(); return; }
if (navigationState191.isKidsMode && isAdultContent(c)) { Toast.makeText(this,       "🔒 محجوب في وضع الأطفال"      , Toast.LENGTH_SHORT).show(); return; }
val live = getT(c) == "live"
val saved = SettingsFeatureAccess191.readLong(screenPreferences191.settingsPref, "pos_" + posKey(c), 0L)
val duration = if (!live && saved > 10000 && playbackResources191.exoPlayer != null) playbackResources191.exoPlayer!!.duration else 0L
val resume = com.rabie.tv2.domain.playback.PlaybackResumePolicy191.offer(live, saved, duration)
if (resume != null) {
    showResumeDialog(c, resume,
        { if (current191()) actuallyPlayChannel(c, pos, doubleClick, 0) },
        { if (current191()) actuallyPlayChannel(c, pos, doubleClick, resume) })
    return
}

actuallyPlayChannel(c, pos, doubleClick, 0);
}


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.actuallyPlayChannel(c: Ch, pos: Int, doubleClick: Boolean, forcedPos: Long) {
    createPlaybackStart191().start(c, doubleClick, forcedPos)
}


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.reprepareCurrent() {
if (novaSession191.novaOn9 && novaLinkFlight9.pending(novaSession191.novaSeq9) && recoverySession191.rescuePlaybackUrl135.isEmpty()) return
 try { if (!playbackResources191.channelReady || playbackResources191.exoPlayer == null) return; if (recoverySession191.rescuePlaybackUrl135.isNotEmpty() && recoverySession191.rescuePlaybackKey135 == playbackResources191.currentCh.id + "|" + playbackResources191.currentCh.n) { prepareSmart(recoverySession191.rescuePlaybackUrl135, 0); return }; try { if (novaSession191.novaOn9) { playNovaPlay(playbackResources191.currentCh, 0); return } } catch (eRC9: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eRC9) }
if (isStalkerServer() && getT(playbackResources191.currentCh).equals("live") && !"movie".equals(playbackResources191.currentCh.streamType) && !"episode".equals(playbackResources191.currentCh.streamType)) { var pI: Int = 0; try { pI = catalogueScreenState.items.indexOf(playbackResources191.currentCh); if (pI < 0) pI = 0 } catch (eI9: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eI9) }; try { playStalkerLive(playbackResources191.currentCh, pI, true) } catch (eD99: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eD99) } } else prepareSmart(playbackResources191.currentCh.u, 0) } catch (eRP: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eRP) } }
