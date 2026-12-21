package com.rabie.tv2.features.player.player.MainPlayer

import android.content.DialogInterface;
import android.util.Base64;
import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.rabie.tv2.core.common.contracts.XtreamCallback191;
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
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
import java.io.*;
import java.util.*;
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.domain.playback.SmartQuality191
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.presentation.adapters.*
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

// ═══════════════════════════════════════════════════════════════════
// MainPlayer.kt — المشغل: ExoPlayer، التحضير، التحكم، نسبة العرض، السجل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.prepareSmart(url: String, resumePos: Long, autoPlay: Boolean = true) {
    if (recoverySession191.rescuePlaybackUrl135 == url && recoverySession191.rescuePlaybackKey135.isNotEmpty()) {
        try {
            val factory = androidx.media3.datasource.DefaultHttpDataSource.Factory()
                .setConnectTimeoutMs(12000).setReadTimeoutMs(15000).setAllowCrossProtocolRedirects(true)
                .setUserAgent("Mozilla/5.0")
            val source = androidx.media3.exoplayer.source.DefaultMediaSourceFactory(
                androidx.media3.datasource.DefaultDataSource.Factory(this, factory))
                .createMediaSource(buildMediaItem(url))
            playbackResources191.exoPlayer!!.setMediaSource(source); playbackResources191.exoPlayer!!.prepare(); if (autoPlay) playbackResources191.exoPlayer!!.play() else playbackResources191.exoPlayer!!.playWhenReady = false
        } catch (e: Exception) { addDebug("Rescue136: prepare failed " + e.javaClass.simpleName); handleLiveError136() }
        return
    }
    prepareSmartCore(url, resumePos, autoPlay)
}


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.prepareSmartCore(url: String, resumePos: Long, autoPlay: Boolean = true) {
    try { if (playbackResources191.channelReady) zapCardShow116(playbackResources191.currentCh.n ?: "", playbackResources191.currentCh.l ?: "") }
    catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    createMedia3Preparation191().prepare(playbackResources191.exoPlayer, url, resumePos, autoPlay)
}


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.swapStreamFmt(u: String): String { try { if (u == null) return u; var lo: String = u.toLowerCase(); if (!lo.contains("/live/")) return u; if (lo.contains(".m3u8")) { var k: Int = lo.indexOf(".m3u8"); return u.substring(0, k) + ".ts" + u.substring(k + 5) }; if (lo.contains(".ts")) { var k2: Int = lo.indexOf(".ts"); return u.substring(0, k2) + ".m3u8" + u.substring(k2 + 3) } } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; return u }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.applySmartQ() { try { var t = playbackResources191.smartTS ?: return; var w: Int = com.rabie.tv2.domain.playback.SmartQuality191.maxWidth(smartPlayback191.smartQLevel); var pb: androidx.media3.exoplayer.trackselection.DefaultTrackSelector.Parameters = t.getParameters().buildUpon().setMaxVideoSize(w, 10000).build(); t.setParameters(pb) } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.acquireSmartLocks() { try { var pm: android.os.PowerManager = getSystemService(android.content.Context.POWER_SERVICE) as android.os.PowerManager; if (playbackResources191.smartWake == null) playbackResources191.smartWake = pm.newWakeLock(android.os.PowerManager.PARTIAL_WAKE_LOCK, "Rabie:smart"); playbackResources191.smartWake!!.setReferenceCounted(false); playbackResources191.smartWake!!.acquire(4L * 3600000L); var wm: android.net.wifi.WifiManager = getApplicationContext().getSystemService(android.content.Context.WIFI_SERVICE) as android.net.wifi.WifiManager; if (playbackResources191.smartWifi == null) playbackResources191.smartWifi = wm.createWifiLock(android.net.wifi.WifiManager.WIFI_MODE_FULL_HIGH_PERF, "Rabie:wf"); playbackResources191.smartWifi!!.setReferenceCounted(false); playbackResources191.smartWifi!!.acquire() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.releaseSmartLocks() { try { if (playbackResources191.smartWake != null && playbackResources191.smartWake!!.isHeld) playbackResources191.smartWake!!.release() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; try { if (playbackResources191.smartWifi != null && playbackResources191.smartWifi!!.isHeld) playbackResources191.smartWifi!!.release() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainPlayerScope191.pictureFrozen135(): Boolean = freezeGuard191.pictureFrozen()
