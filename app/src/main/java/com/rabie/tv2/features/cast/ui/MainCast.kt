package com.rabie.tv2.features.cast.ui

import com.rabie.tv2.features.cast.binding.MainCastScope191

import android.content.DialogInterface;
import android.net.Uri;
import android.os.*;
import android.os.Build;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.MediaInfo;
import com.google.android.gms.cast.MediaLoadOptions;
import com.google.android.gms.cast.MediaMetadata;
import com.google.android.gms.cast.framework.*;
import com.google.android.gms.common.images.WebImage;
import java.io.*;
import java.util.*;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.core.common.ui.PremiumDialogBuilder152
import com.rabie.tv2.domain.cast.CastSwitchPolicy191
import com.rabie.tv2.domain.cast.LiveCastSourcePolicy191
import com.rabie.tv2.features.cast.live.LiveCast142
import com.rabie.tv2.features.cast.service.CastProxyService143
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.domain.account.*
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.portal.PlaybackDestination
import com.rabie.tv2.core.common.ui.getT
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

// ═══════════════════════════════════════════════════════════════════
// MainCast.kt — Chromecast: الاتصال والتشغيل على الشاشة
// Screen operations are bound through MainCastScope191; notification targets stay in Cast services.
// ═══════════════════════════════════════════════════════════════════

/** SDK session is authoritative; cached Activity flags may lag after suspension/recreation. */
internal fun MainCastScope191.activeCast167(): CastSession? = try {
    castOwner191.active(this)
} catch (error: Exception) { null }

/** Confirms that the new item, not the previous channel, is reported by the receiver. */
internal fun MainCastScope191.observeCastSwitch167(request: Int, session: CastSession, expected: String) {
    val gate = CastSwitchPolicy191(request, expected, android.os.SystemClock.elapsedRealtime())
    val poll = object : Runnable {
        override fun run() {
            if (!sourceRequests191.generations.isProxyCastCurrent(request) || isFinishing || isDestroyed) return
            val current = activeCast167() ?: return
            if (current !== session) return
            val client = current.remoteMediaClient ?: return
            val observed = client.mediaInfo?.contentId ?: ""
            val state = gate.observe(request, observed, client.isPlaying, client.isPaused, android.os.SystemClock.elapsedRealtime())
            when (state) {
                CastSwitchPolicy191.Outcome.PLAYING -> {
                    getSharedPreferences("cast_proxy_diagnostics", android.content.Context.MODE_PRIVATE).edit().putString("last_switch", "NEW_CONTENT_PLAYING").apply()
                }
                CastSwitchPolicy191.Outcome.PAUSED -> {
                    getSharedPreferences("cast_proxy_diagnostics", android.content.Context.MODE_PRIVATE).edit().putString("last_switch", "NEW_CONTENT_PAUSED").apply()
                }
                CastSwitchPolicy191.Outcome.TIMED_OUT -> {
                    getSharedPreferences("cast_proxy_diagnostics", android.content.Context.MODE_PRIVATE).edit().putString("last_switch", "NEW_CONTENT_NOT_CONFIRMED_20S").apply()
                    PremiumDialogBuilder152(this@observeCastSwitch167)
                        .setTitle("لم يتأكد تبديل محتوى Cast")
                        .setMessage("قُبل طلب التحميل، لكن الجهاز لم يؤكد تشغيل العنصر الجديد خلال 20 ثانية. لم يفصل التطبيق جلسة Cast. التشخيص: NEW_CONTENT_NOT_CONFIRMED_20S")
                        .setPositiveButton("إغلاق", null).show()
                }
                CastSwitchPolicy191.Outcome.WAITING -> {
                    try { client.requestStatus() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
                    uiTasks191.handler.postDelayed(this, 1000L)
                }
                else -> {}
            }
        }
    }
    uiTasks191.handler.post(poll)
}

internal fun MainCastScope191.initCast() {
    try {
        castOwner191.initialize(this,
            connected = { onCastConnected() },
            ended = {
                sourceRequests191.generations.invalidateCast()
                CastProxyService143.stop(applicationContext)
                playbackResources191.exoPlayer?.play()
            })
    } catch (error: Exception) { addDebug("Cast init error: " + error.message) }
}

internal fun MainCastScope191.onCastConnected() {
if (playbackResources191.channelReady) {
PremiumDialogBuilder152(this).setTitle(      "📺 كروم كاست متصل"      ).setMessage(      "هل تريد بث "       + playbackResources191.currentCh.n +       " على التلفاز؟\n\n"       + ((if (castOwner191.session != null) castOwner191.session!!.getCastDevice()!!.getFriendlyName() else     ""    ))).setPositiveButton(      "📺 بث الآن"      , DialogInterface.OnClickListener { d,w ->  castCurrent() }).setNegativeButton(      "إلغاء"      , null).show();
} else {
Toast.makeText(this,       "📺 متصل: "       + ((if (castOwner191.session != null) castOwner191.session!!.getCastDevice()!!.getFriendlyName() else     "TV"    )), Toast.LENGTH_SHORT).show();
}
}

// دالة كروم كاست (النسخة الموحدة)
internal fun MainCastScope191.playOnCast(streamUrl: String, title: String, logo: String, isLive: Boolean, resolvedLive160: String = "", prepared187: Boolean = false) {
    val session = activeCast167()
    val client = session?.remoteMediaClient
    if (session == null || !session.isConnected || client == null) {
        Toast.makeText(this, "Chromecast غير متصل", Toast.LENGTH_SHORT).show(); return
    }
    if (!prepared187 && sourceRequests191.handoffKnown191(streamUrl, com.rabie.tv2.portal.PlaybackDestination.CAST)) return
    val request = sourceRequests191.generations.issueProxyCast()
    val playingUri143 = try { playbackResources191.exoPlayer?.currentMediaItem?.localConfiguration?.uri?.toString() ?: "" } catch (e: Exception) { "" }
    val legacySource143 = if (recoverySession191.rescuePlaybackKey135.isNotEmpty() && playingUri143 == recoverySession191.rescuePlaybackUrl135) playingUri143 else streamUrl
    val source143 = LiveCastSourcePolicy191.select(isLive, legacySource143, if (isLive && LiveCastSourcePolicy191.canHandoff(true, true, true, resolvedLive160)) resolvedLive160 else playingUri143)
    val headers = HashMap<String, String>()
    headers["User-Agent"] = "Mozilla/5.0"
    headers["Accept"] = "*/*"
    // Rescue streams must never inherit MAC credentials.
    val rescue = recoverySession191.rescuePlaybackUrl135 == source143 && recoverySession191.rescuePlaybackKey135.isNotEmpty()
    if (!rescue && isStalkerServer()) {
        headers["User-Agent"] = "Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/533.3 (KHTML, like Gecko) MAG200 stbapp ver: 2 rev: 250 Safari/533.3"
        headers["X-User-Agent"] = "Model: MAG250; Link: WiFi"
        if (stalkerSessionState.cookie.isNotEmpty()) headers["Cookie"] = stalkerSessionState.cookie
        if (stalkerSessionState.token.isNotEmpty()) headers["Authorization"] = "Bearer " + stalkerSessionState.token
    }
    if (!rescue) ultimate187Headers(source143)?.let { shared -> headers.clear(); headers.putAll(shared) }
    if (android.os.Build.VERSION.SDK_INT >= 33 && androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED)
        requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 9143)
    val resume = try { playbackResources191.exoPlayer?.currentPosition ?: 0L } catch (e: Exception) { 0L }
    freezeStop9(); novaStopGuard9(); stopHeartbeat()
    try { novaSession191.novaStartRun9?.let { uiTasks191.handler.removeCallbacks(it) }; novaSession191.takePendingPlayer()?.release(); novaSession191.cancelCrossSourceSearch191(); novaSession191.novaSeq9++ } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    // Release the upstream slot, not just the decoder: some providers allow only one connection.
    try { playbackResources191.exoPlayer?.stop() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    Toast.makeText(this, "جاري تجهيز بروكسي Chromecast...", Toast.LENGTH_SHORT).show()
    val entryFlags = android.app.PendingIntent.FLAG_UPDATE_CURRENT or
        (if (Build.VERSION.SDK_INT >= 23) android.app.PendingIntent.FLAG_IMMUTABLE else 0)
    val mainContentIntent = com.rabie.tv2.application.composition.main.MainActivityEntryPoint191.contentIntent(this, 6152, entryFlags)
    CastProxyService143.start(this, source143, isLive, title, headers, mainContentIntent) { local, error ->
        if (!sourceRequests191.generations.isProxyCastCurrent(request)) return@start
        if (local == null || !session.isConnected) {
            CastProxyService143.stop(applicationContext)
            if (!isFinishing && !isDestroyed) Toast.makeText(this, error ?: "انقطع اتصال Cast", Toast.LENGTH_LONG).show()
            return@start
        }
        val metadata = MediaMetadata(if (isLive) MediaMetadata.MEDIA_TYPE_TV_SHOW else MediaMetadata.MEDIA_TYPE_MOVIE)
        metadata.putString(MediaMetadata.KEY_TITLE, title)
        try { if (logo.isNotEmpty()) metadata.addImage(WebImage(Uri.parse(logo))) } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
        val type = if (isLive) "application/x-mpegURL" else if (source143.substringBefore('?').endsWith(".m3u8", true)) "application/x-mpegURL" else if (source143.substringBefore('?').endsWith(".mkv", true)) "video/x-matroska" else "video/mp4"
        val info = MediaInfo.Builder(local).setContentType(type).setStreamType(if (isLive) MediaInfo.STREAM_TYPE_LIVE else MediaInfo.STREAM_TYPE_BUFFERED).setMetadata(metadata).build()
        val options = MediaLoadOptions.Builder().setAutoplay(true).setPlayPosition(if (isLive) 0L else resume).build()
        client.load(info, options).setResultCallback { result ->
            if (!sourceRequests191.generations.isProxyCastCurrent(request)) return@setResultCallback
            if (result.status.isSuccess) {
                observeCastSwitch167(request, session, local)
            } else {
                CastProxyService143.stop(applicationContext)
                if (!isFinishing && !isDestroyed) Toast.makeText(this, "رفض Cast البث (" + result.status.statusCode + ")", Toast.LENGTH_LONG).show()
            }
        }
    }
}

internal fun MainCastScope191.playLiveCast142(original: String, title: String, logo: String) {
    val session = activeCast167()
    val client = session?.remoteMediaClient
    if (session == null || !session.isConnected || client == null) {
        Toast.makeText(this, "Chromecast غير متصل", Toast.LENGTH_SHORT).show(); return
    }
    val resolved = try { playbackResources191.exoPlayer?.currentMediaItem?.localConfiguration?.uri?.toString() ?: "" } catch (e: Exception) { "" }
    val actual = if (LiveCast142.sources(resolved).isNotEmpty()) resolved else original
    val sources = LiveCast142.sources(actual)
    if (sources.isEmpty()) { Toast.makeText(this, "شغّل القناة داخل التطبيق أولاً للحصول على رابط صالح", Toast.LENGTH_LONG).show(); return }
    val request = sourceRequests191.generations.issueLiveCast()
    fun send(index: Int) {
        if (!sourceRequests191.generations.isLiveCastCurrent(request) || !session.isConnected) return
        val source = sources[index]
        val metadata = MediaMetadata(MediaMetadata.MEDIA_TYPE_TV_SHOW)
        metadata.putString(MediaMetadata.KEY_TITLE, title)
        metadata.putString(MediaMetadata.KEY_SUBTITLE, "Live Stream")
        try { if (logo.isNotEmpty()) metadata.addImage(WebImage(Uri.parse(logo))) } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
        val info = MediaInfo.Builder(source.url).setContentType(source.mime).setStreamType(MediaInfo.STREAM_TYPE_LIVE).setMetadata(metadata).build()
        val options = MediaLoadOptions.Builder().setAutoplay(true).build()
        try {
            client.load(info, options).setResultCallback { result ->
                if (!sourceRequests191.generations.isLiveCastCurrent(request) || !session.isConnected) return@setResultCallback
                if (result.status.isSuccess) {
                    try { playbackResources191.exoPlayer?.pause() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
                    Toast.makeText(this, "تم قبول طلب البث المباشر من جهاز Cast", Toast.LENGTH_SHORT).show()
                } else if (index + 1 < sources.size) send(index + 1)
                else {
                    addDebug("Live Cast load failed: " + result.status.statusCode)
                    Toast.makeText(this, "تعذر تحميل البث المباشر على Cast (" + result.status.statusCode + ")", Toast.LENGTH_LONG).show()
                }
            }
        } catch (e: Exception) {
            if (index + 1 < sources.size) send(index + 1)
            else Toast.makeText(this, "فشل إرسال البث المباشر إلى Cast", Toast.LENGTH_LONG).show()
        }
    }
    send(0)
}

// إرسال القناة/العنصر الحالي
internal fun MainCastScope191.castCurrent() {
try {
if (!playbackResources191.channelReady) { Toast.makeText(this,       "اختر قناة أولاً"      , Toast.LENGTH_SHORT).show(); return; }
var url: String = playbackResources191.currentCh.u
if (url == null || url!!.isEmpty()) { Toast.makeText(this,       "❌ لا يوجد رابط بعد — شغّلها أولاً"      , Toast.LENGTH_SHORT).show(); return; }
playOnCast(url, playbackResources191.currentCh.n, playbackResources191.currentCh.l, getT(playbackResources191.currentCh).equals(      "live"      ));
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}

internal fun MainCastScope191.quickCastIfConnected() {
try {
if (activeCast167() != null && playbackResources191.channelReady) {
castCurrent();
}
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}
