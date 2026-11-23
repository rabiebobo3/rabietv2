package com.rabie.tv2
import android.content.DialogInterface

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.*;
import android.os.Build;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.*;
import android.widget.*;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.google.android.gms.cast.MediaInfo;
import com.google.android.gms.cast.MediaLoadOptions;
import com.google.android.gms.cast.MediaMetadata;
import com.google.android.gms.cast.framework.*;
import com.google.android.gms.cast.framework.media.RemoteMediaClient;
import com.google.android.gms.common.images.WebImage;
import androidx.mediarouter.app.MediaRouteButton;
import org.json.JSONObject;
import org.json.JSONArray;
import org.json.JSONException;
import com.rabie.tv2.MainActivity.Ch
import com.rabie.tv2.MainActivity.Server
import com.rabie.tv2.MainActivity.XtreamCallback
import com.rabie.tv2.MainActivity.ServerItem
import com.rabie.tv2.MainActivity.RefreshView156
import com.rabie.tv2.MainActivity.FullSideAdapter
import com.rabie.tv2.MainActivity.GroupAdapter
import com.rabie.tv2.MainActivity.ItemAdapter
import com.rabie.tv2.MainActivity.ManageAdapter
import com.rabie.tv2.MainActivity.ServerAdapter

// ═══════════════════════════════════════════════════════════════════
// MainPlayer.kt — المشغل: ExoPlayer، التحضير، التحكم، نسبة العرض، السجل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainActivity.buildMediaItem(url: String): MediaItem {
if (url == null || url!!.trim()!!.isEmpty()) return MediaItem.fromUri(      ""      );
try {
var lower: String? = url!!.toLowerCase()
var mime: String? = null
if (lower!!.contains(      ".m3u8"      )) mime =       "application/x-mpegURL"      ;
else if (lower!!.contains(      ".mpd"      )) mime =       "application/dash+xml"      ;
else if (lower!!.contains(".ts") || lower!!.contains("extension=ts")) mime =       "video/mp2t"      ;
// For mp4/mkv/ts/rtmp/rtsp/mms let ExoPlayer auto-detect to avoid blocking
var builder: MediaItem.Builder = MediaItem.Builder().setUri(url)
if (mime != null) builder.setMimeType(mime);
return builder.build();
} catch (e: Exception) {
try { return MediaItem.fromUri(url); } catch (e: Exception) { return MediaItem.fromUri(      ""      ); }
}
}

internal fun MainActivity.prepareSmart(url: String, resumePos: Long) {
    if (rescuePlaybackUrl135 == url && rescuePlaybackKey135.isNotEmpty()) {
        try {
            val factory = androidx.media3.datasource.DefaultHttpDataSource.Factory()
                .setConnectTimeoutMs(12000).setReadTimeoutMs(15000).setAllowCrossProtocolRedirects(true)
                .setUserAgent("Mozilla/5.0")
            val source = androidx.media3.exoplayer.source.DefaultMediaSourceFactory(
                androidx.media3.datasource.DefaultDataSource.Factory(this, factory))
                .createMediaSource(buildMediaItem(url))
            exoPlayer!!.setMediaSource(source); exoPlayer!!.prepare(); exoPlayer!!.play()
        } catch (e: Exception) { addDebug("Rescue136: prepare failed " + e.javaClass.simpleName); handleLiveError136() }
        return
    }
    prepareSmartCore(url, resumePos)
}

internal fun MainActivity.prepareSmartCore(url: String, resumePos: Long) {
try { if (isInit_currentCh) zapCardShow116(currentCh.n ?: "", currentCh.l ?: "") } catch (eZC9: Exception) {}
try { var it0: MediaItem = buildMediaItem(url);
try {
if (isInit_currentCh && getT(currentCh).equals("live")) {
var lb9: androidx.media3.common.MediaItem.LiveConfiguration.Builder = androidx.media3.common.MediaItem.LiveConfiguration.Builder()
lb9.setTargetOffsetMs(12000L)
lb9.setMinOffsetMs(6000L)
lb9.setMaxOffsetMs(45000L)
lb9.setMinPlaybackSpeed(0.96f)
lb9.setMaxPlaybackSpeed(1.04f)
it0 = it0.buildUpon().setLiveConfiguration(lb9.build()).build()
}
} catch (eLVC: Exception) {}
try {
if (streamHttpF != null && isStalkerServer()) {
streamHttpF!!.setUserAgent("Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/534.12 (KHTML, like Gecko) Safari/534.12")
var hmap9: MutableMap<String, String> = java.util.HashMap()
hmap9.put("Accept", "*/*")
hmap9.put("Accept-Language", "ar,en;q=0.9")
hmap9.put("X-User-Agent", "Model: MAG250; Link: WiFi")
if (stalkerCookie != null && !stalkerCookie.isEmpty()) hmap9.put("Cookie", stalkerCookie)
if (stalkerBasePath != null && !stalkerBasePath.isEmpty()) hmap9.put("Referer", stalkerBasePath + "/")
if (stalkerToken != null && !stalkerToken.isEmpty()) hmap9.put("Authorization", "Bearer " + stalkerToken)
streamHttpF!!.setDefaultRequestProperties(hmap9)
}
} catch (eWI9: Exception) {}
var lo0: String = url.toLowerCase(); var stH: MutableMap<String, String> = java.util.HashMap()
if (isStalkerServer()) { try { stH.put("Accept", "*/*"); if (stalkerCookie != null && !stalkerCookie.isEmpty()) stH.put("Cookie", stalkerCookie); stH.put("X-User-Agent", "Model: MAG250; Link: WiFi"); if (stalkerToken != null && !stalkerToken.isEmpty()) stH.put("Authorization", "Bearer " + stalkerToken) } catch (eH9: Exception) {} }
var stF9: androidx.media3.datasource.DefaultHttpDataSource.Factory = androidx.media3.datasource.DefaultHttpDataSource.Factory().setConnectTimeoutMs(12000).setReadTimeoutMs(20000).setAllowCrossProtocolRedirects(true).setUserAgent("Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/533.3 (KHTML, like Gecko) MAG200 stbapp ver: 2 rev: 250 Safari/533.3")
try { if (isStalkerServer() && !stH.isEmpty()) stF9.setDefaultRequestProperties(stH) } catch (eH8: Exception) {}
var ds0: androidx.media3.datasource.DataSource.Factory = (if (isStalkerServer()) (androidx.media3.datasource.DefaultDataSource.Factory(this, stF9)) else (smartDsFactory ?: androidx.media3.datasource.DefaultDataSource.Factory(this))); if (lo0.contains(".m3u8")) { var hf: androidx.media3.exoplayer.hls.HlsMediaSource.Factory = androidx.media3.exoplayer.hls.HlsMediaSource.Factory(ds0); var ms: androidx.media3.exoplayer.source.MediaSource = hf.createMediaSource(it0); if (resumePos > 0) exoPlayer!!.setMediaSource(ms, resumePos) else exoPlayer!!.setMediaSource(ms) } else { if (resumePos > 0) exoPlayer!!.setMediaItem(it0, resumePos) else exoPlayer!!.setMediaItem(it0) }; exoPlayer!!.prepare(); exoPlayer!!.play() } catch (e: Exception) { try { if (resumePos > 0) exoPlayer!!.setMediaItem(buildMediaItem(url), resumePos) else exoPlayer!!.setMediaItem(buildMediaItem(url)); exoPlayer!!.prepare(); exoPlayer!!.play() } catch (e2: Exception) {} } }

internal fun MainActivity.swapStreamFmt(u: String): String { try { if (u == null) return u; var lo: String = u.toLowerCase(); if (!lo.contains("/live/")) return u; if (lo.contains(".m3u8")) { var k: Int = lo.indexOf(".m3u8"); return u.substring(0, k) + ".ts" + u.substring(k + 5) }; if (lo.contains(".ts")) { var k2: Int = lo.indexOf(".ts"); return u.substring(0, k2) + ".m3u8" + u.substring(k2 + 3) } } catch (e: Exception) {}; return u }

fun MainActivity.showSmartHud() {
try {
if (smartHud != null) { try { (smartHud!!.getParent() as android.view.ViewGroup).removeView(smartHud) } catch (eH0: Exception) {}; smartHud = null }
var rl: android.view.ViewGroup = findViewById(R.id.root_layout) ?: return
var dmH: android.util.DisplayMetrics = getResources().getDisplayMetrics()
var box: android.widget.LinearLayout = android.widget.LinearLayout(this); box.setOrientation(android.widget.LinearLayout.VERTICAL); box.setGravity(android.view.Gravity.START)
var bgH: android.graphics.drawable.GradientDrawable = android.graphics.drawable.GradientDrawable()
bgH.setColor(0xF20A1226.toInt()); bgH.setCornerRadius(18f * dmH.density); var goldH: Int = 0xFFE8D89A.toInt(); bgH.setStroke(1, goldH)
box.setBackgroundDrawable(bgH); var hp: Int = (11 * dmH.density).toInt(); box.setPadding((13 * dmH.density).toInt(), hp, (13 * dmH.density).toInt(), hp)
var ttl: android.widget.LinearLayout = android.widget.LinearLayout(this); ttl.setOrientation(android.widget.LinearLayout.HORIZONTAL); ttl.setGravity(android.view.Gravity.CENTER_VERTICAL)
var eye: TextView = TextView(this); eye.setText("🧠"); eye.setTextSize(11f); ttl.addView(eye)
var t1: TextView = TextView(this); t1.setText("  المشغل الذكي"); t1.setTextColor(goldH); t1.setTextSize(10.5f); t1.setTypeface(null, android.graphics.Typeface.BOLD); ttl.addView(t1)
box.addView(ttl)
// شريط الخزان الذهبية
var barBox: android.widget.LinearLayout = android.widget.LinearLayout(this); barBox.setOrientation(android.widget.LinearLayout.HORIZONTAL); var bbl: android.widget.LinearLayout.LayoutParams = android.widget.LinearLayout.LayoutParams((120 * dmH.density).toInt(), (4 * dmH.density).toInt()); bbl.topMargin = (6 * dmH.density).toInt(); barBox.setLayoutParams(bbl); barBox.setBackgroundDrawable(null)
var bar: View = View(this); var barL: android.widget.LinearLayout.LayoutParams = android.widget.LinearLayout.LayoutParams(0, android.widget.LinearLayout.LayoutParams.MATCH_PARENT); barL.weight = 1f; bar.setLayoutParams(barL)
var bgBar: android.graphics.drawable.GradientDrawable = android.graphics.drawable.GradientDrawable(); bgBar.setCornerRadius(2f * dmH.density); bgBar.setColor(0xFFE8D89A.toInt()); bar.setBackgroundDrawable(bgBar)
var barRest: View = View(this); var brl: android.widget.LinearLayout.LayoutParams = android.widget.LinearLayout.LayoutParams(0, android.widget.LinearLayout.LayoutParams.MATCH_PARENT); brl.weight = 2f; barRest.setLayoutParams(brl)
var bgRest: android.graphics.drawable.GradientDrawable = android.graphics.drawable.GradientDrawable(); bgRest.setCornerRadius(2f * dmH.density); bgRest.setColor(0x33E8D89A.toInt()); barRest.setBackgroundDrawable(bgRest)
barBox.addView(bar); barBox.addView(barRest); box.addView(barBox)
smartHudBar = bar
var t2: TextView = TextView(this); t2.setTextColor(0xFFDCE5F5.toInt()); t2.setTextSize(10f); var t2l: android.widget.LinearLayout.LayoutParams = android.widget.LinearLayout.LayoutParams(-2, -2); t2l.topMargin = (4 * dmH.density).toInt(); t2.setLayoutParams(t2l); box.addView(t2)
smartHudTv = t2; smartHud = box
var lpH: android.widget.RelativeLayout.LayoutParams = android.widget.RelativeLayout.LayoutParams(android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT, android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT)
lpH.addRule(android.widget.RelativeLayout.ALIGN_PARENT_BOTTOM); lpH.addRule(android.widget.RelativeLayout.ALIGN_PARENT_LEFT); lpH.leftMargin = (14 * dmH.density).toInt(); lpH.bottomMargin = (14 * dmH.density).toInt()
box.setLayoutParams(lpH)
rl.addView(box)
updateSmartHud()
handler.postDelayed({ -> try { if (smartHud != null) { (smartHud!!.getParent() as android.view.ViewGroup).removeView(smartHud); smartHud = null; smartHudTv = null; smartHudBar = null } } catch (eH: Exception) {} }, 5000)
} catch (e: Exception) {}
}

fun MainActivity.updateSmartHud() {
try { var hudT: TextView? = smartHudTv; if (hudT == null) return
var sec: Int = (smartBandwidthBps / 1000).toInt()
try { var barV: View? = smartHudBar; if (barV != null && barV.getLayoutParams() is android.widget.LinearLayout.LayoutParams) { var w: Float = (if (sec > 45) 1f else (sec / 45f)); (barV.getLayoutParams() as android.widget.LinearLayout.LayoutParams).weight = Math.max(0.06f, w); barV.requestLayout() } } catch (eB: Exception) {}
var st3: String = ""
if (failoverServers.size >= 2) { try { var ni: Int = (failoverIdx + 1) % failoverServers.size; st3 = "🛡️ " + sec + " ثانية حماية   •   بديل: " + failoverServers.get(ni).name } catch (eN: Exception) { st3 = "🛡️ " + sec + " ثانية حماية" } }
else st3 = "🛡️ " + sec + " ثانية حماية   •   سرفرك الوحيد يعمل"
hudT.setText(st3)
} catch (e: Exception) {}
}

internal fun MainActivity.pictureFrozen135(): Boolean {
    val player = exoPlayer ?: return false
    return player.isPlaying && player.videoSize.width > 0 && videoFrameAt135 > 0L &&
        android.os.SystemClock.elapsedRealtime() - videoFrameAt135 > 8000L
}

internal fun MainActivity.applySmartQ() { try { var t = smartTS ?: return; var caps: Array<Int> = arrayOf(1920, 1280, 854, 640); var w: Int = caps.get(smartQLevel); var pb: androidx.media3.exoplayer.trackselection.DefaultTrackSelector.Parameters = t.getParameters().buildUpon().setMaxVideoSize(w, 10000).build(); t.setParameters(pb) } catch (e: Exception) {} }

internal fun MainActivity.acquireSmartLocks() { try { var pm: android.os.PowerManager = getSystemService(android.content.Context.POWER_SERVICE) as android.os.PowerManager; if (smartWake == null) smartWake = pm.newWakeLock(android.os.PowerManager.PARTIAL_WAKE_LOCK, "Rabie:smart"); smartWake!!.setReferenceCounted(false); smartWake!!.acquire(4L * 3600000L); var wm: android.net.wifi.WifiManager = getApplicationContext().getSystemService(android.content.Context.WIFI_SERVICE) as android.net.wifi.WifiManager; if (smartWifi == null) smartWifi = wm.createWifiLock(android.net.wifi.WifiManager.WIFI_MODE_FULL_HIGH_PERF, "Rabie:wf"); smartWifi!!.setReferenceCounted(false); smartWifi!!.acquire() } catch (e: Exception) {} }

internal fun MainActivity.releaseSmartLocks() { try { if (smartWake != null && smartWake!!.isHeld) smartWake!!.release() } catch (e: Exception) {}; try { if (smartWifi != null && smartWifi!!.isHeld) smartWifi!!.release() } catch (e: Exception) {} }

internal fun MainActivity.buildRtvPlayer9(): ExoPlayer? {
try {
if (true) return null // v124: الزاب معطّل نهائياً — مشغّل واحد (استقرار على الأجهزة الضعيفة)
if (smartDsFactory == null || streamHttpF == null) return null
var lcB2: DefaultLoadControl.Builder = DefaultLoadControl.Builder()
lcB2.setPrioritizeTimeOverSizeThresholds(true)
try { lcB2.setBufferDurationsMs(6000, 20000, 800, 2000).setBackBuffer(5000, true) } catch (eL12: Exception) {}
var tsB2: androidx.media3.exoplayer.trackselection.DefaultTrackSelector = androidx.media3.exoplayer.trackselection.DefaultTrackSelector(this)
var rfB2: DefaultRenderersFactory = DefaultRenderersFactory(this); rfB2.setEnableDecoderFallback(true)
var bmS2: androidx.media3.exoplayer.upstream.DefaultBandwidthMeter = androidx.media3.exoplayer.upstream.DefaultBandwidthMeter.Builder(this).setInitialBitrateEstimate(2000000).build()
var p2: ExoPlayer = ExoPlayer.Builder(this).setRenderersFactory(rfB2).setLoadControl(lcB2.build()).setTrackSelector(tsB2).setBandwidthMeter(bmS2).setSeekBackIncrementMs(10000).setSeekForwardIncrementMs(10000).setSeekParameters(androidx.media3.exoplayer.SeekParameters.CLOSEST_SYNC).setLivePlaybackSpeedControl(androidx.media3.exoplayer.DefaultLivePlaybackSpeedControl.Builder().setFallbackMinPlaybackSpeed(0.96f).setFallbackMaxPlaybackSpeed(1.04f).setTargetLiveOffsetIncrementOnRebufferMs(900L).build()).setWakeMode(androidx.media3.common.C.WAKE_MODE_NETWORK).setHandleAudioBecomingNoisy(true).setMediaSourceFactory(androidx.media3.exoplayer.source.DefaultMediaSourceFactory(androidx.media3.datasource.DefaultDataSource.Factory(this, streamHttpF!!))).build()
try { p2.setAudioAttributes(androidx.media3.common.AudioAttributes.Builder().setUsage(androidx.media3.common.C.USAGE_MEDIA).setContentType(androidx.media3.common.C.AUDIO_CONTENT_TYPE_MOVIE).build(), true) } catch (eAA12: Exception) {}
return p2
} catch (eB12: Exception) { return null }
}

internal fun MainActivity.prepareSmartOn(pl: ExoPlayer, url: String, resumePos: Long) { try { var it0: MediaItem = buildMediaItem(url);
try {
if (isInit_currentCh && getT(currentCh).equals("live")) {
var lbP: androidx.media3.common.MediaItem.LiveConfiguration.Builder = androidx.media3.common.MediaItem.LiveConfiguration.Builder()
lbP.setTargetOffsetMs(12000L); lbP.setMinOffsetMs(6000L); lbP.setMaxOffsetMs(45000L); lbP.setMinPlaybackSpeed(0.96f); lbP.setMaxPlaybackSpeed(1.04f)
it0 = it0.buildUpon().setLiveConfiguration(lbP.build()).build()
}
} catch (eLVP: Exception) {}
try { if (streamHttpF != null && isStalkerServer()) { streamHttpF!!.setUserAgent("Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/534.12 (KHTML, like Gecko) Safari/534.12"); var hmapP: MutableMap<String, String> = java.util.HashMap(); hmapP.put("Accept", "*/*"); hmapP.put("Accept-Language", "ar,en;q=0.9"); hmapP.put("X-User-Agent", "Model: MAG250; Link: WiFi"); if (stalkerCookie != null && !stalkerCookie.isEmpty()) hmapP.put("Cookie", stalkerCookie); if (stalkerBasePath != null && !stalkerBasePath.isEmpty()) hmapP.put("Referer", stalkerBasePath + "/"); if (stalkerToken != null && !stalkerToken.isEmpty()) hmapP.put("Authorization", "Bearer " + stalkerToken); streamHttpF!!.setDefaultRequestProperties(hmapP) } } catch (eWIP: Exception) {}
var loP: String = url.toLowerCase(); var stHP: MutableMap<String, String> = java.util.HashMap()
if (isStalkerServer()) { try { stHP.put("Accept", "*/*"); if (stalkerCookie != null && !stalkerCookie.isEmpty()) stHP.put("Cookie", stalkerCookie); stHP.put("X-User-Agent", "Model: MAG250; Link: WiFi"); if (stalkerToken != null && !stalkerToken.isEmpty()) stHP.put("Authorization", "Bearer " + stalkerToken) } catch (eH9P: Exception) {} }
var stFP: androidx.media3.datasource.DefaultHttpDataSource.Factory = androidx.media3.datasource.DefaultHttpDataSource.Factory().setConnectTimeoutMs(12000).setReadTimeoutMs(20000).setAllowCrossProtocolRedirects(true).setUserAgent("Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/533.3 (KHTML, like Gecko) MAG200 stbapp ver: 2 rev: 250 Safari/533.3")
try { if (isStalkerServer() && !stHP.isEmpty()) stFP.setDefaultRequestProperties(stHP) } catch (eH8P: Exception) {}
var dsP: androidx.media3.datasource.DataSource.Factory = (if (isStalkerServer()) (androidx.media3.datasource.DefaultDataSource.Factory(this, stFP)) else (smartDsFactory ?: androidx.media3.datasource.DefaultDataSource.Factory(this))); if (loP.contains(".m3u8")) { var hfP: androidx.media3.exoplayer.hls.HlsMediaSource.Factory = androidx.media3.exoplayer.hls.HlsMediaSource.Factory(dsP); var msP: androidx.media3.exoplayer.source.MediaSource = hfP.createMediaSource(it0); if (resumePos > 0) pl.setMediaSource(msP, resumePos) else pl.setMediaSource(msP) } else { if (resumePos > 0) pl.setMediaItem(it0, resumePos) else pl.setMediaItem(it0) }; pl.prepare(); pl.play() } catch (e: Exception) { try { if (resumePos > 0) pl.setMediaItem(buildMediaItem(url), resumePos) else pl.setMediaItem(buildMediaItem(url)); pl.prepare(); pl.play() } catch (e2P: Exception) {} } }

// ═══ نسبة العرض: fit=16:9 كامل الصورة (افتراضي) / zoom=تكبير ملء / fill=تمديد ═══
internal fun MainActivity.aspectMode(): Int { var m: String = settingsPref.getString(      "aspect_mode"      ,       "fit"      ) ?:     "fit"    ; if (m.equals(      "zoom"      )) return androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM; if (m.equals(      "fill"      )) return androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL; return androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT; }

internal fun MainActivity.applyAspect() { try { if (isInit_smallPV) smallPV.setResizeMode(aspectMode()); } catch (e: Exception) {}; try { if (isInit_fullPV) fullPV.setResizeMode(aspectMode()); } catch (e2: Exception) {} }

internal fun MainActivity.cycleAspect() { try { var m: String = settingsPref.getString(      "aspect_mode"      ,       "fit"      ) ?:     "fit"    ; var n: String =       "fit"      ; var label: String =       "📺 16:9 — كامل الصورة (مع أشرطة إن لزم)"      ; if (m.equals(      "fit"      )) { n =       "zoom"      ; label =       "📺 تكبير — ملء الشاشة (قص أطراف بسيط)"      ; } else if (m.equals(      "zoom"      )) { n =       "fill"      ; label =       "📺 تمديد كامل"      ; }; settingsPref.edit().putString(      "aspect_mode"      , n).apply(); applyAspect(); try { var abT: android.widget.TextView = findViewById(R.id.btn_aspect); abT.setText((if (n.equals("zoom")) "⛶" else (if (n.equals("fill")) "▤" else "16:9"))); abT.setTextColor(0xFFE8D89A.toInt()) } catch (eAT: Exception) {}; Toast.makeText(this, label, Toast.LENGTH_SHORT).show(); } catch (e: Exception) {} }

internal fun MainActivity.initializePlayers() {
try {
var amL: android.app.ActivityManager = getSystemService(android.content.Context.ACTIVITY_SERVICE) as android.app.ActivityManager
var lowRam: Boolean = false
try { lowRam = amL.isLowRamDevice() || amL.getMemoryClass() <= 128 } catch (eA: Exception) {}
// v126: تقليم ذاكرة الصور — يمنع قتل النظام أثناء تحميل القوائم الطويلة
try { if (lowRam) com.bumptech.glide.Glide.get(this).setMemoryCategory(com.bumptech.glide.MemoryCategory.LOW) } catch (eG126: Exception) {}
var lcB: DefaultLoadControl.Builder = DefaultLoadControl.Builder()
lcB.setPrioritizeTimeOverSizeThresholds(false)
lcB.setTargetBufferBytes(if (lowRam) 12 * 1024 * 1024 else 32 * 1024 * 1024)
if (lowRam) lcB.setBufferDurationsMs(3000, 15000, 800, 2000).setBackBuffer(0, true) else lcB.setBufferDurationsMs(30000, 120000, 2500, 3000).setBackBuffer(30000, true)
var bmS: androidx.media3.exoplayer.upstream.DefaultBandwidthMeter = androidx.media3.exoplayer.upstream.DefaultBandwidthMeter.Builder(this).setInitialBitrateEstimate(2000000).build()
smartMeter = bmS
var hdF: androidx.media3.datasource.DefaultHttpDataSource.Factory = androidx.media3.datasource.DefaultHttpDataSource.Factory().setConnectTimeoutMs(12000).setReadTimeoutMs(12000).setAllowCrossProtocolRedirects(true).setUserAgent("Mozilla/5.0 (Linux; Android 9; PlayerX/1.0)")
smartDsFactory = androidx.media3.datasource.DefaultDataSource.Factory(this, hdF)
var tsB: androidx.media3.exoplayer.trackselection.DefaultTrackSelector = androidx.media3.exoplayer.trackselection.DefaultTrackSelector(this)
if (lowRam) { var tpB: androidx.media3.exoplayer.trackselection.DefaultTrackSelector.Parameters = tsB.getParameters().buildUpon().setMaxVideoSize(1280, 720).build(); tsB.setParameters(tpB) }
smartTS = tsB; smartQLevel = (if (userQ >= 0) userQ else (if (dataSaver) 3 else (if (lowRam) 1 else 0))); applySmartQ()
var rfB: DefaultRenderersFactory = DefaultRenderersFactory(this); rfB.setEnableDecoderFallback(true)
streamHttpF = androidx.media3.datasource.DefaultHttpDataSource.Factory().setConnectTimeoutMs(12000).setReadTimeoutMs(20000).setAllowCrossProtocolRedirects(true)
exoPlayer = ExoPlayer.Builder(this).setRenderersFactory(rfB).setLoadControl(lcB.build()).setTrackSelector(tsB).setBandwidthMeter(bmS).setSeekBackIncrementMs(10000).setSeekForwardIncrementMs(10000).setSeekParameters(androidx.media3.exoplayer.SeekParameters.CLOSEST_SYNC).setLivePlaybackSpeedControl(androidx.media3.exoplayer.DefaultLivePlaybackSpeedControl.Builder().setFallbackMinPlaybackSpeed(0.96f).setFallbackMaxPlaybackSpeed(1.04f).setTargetLiveOffsetIncrementOnRebufferMs(900L).build()).setWakeMode(androidx.media3.common.C.WAKE_MODE_NETWORK).setHandleAudioBecomingNoisy(true).setMediaSourceFactory(androidx.media3.exoplayer.source.DefaultMediaSourceFactory(androidx.media3.datasource.DefaultDataSource.Factory(this, streamHttpF!!))).build();
try { exoPlayer!!.setAudioAttributes(androidx.media3.common.AudioAttributes.Builder().setUsage(androidx.media3.common.C.USAGE_MEDIA).setContentType(androidx.media3.common.C.AUDIO_CONTENT_TYPE_MOVIE).build(), true) } catch (eAA: Exception) {}
exoPlayer!!.setVideoFrameMetadataListener { _, _, _, _ -> videoFrameAt135 = android.os.SystemClock.elapsedRealtime() }
exoPlayer!!.addListener(object : Player.Listener {
 public override fun onPlaybackStateChanged(s: Int) {
var v: Int = (if ((s == Player.STATE_BUFFERING)) View.VISIBLE else View.GONE)
if (isInit_ps) ps.setVisibility(v);
if (isInit_pf) pf.setVisibility(v);
if (s == Player.STATE_READY) { try { applyResizeN() } catch (eRR: Exception) {}; try { if (novaOn9) { novaStarted9 = true; novaRefillN9 = 0; novaQuick9 = 0; novaJumpN9 = 0; novaRecoverBusy9 = false; novaRetryN9 = 0; novaPhase9 = "تعمل ✓"; novaLastErr9 = "" } } catch (eNRD: Exception) {}; try { if (!novaOn9 && oldFailN9 > 0) { ; oldFailN9 = 0 } } catch (eNR3: Exception) {}; bufferingStartTime = 0; stallCount = 0; refillN9 = 0; quick429 = 0; fmtSwapped9 = false; showLoading(false); try { zapCardHide116() } catch (eZC1: Exception) {}; if (pendingResumePos > 0 && exoPlayer != null) { try { exoPlayer!!.seekTo(pendingResumePos); } catch (e: Exception) {}; pendingResumePos = 0; } }
}
 public override fun onIsPlayingChanged(p: Boolean) {if (isInit_btnPP) btnPP.setImageResource((if (p) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play)); }
 public override fun onVideoSizeChanged(vS: androidx.media3.common.VideoSize) { try { applyResizeN() } catch (eVS9: Exception) {} }
 public override fun onPlayerError(error: PlaybackException) {
if (handleLiveError136()) return

try { zapCardHide116() } catch (eZC2: Exception) {}
if (novaOn9 && isStalkerServer()) { try { novaError9(error) } catch (eNG9: Exception) {} ; return }
try { oldLastErr9 = error.errorCodeName } catch (eOE9: Exception) {}
addDebug(      "Exo Error: "       + error.message);
var httpC9: Int = -1
try { var nmE9: String = error.errorCodeName; var mkE9: String = (if (isInit_currentCh) currentCh.n else "");  } catch (eD9: Exception) {}
try { httpC9 = (error.cause as? androidx.media3.datasource.HttpDataSource.InvalidResponseCodeException)?.responseCode ?: -1 } catch (eHC: Exception) {}
if (httpC9 == 458 && isStalkerServer()) { try { Toast.makeText(this@initializePlayers, "🔑 انتهت جلسة البوابة — تجديد وإعادة...", Toast.LENGTH_SHORT).show() } catch (eT5: Exception) {}; handler.postDelayed({ -> try { reconnectStalkerIfNeeded(); if (isInit_currentCh) reprepareCurrent() } catch (eR5: Exception) {} }, 900); return }
if (httpC9 == 429) { if (quick429 < 2) { quick429++; var s429: Int = (if (quick429 == 1) 3 else 5); handler.postDelayed({ -> try { if (isInit_currentCh) reprepareCurrent() } catch (eR6: Exception) {} }, (s429 * 1000L)); return } else { quick429 = 0 } }
if (System.currentTimeMillis() < switchQuietUntil) { errRetryCount = 0; handler.postDelayed({ -> try { if (exoPlayer != null && isInit_currentCh) reprepareCurrent() } catch (eQ9: Exception) {} }, 800); return }
if (isStalkerServer() && !fmtSwapped9 && isInit_currentCh) { fmtSwapped9 = true; errRetryCount = 0; var swE9: String = swapStreamFmt(currentCh.u); if (swE9 != null && !swE9.equals(currentCh.u)) { try { currentCh.u = swE9 } catch (eC9: Exception) {}; prepareSmart(swE9, 0); return } }
if (errRetryCount >= 1) { try { if (tryBackupForCurrent()) return } catch (eB21: Exception) {} }
if (errRetryCount >= 2) { failoverNext("خطأ تشغيل متكرر"); return; }
var attempt: Int = errRetryCount
errRetryCount++;
var bypassCache: Boolean = (attempt == 0 && linkCacheUsed && linkCacheOriginCh != null && linkCacheLastKey != null && isInit_currentCh && currentCh.u != null && currentCh.u.equals(linkCacheUrl.get(linkCacheLastKey)))
if (bypassCache) { linkCacheUrl.remove(linkCacheLastKey); linkCacheTime.remove(linkCacheLastKey); linkCacheUsed = false; var ocE: Ch? = linkCacheOriginCh; handler.postDelayed({ ->  try { if (      "episode"      .equals(ocE!!.streamType)) playStalkerEpisode(ocE!!); else playStalkerMovie(ocE!!, -1, true); } catch (e: Exception) {} }, 2000); }
else handler.postDelayed({ ->
try { if (isInit_currentCh && exoPlayer != null) { showLoading(true); exoPlayer!!.stop(); reprepareCurrent(); } } catch (e: Exception) {}
},(if (attempt == 0) 2000 else 5000));
}
});
} catch (e: Exception) {}
}

internal fun MainActivity.getT(c: Ch): String { if (c == null) return       "live"      ; var g: String = (if (c.g != null) c.g.toLowerCase() else     ""    ); if (      "1"      .equals(c.isF)) return       "series"      ; if (g.contains(      "movie"      ) || g.contains(      "أفلام"      ) || g.contains(      "افلام"      )) return       "movie"      ; if (g.contains(      "series"      ) || g.contains(      "مسلسل"      ) || g.contains(      "حلقات"      ) || g.contains(      "المسلسلات"      ) || (c.pid != null && !c.pid.equals(      "root"      )) || (c.id != null && (c.id.contains(      "series"      ) || c.id.contains(      "season"      )))) return       "series"      ; return       "live"      ; }

internal fun MainActivity.fetchShortEpg(c: Ch) {
try {
if (c == null || c.streamId == null || c.streamId.isEmpty()) return;
if (epgNowCache.containsKey(c.id)) return;
var params: MutableMap<String, String> = HashMap()
params.put(      "stream_id"      , c.streamId);
fetchXtreamApi(      "get_short_epg"      , params, object : XtreamCallback {
 public override fun onSuccess(res: String?) {
try {
var arr = org.json.JSONArray(res)
var now: String =   ""  
var next =   ""  
if (arr!!.length() > 0) now = decB64(arr!!.getJSONObject(0).optString(      "title"      ,       ""      ));
if (arr!!.length() > 1) next = decB64(arr!!.getJSONObject(1).optString(      "title"      ,       ""      ));
if (!now.isEmpty()) {
epgNowCache.put(c.id, now);
var fNow: String = now
var fNext = next
runOnUiThread({ ->
try {
if (isInit_currentCh && c.id != null && c.id.equals(currentCh.id) && isInit_tDesc && currentMode.equals(      "live"      )) tDesc.setText(c.g +       " • "       + fNow);
Toast.makeText(this@fetchShortEpg,       "📺 الآن: "       + fNow + ((if (fNext.isEmpty())     ""     else     "\n⏭ التالي: "       + fNext)), Toast.LENGTH_LONG).show();
} catch (e: Exception) {}
});
}
} catch (e: Exception) {}
}
 public override fun onError(err: String?) {}
});
} catch (e: Exception) {}
}

internal fun MainActivity.decB64(s: String): String {
try {
if (s == null || s.isEmpty()) return       ""      ;
if (s.matches(Regex("[A-Za-z0-9+/=]+")) && s.length % 4 == 0 && s.length > 8) {
var b: ByteArray = android.util.Base64.decode(s, android.util.Base64.DEFAULT)
var d: String = String(b).trim()
return(if (d.isEmpty()) s else d);
}
} catch (e: Exception) {}
return s;
}

internal fun MainActivity.showResumeDialog(c: Ch, savedPos: Long, playFromStart: Runnable, playResume: Runnable) {
try {
var timeStr: String = formatTime(savedPos)
PremiumDialogBuilder152(this)
.setTitle(      "▶️ متابعة المشاهدة؟"      )
.setMessage(      "توقفت عند "       + timeStr +       "\n"       + c.n +       "\n\nهل تريد المتابعة؟"      )
.setPositiveButton(      "▶️ متابعة من "       + timeStr, DialogInterface.OnClickListener { d,w ->  playResume.run() })
.setNegativeButton(      "🔄 من البداية"      , DialogInterface.OnClickListener { d,w ->  playFromStart.run() })
.setNeutralButton(      "إلغاء"      , null)
.show();
} catch (e: Exception) { playResume.run(); }
}

internal fun MainActivity.reprepareCurrent() { try { if (!isInit_currentCh || exoPlayer == null) return; if (rescuePlaybackUrl135.isNotEmpty() && rescuePlaybackKey135 == currentCh.id + "|" + currentCh.n) { prepareSmart(rescuePlaybackUrl135, 0); return }; try { if (novaOn9) { playNovaPlay(currentCh, 0); return } } catch (eRC9: Exception) {}
if (isStalkerServer() && getT(currentCh).equals("live") && !"movie".equals(currentCh.streamType) && !"episode".equals(currentCh.streamType)) { var pI: Int = 0; try { pI = currentItems.indexOf(currentCh); if (pI < 0) pI = 0 } catch (eI9: Exception) {}; try { playStalkerLive(currentCh, pI, true) } catch (eD99: Exception) {} } else prepareSmart(currentCh.u, 0) } catch (eRP: Exception) {} }

fun MainActivity.playSmart(ch: Ch, pos: Int, dbl: Boolean) { liveErrors136.reset(); rescuePlaybackUrl135 = ""; rescuePlaybackKey135 = ""; try { if (!serverVerifiedOk && System.currentTimeMillis() - lastVerifyAt > 60000L) { try { startLiveVerify(false) } catch (eVG: Exception) {} } } catch (eG: Exception) {} ; try { if (isStalkerServer() && getT(ch).equals("live") && !"movie".equals(ch.streamType) && !"episode".equals(ch.streamType)) { playStalkerLive(ch, pos, dbl); return } } catch (e: Exception) {} ; playChannel(ch, pos, dbl) }

internal fun MainActivity.playChannel(c: Ch, pos: Int, doubleClick: Boolean) {acquireSmartLocks();
if (c == null || c.u == null || c.u.isEmpty()) { Toast.makeText(this,       "❌ لا يوجد رابط"      , Toast.LENGTH_SHORT).show(); return; }
if (isKidsMode && isAdultContent(c)) { Toast.makeText(this,       "🔒 محجوب في وضع الأطفال"      , Toast.LENGTH_SHORT).show(); return; }
// Check resume for VOD
var type: String = getT(c)
var isVod: Boolean = !type!!.equals(      "live"      )
var savedPos: Long = settingsPref.getLong(      "pos_"       + posKey(c), 0) ?: 0L
if (isVod && savedPos > 10000) {
var dur: Long = (if (exoPlayer != null) exoPlayer!!.getDuration() else 0)
// If saved pos is near end, ignore
if (dur > 0 && savedPos > dur - 15000) savedPos = 0;
if (savedPos > 10000) {
var finalSaved: Long = savedPos
showResumeDialog(c, savedPos, { ->  actuallyPlayChannel(c, pos, doubleClick, 0) }, { ->  actuallyPlayChannel(c, pos, doubleClick, finalSaved) });
return;
}
}
actuallyPlayChannel(c, pos, doubleClick, 0);
}

internal fun MainActivity.actuallyPlayChannel(c: Ch, pos: Int, doubleClick: Boolean, forcedPos: Long) {
try { novaOn9 = false; novaStopGuard9(); oldFailN9 = 0; oldReportShown9 = false; oldLastErr9 = "" } catch (eNV9: Exception) {}
try { var hO9: String = ""; try { var uo9: android.net.Uri = android.net.Uri.parse(c.u); hO9 = (if (uo9.host != null) uo9.host else "") ?: "" } catch (eH8: Exception) {}; if (hO9.isEmpty()) hO9 = "البوابة"; } catch (eTZ9: Exception) {}
try { showLoading(true); } catch (e: Exception) {}
try { switchQuietUntil = System.currentTimeMillis() + 2500L; stallCount = 0; stallStage = 0; bufferingStartTime = 0; smartLowStreak = 0 } catch (eQ8: Exception) {}
freezeStart9()
failoverEarliestAt = System.currentTimeMillis() + 60000L;
saveCurrentPlaybackTime();
currentCh = c;
sideExpandId = null;
lastPlayedChannelId = c.id;
addToWatchHistory(c);
updateFloatingPermanent();
updateInfoPanel(c);
if (isInit_fullChLogo) Glide.with(this).load(c.l).placeholder(R.drawable.app_logo).error(R.drawable.app_logo).into(fullChLogo);
updateFavIcon();
updateFavPanelButton();
if (!getT(c).equals(      "live"      ) && (c.desc == null || c.desc.isEmpty())) fetchTMDBInfo(c);
var isLive: Boolean = getT(c).equals(      "live"      )
if (isLive && !xtreamHost.isEmpty()) fetchShortEpg(c);
var resumeTime: Long = (if (forcedPos > 0) forcedPos else settingsPref.getLong(      "pos_"       + posKey(c), 0) ?: 0L)
// Update resume badge UI
if (isInit_tResumeInfo) { if (resumeTime > 10000 && isLive == false) tResumeInfo.setText(      "▶ متابعة: "       + formatTime(resumeTime)); else tResumeInfo.setText(      ""      ); }
if (isInit_tFullResume) { if (resumeTime > 10000 && !isLive) tFullResume.setText(      "▶ متابعة من "       + formatTime(resumeTime)); else tFullResume.setText(      ""      ); }
try {
if (exoPlayer != null) {
if (isInit_smallPV) smallPV.setVisibility(View.VISIBLE);
if (isInit_fullPV) fullPV.setVisibility(View.GONE);
if (fullCont.getVisibility() == View.VISIBLE || doubleClick) {
if (fullCont.getVisibility() == View.VISIBLE) { toggleSwapN(true) } else { try { if (isInit_smallPV && smallPV.getPlayer() !== exoPlayer) smallPV.setPlayer(exoPlayer) } catch (ePC1: Exception) {} }
} else {
toggleSwapN(false)
}
try { exoPlayer!!.setSeekParameters((if (isLive) androidx.media3.exoplayer.SeekParameters.CLOSEST_SYNC else androidx.media3.exoplayer.SeekParameters.EXACT)); } catch (e: Exception) {}
if (resumeTime > 0 && !isLive) prepareSmart(c.u, resumeTime); else prepareSmart(c.u, 0);
try { if (fullCont.getVisibility() == View.VISIBLE || doubleClick) fullPV.setPlayer(exoPlayer) else smallPV.setPlayer(exoPlayer) } catch (eRB: Exception) {}
if (isCasting && castSession != null && castSession!!.isConnected()) { castCurrent(); }
else { exoPlayer!!.play(); }
}
} catch (e: Exception) {}
startHeartbeat();
try { if (smartRadar) showSmartHud() } catch (eS: Exception) {}
if (doubleClick || !isLive || stayFull) toggleFull(true);
}

internal fun MainActivity.showOverlay() { if (!isInit_overlay) return; overlay.setVisibility(View.VISIBLE); var isLive: Boolean = isInit_currentCh && getT(currentCh).equals(      "live"      ); var vis: Int = (if (isLive) View.GONE else View.VISIBLE); if (isInit_vodControls) vodControls.setVisibility(vis); if (isInit_seekBar) seekBar.setVisibility(vis); var btnRew: View = findViewById(R.id.btn_rew); if (btnRew != null) btnRew.setVisibility(vis); var btnFfwd: View = findViewById(R.id.btn_ffwd); if (btnFfwd != null) btnFfwd.setVisibility(vis); var btnPrev: View = findViewById(R.id.btn_prev_item); if (btnPrev != null) btnPrev.setVisibility(vis); var btnNext: View = findViewById(R.id.btn_next_item); if (btnNext != null) btnNext.setVisibility(vis); if (isInit_tTime) tTime.setVisibility(vis); handler.removeCallbacks(hideOverlayRunnable); handler.postDelayed(hideOverlayRunnable, 6000); }

internal fun MainActivity.togglePlay() { if(primaryLive151())liveUserPaused151=exoPlayer?.isPlaying==true;try { if (exoPlayer != null) { if (exoPlayer!!.isPlaying()) exoPlayer!!.pause(); else exoPlayer!!.play(); } } catch (e: Exception) {} }

internal fun MainActivity.seek(ms: Long) { if (isInit_currentCh && getT(currentCh).equals(      "live"      )) return; try { if (exoPlayer != null) { var cur: Long = exoPlayer!!.getCurrentPosition(); var dur: Long = exoPlayer!!.getDuration(); var target: Long = cur + ms; if (target < 0) target = 0; if (dur > 0 && target > dur) target = dur - 1000; exoPlayer!!.seekTo(target); } } catch (e: Exception) {} }

internal fun MainActivity.updateProgress() { var dur: Long = 0; var pos: Long = 0; try { if (exoPlayer != null) { dur = exoPlayer!!.getDuration(); pos = exoPlayer!!.getCurrentPosition(); }; if (dur > 0 && isInit_currentCh && !getT(currentCh).equals(      "live"      )) { if (isInit_seekBar) { seekBar.setMax(dur.toInt()); seekBar.setProgress(pos.toInt()); }; if (isInit_tTime) tTime.setText(formatTime(pos) +       " / "       + formatTime(dur)); } } catch (e: Exception) {}; handler.postDelayed(Runnable { updateProgress() }, 1000); }

internal fun MainActivity.formatTime(ms: Long): String { var s: Long = (ms / 1000) % 60; var m: Long = (ms / 60000) % 60; var h: Long = (ms / 3600000); var loc: java.util.Locale = java.util.Locale.US; return(if (h > 0) String.format(loc,       "%02d:%02d:%02d"      , h, m, s) else String.format(loc,       "%02d:%02d"      , m, s)); }

internal fun MainActivity.playNext() { var i: Int = currentItems.indexOf(currentCh); if (i != -1 && i < currentItems.size - 1) playChannel(currentItems.get(i + 1), i + 1, true); }

internal fun MainActivity.playPrev() { var i: Int = currentItems.indexOf(currentCh); if (i > 0) playChannel(currentItems.get(i - 1), i - 1, true); }

internal fun MainActivity.updateInfoPanel(ch: Ch) { if (isInit_tTitle) tTitle.setText(ch.n); if (isInit_tDesc) tDesc.setText((if (ch.g != null) ch.g else     ""    )); if (isInit_tRating) tRating.setText((if (ch.rating != null) ch.rating else     ""    )); if (isInit_tYear) tYear.setText((if (ch.year != null) ch.year else     ""    )); if (isInit_tFullChName) tFullChName.setText(ch.n); if (isInit_tFullDesc) tFullDesc.setText((if (ch.g != null) ch.g else     ""    )); }

internal fun MainActivity.posKey(c: Ch): String { if (c == null) return       ""      ; var k: String = c.id; if (k == null || k.isEmpty()) k =(if (c.n != null) c.n else     ""    ); if (k.isEmpty() && c.u != null) k = c.u; return       "k_"       + k; }

internal fun MainActivity.saveCurrentPlaybackTime() { try { if (isInit_currentCh && !getT(currentCh).equals(      "live"      )) { var pos: Long = 0; if (exoPlayer != null) pos = exoPlayer!!.getCurrentPosition(); var dur: Long = (if (exoPlayer != null) exoPlayer!!.getDuration() else 0); if (pos > 5000 && dur > 0 && pos < dur - 15000) { settingsPref.edit().putLong(      "pos_"       + posKey(currentCh), pos).apply(); } else if (pos > 5000 && dur <= 0) { settingsPref.edit().putLong(      "pos_"       + posKey(currentCh), pos).apply(); } } } catch (e: Exception) {} }

internal fun MainActivity.fetchTMDBInfo(ch: Ch) { if (ch == null || ch.n == null) return; var cacheKey: String =  "tmdb_"       + ch.id; if (settingsPref.contains(cacheKey)) return; var query: String = ch.n!!.replace(Regex(      "[^a-zA-Z0-9\\s]"      ),     ""      ).trim(); var type: String = (if (getT(ch).equals(      "movie"      ))     "movie"     else     "tv"    ); var url: String =  "https://api.themoviedb.org/3/search/"       + type +       "?api_key="       + TMDB_API_KEY +       "&query="       + query +       "&language=ar"      ; var req: StringRequest = object : StringRequest(Request.Method.GET, url, Response.Listener<String> { response ->  try { var obj: JsonObject = Gson().fromJson(response, JsonObject::class.java); var results: JsonArray? = (if (obj.has(      "results"      )) obj.getAsJsonArray(      "results"      ) else null); if (results != null && results.size() > 0) { var first: JsonObject = results.get(0).getAsJsonObject(); ch.desc =(if (first.has(      "overview"      )) first.get(      "overview"      ).getAsString() else     ""    ); ch.rating =(if (first.has(      "vote_average"      ))     "⭐ "       + first.get(      "vote_average"      ).getAsString() else     ""    ); ch.year =(if (first.has(      "release_date"      )) first.get(      "release_date"      ).getAsString().split(      "-"      )[0] else ((if (first.has(      "first_air_date"      )) first.get(      "first_air_date"      ).getAsString().split(      "-"      )[0] else     ""    ))); if (first.has(      "poster_path"      ) && !first.get(      "poster_path"      ).isJsonNull()) ch.l =       "https://image.tmdb.org/t/p/w500"       + first.get(      "poster_path"      ).getAsString(); settingsPref.edit().putBoolean(cacheKey, true).apply(); if (isInit_currentCh && currentCh.id.equals(ch.id)) runOnUiThread({ ->  updateInfoPanel(ch) }); } } catch (e: Exception) {} }, Response.ErrorListener { error ->}) {override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = HashMap(); h.put(      "Accept"      ,       "application/json"      ); return h; } }; req.setTag(REQUEST_TAG); req.setRetryPolicy(DefaultRetryPolicy(300000, 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)); requestQueue.add(req); }
