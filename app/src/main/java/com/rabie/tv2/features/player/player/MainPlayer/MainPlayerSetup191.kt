package com.rabie.tv2.features.player.player.MainPlayer

import android.content.DialogInterface;
import android.util.Base64;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.rabie.tv2.core.common.contracts.XtreamCallback191;
import org.json.JSONArray;
import com.rabie.tv2.R

import com.rabie.tv2.features.player.binding.MainPlayerScope191

import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.bumptech.glide.Glide;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import java.io.*;
import java.util.*;
import com.rabie.tv2.application.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.domain.sources.LiveErrorDispatch
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.features.sources.servers.MainFailover.*
import com.rabie.tv2.core.common.ui.getT
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

// ═══════════════════════════════════════════════════════════════════
// MainPlayer.kt — المشغل: ExoPlayer، التحضير، التحكم، نسبة العرض، السجل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.buildRtvPlayer9(): ExoPlayer? {
try {
if (true) return null // v124: الزاب معطّل نهائياً — مشغّل واحد (استقرار على الأجهزة الضعيفة)
if (playbackResources191.smartDsFactory == null || playbackResources191.streamHttpF == null) return null
var lcB2: DefaultLoadControl.Builder = DefaultLoadControl.Builder()
lcB2.setPrioritizeTimeOverSizeThresholds(true)
try { lcB2.setBufferDurationsMs(6000, 20000, 800, 2000).setBackBuffer(5000, true) } catch (eL12: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eL12) }
var tsB2: androidx.media3.exoplayer.trackselection.DefaultTrackSelector = androidx.media3.exoplayer.trackselection.DefaultTrackSelector(this)
var rfB2: DefaultRenderersFactory = DefaultRenderersFactory(this); rfB2.setEnableDecoderFallback(true)
var bmS2: androidx.media3.exoplayer.upstream.DefaultBandwidthMeter = androidx.media3.exoplayer.upstream.DefaultBandwidthMeter.Builder(this).setInitialBitrateEstimate(2000000).build()
var p2: ExoPlayer = ExoPlayer.Builder(this).setRenderersFactory(rfB2).setLoadControl(lcB2.build()).setTrackSelector(tsB2).setBandwidthMeter(bmS2).setSeekBackIncrementMs(10000).setSeekForwardIncrementMs(10000).setSeekParameters(androidx.media3.exoplayer.SeekParameters.CLOSEST_SYNC).setLivePlaybackSpeedControl(androidx.media3.exoplayer.DefaultLivePlaybackSpeedControl.Builder().setFallbackMinPlaybackSpeed(0.96f).setFallbackMaxPlaybackSpeed(1.04f).setTargetLiveOffsetIncrementOnRebufferMs(900L).build()).setWakeMode(androidx.media3.common.C.WAKE_MODE_NETWORK).setHandleAudioBecomingNoisy(true).setMediaSourceFactory(androidx.media3.exoplayer.source.DefaultMediaSourceFactory(androidx.media3.datasource.DefaultDataSource.Factory(this, playbackResources191.streamHttpF!!))).build()
try { p2.setAudioAttributes(androidx.media3.common.AudioAttributes.Builder().setUsage(androidx.media3.common.C.USAGE_MEDIA).setContentType(androidx.media3.common.C.AUDIO_CONTENT_TYPE_MOVIE).build(), true) } catch (eAA12: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eAA12) }
return p2
} catch (eB12: Exception) { return null }
}


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.initializePlayers() {
try {
var amL: android.app.ActivityManager = getSystemService(android.content.Context.ACTIVITY_SERVICE) as android.app.ActivityManager
var lowRam: Boolean = false
try { lowRam = amL.isLowRamDevice() || amL.getMemoryClass() <= 128 } catch (eA: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eA) }
try { if (lowRam) com.bumptech.glide.Glide.get(this).setMemoryCategory(com.bumptech.glide.MemoryCategory.LOW) } catch (eG126: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eG126) }
var lcB: DefaultLoadControl.Builder = DefaultLoadControl.Builder()
lcB.setPrioritizeTimeOverSizeThresholds(false)
lcB.setTargetBufferBytes(if (lowRam) 12 * 1024 * 1024 else 32 * 1024 * 1024)
if (lowRam) lcB.setBufferDurationsMs(3000, 15000, 800, 2000).setBackBuffer(0, true) else lcB.setBufferDurationsMs(30000, 120000, 2500, 3000).setBackBuffer(30000, true)
var bmS: androidx.media3.exoplayer.upstream.DefaultBandwidthMeter = androidx.media3.exoplayer.upstream.DefaultBandwidthMeter.Builder(this).setInitialBitrateEstimate(2000000).build()
playbackResources191.smartMeter = bmS
var hdF: androidx.media3.datasource.DefaultHttpDataSource.Factory = androidx.media3.datasource.DefaultHttpDataSource.Factory().setConnectTimeoutMs(12000).setReadTimeoutMs(12000).setAllowCrossProtocolRedirects(true).setUserAgent("Mozilla/5.0 (Linux; Android 9; PlayerX/1.0)")
playbackResources191.smartDsFactory = androidx.media3.datasource.DefaultDataSource.Factory(this, hdF)
var tsB: androidx.media3.exoplayer.trackselection.DefaultTrackSelector = androidx.media3.exoplayer.trackselection.DefaultTrackSelector(this)
if (lowRam) { var tpB: androidx.media3.exoplayer.trackselection.DefaultTrackSelector.Parameters = tsB.getParameters().buildUpon().setMaxVideoSize(1280, 720).build(); tsB.setParameters(tpB) }
playbackResources191.smartTS = tsB; smartPlayback191.smartQLevel = (if (smartPlayback191.userQ >= 0) smartPlayback191.userQ else (if (smartPlayback191.dataSaver) 3 else (if (lowRam) 1 else 0))); applySmartQ()
var rfB: DefaultRenderersFactory = DefaultRenderersFactory(this); rfB.setEnableDecoderFallback(true)
playbackResources191.streamHttpF = androidx.media3.datasource.DefaultHttpDataSource.Factory().setConnectTimeoutMs(12000).setReadTimeoutMs(20000).setAllowCrossProtocolRedirects(true)
playbackResources191.exoPlayer = ExoPlayer.Builder(this).setRenderersFactory(rfB).setLoadControl(lcB.build()).setTrackSelector(tsB).setBandwidthMeter(bmS).setSeekBackIncrementMs(10000).setSeekForwardIncrementMs(10000).setSeekParameters(androidx.media3.exoplayer.SeekParameters.CLOSEST_SYNC).setLivePlaybackSpeedControl(androidx.media3.exoplayer.DefaultLivePlaybackSpeedControl.Builder().setFallbackMinPlaybackSpeed(0.96f).setFallbackMaxPlaybackSpeed(1.04f).setTargetLiveOffsetIncrementOnRebufferMs(900L).build()).setWakeMode(androidx.media3.common.C.WAKE_MODE_NETWORK).setHandleAudioBecomingNoisy(true).setMediaSourceFactory(androidx.media3.exoplayer.source.DefaultMediaSourceFactory(androidx.media3.datasource.DefaultDataSource.Factory(this, playbackResources191.streamHttpF!!))).build();
try { playbackResources191.exoPlayer!!.setAudioAttributes(androidx.media3.common.AudioAttributes.Builder().setUsage(androidx.media3.common.C.USAGE_MEDIA).setContentType(androidx.media3.common.C.AUDIO_CONTENT_TYPE_MOVIE).build(), true) } catch (eAA: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eAA) }
playbackResources191.exoPlayer!!.setVideoFrameMetadataListener { _, _, _, _ -> recoverySession191.videoFrameAt135 = android.os.SystemClock.elapsedRealtime() }
playbackResources191.exoPlayer!!.addListener(object : Player.Listener {
 public override fun onPlaybackStateChanged(s: Int) {
var v: Int = (if ((s == Player.STATE_BUFFERING)) View.VISIBLE else View.GONE)
if (screenViews191.ready_ps) screenViews191.ps.setVisibility(v);
if (screenViews191.ready_pf) screenViews191.pf.setVisibility(v);
if (s == Player.STATE_READY) { try { applyResizeN() } catch (eRR: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eRR) }; try { if (novaSession191.novaOn9) { novaSession191.novaStarted9 = true; novaSession191.novaRefillN9 = 0; novaSession191.novaQuick9 = 0; novaSession191.novaJumpN9 = 0; novaSession191.novaRecoverBusy9 = false; novaSession191.novaRetryN9 = 0; novaSession191.novaPhase9 = "تعمل ✓"; novaSession191.novaLastErr9 = "" } } catch (eNRD: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eNRD) }; try { if (!novaSession191.novaOn9 && novaSession191.oldFailN9 > 0) { ; novaSession191.oldFailN9 = 0 } } catch (eNR3: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eNR3) }; recoverySession191.bufferingStartTime = 0; recoverySession191.stallCount = 0; smartPlayback191.refillN9 = 0; smartPlayback191.quick429 = 0; smartPlayback191.fmtSwapped9 = false; showLoading(false); try { zapCardHide116() } catch (eZC1: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eZC1) }; if (playbackResources191.pendingResumePos > 0 && playbackResources191.exoPlayer != null) { try { playbackResources191.exoPlayer!!.seekTo(playbackResources191.pendingResumePos); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; playbackResources191.pendingResumePos = 0; } }
}
 public override fun onIsPlayingChanged(p: Boolean) {if (screenViews191.ready_btnPP) screenViews191.btnPP.setImageResource((if (p) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play)); }
 public override fun onVideoSizeChanged(vS: androidx.media3.common.VideoSize) { try { applyResizeN() } catch (eVS9: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eVS9) } }
 public override fun onPlayerError(error: PlaybackException) {
if (com.rabie.tv2.domain.sources.LiveErrorDispatch.handle(
    novaSession191.novaOn9 && isStalkerServer() && playbackResources191.channelReady && getT(playbackResources191.currentCh) == "live",
    portal = { novaError9(error) }, primary = { handleLiveError136() }
)) return
try { zapCardHide116() } catch (eZC2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eZC2) }
try { novaSession191.oldLastErr9 = error.errorCodeName } catch (eOE9: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eOE9) }
addDebug(      "Exo Error: "       + error.message);
var httpC9: Int = -1
try { var nmE9: String = error.errorCodeName; var mkE9: String = (if (playbackResources191.channelReady) playbackResources191.currentCh.n else "");  } catch (eD9: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eD9) }
try { httpC9 = (error.cause as? androidx.media3.datasource.HttpDataSource.InvalidResponseCodeException)?.responseCode ?: -1 } catch (eHC: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eHC) }
if (httpC9 == 458 && isStalkerServer()) { try { Toast.makeText(this@initializePlayers, "🔑 انتهت جلسة البوابة — تجديد وإعادة...", Toast.LENGTH_SHORT).show() } catch (eT5: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eT5) }; uiTasks191.handler.postDelayed({ -> try { reconnectStalkerIfNeeded(); if (playbackResources191.channelReady) reprepareCurrent() } catch (eR5: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eR5) } }, 900); return }
if (httpC9 == 429) { if (smartPlayback191.quick429 < 2) { smartPlayback191.quick429++; var s429: Int = (if (smartPlayback191.quick429 == 1) 3 else 5); uiTasks191.handler.postDelayed({ -> try { if (playbackResources191.channelReady) reprepareCurrent() } catch (eR6: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eR6) } }, (s429 * 1000L)); return } else { smartPlayback191.quick429 = 0 } }
if (System.currentTimeMillis() < sourceRuntime191.failover.quietUntil) { smartPlayback191.errRetryCount = 0; uiTasks191.handler.postDelayed({ -> try { if (playbackResources191.exoPlayer != null && playbackResources191.channelReady) reprepareCurrent() } catch (eQ9: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eQ9) } }, 800); return }
if (isStalkerServer() && !smartPlayback191.fmtSwapped9 && playbackResources191.channelReady) { smartPlayback191.fmtSwapped9 = true; smartPlayback191.errRetryCount = 0; var swE9: String = swapStreamFmt(playbackResources191.currentCh.u); if (swE9 != null && !swE9.equals(playbackResources191.currentCh.u)) { try { playbackResources191.currentCh.u = swE9 } catch (eC9: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eC9) }; prepareSmart(swE9, 0); return } }
if (smartPlayback191.errRetryCount >= 1) { try { if (tryBackupForCurrent()) return } catch (eB21: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eB21) } }
if (smartPlayback191.errRetryCount >= 2) { failoverNext("خطأ تشغيل متكرر"); return; }
var attempt: Int = smartPlayback191.errRetryCount
smartPlayback191.errRetryCount++;
var bypassCache: Boolean = (attempt == 0 && playbackLinkCache191.linkCacheUsed && playbackLinkCache191.linkCacheOriginCh != null && playbackLinkCache191.linkCacheLastKey != null && playbackResources191.channelReady && playbackResources191.currentCh.u != null && playbackResources191.currentCh.u.equals(playbackLinkCache191.linkCacheUrl.get(playbackLinkCache191.linkCacheLastKey)))
if (bypassCache) { playbackLinkCache191.linkCacheUrl.remove(playbackLinkCache191.linkCacheLastKey); playbackLinkCache191.linkCacheTime.remove(playbackLinkCache191.linkCacheLastKey); playbackLinkCache191.linkCacheUsed = false; var ocE: Ch? = playbackLinkCache191.linkCacheOriginCh; val source191 = sourceActivationLease(sourceRuntime191.activeServerId); val selection191 = sourceRequests191.generations.getPortalPlayback(); uiTasks191.handler.postDelayed({ -> if (!source191() || !sourceRequests191.generations.isPortalPlaybackCurrent(selection191)) return@postDelayed; try { if (      "episode"      .equals(ocE!!.streamType)) playStalkerEpisode(ocE!!); else playStalkerMovie(ocE!!, -1, true); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }, 2000); }
else uiTasks191.handler.postDelayed({ ->
try { if (playbackResources191.channelReady && playbackResources191.exoPlayer != null) { showLoading(true); playbackResources191.exoPlayer!!.stop(); reprepareCurrent(); } } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
},(if (attempt == 0) 2000 else 5000));
}
});} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.prepareSmartOn(pl: ExoPlayer, url: String, resumePos: Long) {
    createMedia3Preparation191().prepare(pl, url, resumePos)
}

// ═══ نسبة العرض: fit=16:9 كامل الصورة (افتراضي) / zoom=تكبير ملء / fill=تمديد ═══

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.buildMediaItem(url: String): MediaItem = createMedia3Preparation191().buildMediaItem(url)
