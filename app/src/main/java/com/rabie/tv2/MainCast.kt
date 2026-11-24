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
// MainCast.kt — Chromecast: الاتصال والتشغيل على الشاشة
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainActivity.initCast() {
try {
castContext = CastContext.getSharedInstance(this);
var sessionManager: SessionManager = castContext.getSessionManager()
sessionManagerListener = object : SessionManagerListener<CastSession> {
 public override fun onSessionStarting(session: CastSession) {}
 public override fun onSessionStarted(session: CastSession, sessionId: String) {castSession = session; isCasting = true; onCastConnected(); }
 public override fun onSessionStartFailed(session: CastSession, error: Int) {isCasting = false; }
 public override fun onSessionEnding(session: CastSession) {}
 public override fun onSessionEnded(session: CastSession, error: Int) { proxyCastRequest143++; CastProxyService143.stop(applicationContext); castSession = null; isCasting = false; if (exoPlayer != null) exoPlayer!!.play(); }
 public override fun onSessionResuming(session: CastSession, sessionId: String) {}
 public override fun onSessionResumed(session: CastSession, wasSuspended: Boolean) {castSession = session; isCasting = true; }
 public override fun onSessionResumeFailed(session: CastSession, error: Int) {}
 public override fun onSessionSuspended(session: CastSession, reason: Int) {isCasting = false; }
};
sessionManager.addSessionManagerListener(sessionManagerListener, CastSession::class.java);
castSession = sessionManager.getCurrentCastSession();
if (castSession != null && castSession!!.isConnected()) { isCasting = true; }
} catch (e: Exception) { addDebug(      "Cast init error: "       + e.message); }
}

internal fun MainActivity.onCastConnected() {
if (isInit_currentCh) {
PremiumDialogBuilder152(this).setTitle(      "📺 كروم كاست متصل"      ).setMessage(      "هل تريد بث "       + currentCh.n +       " على التلفاز؟\n\n"       + ((if (castSession != null) castSession!!.getCastDevice()!!.getFriendlyName() else     ""    ))).setPositiveButton(      "📺 بث الآن"      , DialogInterface.OnClickListener { d,w ->  castCurrent() }).setNegativeButton(      "إلغاء"      , null).show();
} else {
Toast.makeText(this,       "📺 متصل: "       + ((if (castSession != null) castSession!!.getCastDevice()!!.getFriendlyName() else     "TV"    )), Toast.LENGTH_SHORT).show();
}
}

// دالة كروم كاست (النسخة الموحدة)
internal fun MainActivity.playOnCast(streamUrl: String, title: String, logo: String, isLive: Boolean, resolvedLive160: String = "") {
    val session = CastContext.getSharedInstance(this).sessionManager.currentCastSession
    val client = session?.remoteMediaClient
    if (session == null || !session.isConnected || client == null) {
        Toast.makeText(this, "Chromecast غير متصل", Toast.LENGTH_SHORT).show(); return
    }
    val request = ++proxyCastRequest143
    val playingUri143 = try { exoPlayer?.currentMediaItem?.localConfiguration?.uri?.toString() ?: "" } catch (e: Exception) { "" }
    val legacySource143 = if (rescuePlaybackKey135.isNotEmpty() && playingUri143 == rescuePlaybackUrl135) playingUri143 else streamUrl
    val source143 = LiveCastSource159.select(isLive, legacySource143, if (isLive && LiveCastHandoff160.canHandoff(true, true, true, resolvedLive160)) resolvedLive160 else playingUri143)
    val headers = HashMap<String, String>()
    headers["User-Agent"] = "Mozilla/5.0"
    headers["Accept"] = "*/*"
    // Rescue streams must never inherit MAC credentials.
    val rescue = rescuePlaybackUrl135 == source143 && rescuePlaybackKey135.isNotEmpty()
    if (!rescue && isStalkerServer()) {
        headers["User-Agent"] = "Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/533.3 (KHTML, like Gecko) MAG200 stbapp ver: 2 rev: 250 Safari/533.3"
        headers["X-User-Agent"] = "Model: MAG250; Link: WiFi"
        if (stalkerCookie.isNotEmpty()) headers["Cookie"] = stalkerCookie
        if (stalkerToken.isNotEmpty()) headers["Authorization"] = "Bearer " + stalkerToken
    }
    if (android.os.Build.VERSION.SDK_INT >= 33 && androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED)
        requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 9143)
    val resume = try { exoPlayer?.currentPosition ?: 0L } catch (e: Exception) { 0L }
    freezeStop9(); novaStopGuard9(); stopHeartbeat()
    try { novaStartRun9?.let { handler.removeCallbacks(it) }; novaPendPlayer9?.release(); novaPendPlayer9 = null; novaSeq9++ } catch (e: Exception) {}
    // Release the upstream slot, not just the decoder: some providers allow only one connection.
    try { exoPlayer?.stop() } catch (e: Exception) {}
    Toast.makeText(this, "جاري تجهيز بروكسي Chromecast...", Toast.LENGTH_SHORT).show()
    CastProxyService143.start(this, source143, isLive, title, headers) { local, error ->
        if (request != proxyCastRequest143) return@start
        if (local == null || !session.isConnected) {
            CastProxyService143.stop(applicationContext)
            if (!isFinishing && !isDestroyed) Toast.makeText(this, error ?: "انقطع اتصال Cast", Toast.LENGTH_LONG).show()
            return@start
        }
        val metadata = MediaMetadata(if (isLive) MediaMetadata.MEDIA_TYPE_TV_SHOW else MediaMetadata.MEDIA_TYPE_MOVIE)
        metadata.putString(MediaMetadata.KEY_TITLE, title)
        try { if (logo.isNotEmpty()) metadata.addImage(WebImage(Uri.parse(logo))) } catch (e: Exception) {}
        val type = if (isLive) "application/x-mpegURL" else if (source143.substringBefore('?').endsWith(".m3u8", true)) "application/x-mpegURL" else if (source143.substringBefore('?').endsWith(".mkv", true)) "video/x-matroska" else "video/mp4"
        val info = MediaInfo.Builder(local).setContentType(type).setStreamType(if (isLive) MediaInfo.STREAM_TYPE_LIVE else MediaInfo.STREAM_TYPE_BUFFERED).setMetadata(metadata).build()
        val options = MediaLoadOptions.Builder().setAutoplay(true).setPlayPosition(if (isLive) 0L else resume).build()
        client.load(info, options).setResultCallback { result ->
            if (request != proxyCastRequest143) return@setResultCallback
            if (!result.status.isSuccess) {
                CastProxyService143.stop(applicationContext)
                if (!isFinishing && !isDestroyed) Toast.makeText(this, "رفض Cast البث (" + result.status.statusCode + ")", Toast.LENGTH_LONG).show()
            }
        }
    }
}

internal fun MainActivity.playLiveCast142(original: String, title: String, logo: String) {
    val session = CastContext.getSharedInstance(this).sessionManager.currentCastSession
    val client = session?.remoteMediaClient
    if (session == null || !session.isConnected || client == null) {
        Toast.makeText(this, "Chromecast غير متصل", Toast.LENGTH_SHORT).show(); return
    }
    val resolved = try { exoPlayer?.currentMediaItem?.localConfiguration?.uri?.toString() ?: "" } catch (e: Exception) { "" }
    val actual = if (LiveCast142.sources(resolved).isNotEmpty()) resolved else original
    val sources = LiveCast142.sources(actual)
    if (sources.isEmpty()) { Toast.makeText(this, "شغّل القناة داخل التطبيق أولاً للحصول على رابط صالح", Toast.LENGTH_LONG).show(); return }
    val request = ++liveCastRequest142
    fun send(index: Int) {
        if (request != liveCastRequest142 || !session.isConnected) return
        val source = sources[index]
        val metadata = MediaMetadata(MediaMetadata.MEDIA_TYPE_TV_SHOW)
        metadata.putString(MediaMetadata.KEY_TITLE, title)
        metadata.putString(MediaMetadata.KEY_SUBTITLE, "Live Stream")
        try { if (logo.isNotEmpty()) metadata.addImage(WebImage(Uri.parse(logo))) } catch (e: Exception) {}
        val info = MediaInfo.Builder(source.url).setContentType(source.mime).setStreamType(MediaInfo.STREAM_TYPE_LIVE).setMetadata(metadata).build()
        val options = MediaLoadOptions.Builder().setAutoplay(true).build()
        try {
            client.load(info, options).setResultCallback { result ->
                if (request != liveCastRequest142 || !session.isConnected) return@setResultCallback
                if (result.status.isSuccess) {
                    try { exoPlayer?.pause() } catch (e: Exception) {}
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
internal fun MainActivity.castCurrent() {
try {
if (!isInit_currentCh) { Toast.makeText(this,       "اختر قناة أولاً"      , Toast.LENGTH_SHORT).show(); return; }
var url: String = currentCh.u
if (url == null || url!!.isEmpty()) { Toast.makeText(this,       "❌ لا يوجد رابط بعد — شغّلها أولاً"      , Toast.LENGTH_SHORT).show(); return; }
playOnCast(url, currentCh.n, currentCh.l, getT(currentCh).equals(      "live"      ));
} catch (e: Exception) {}
}

internal fun MainActivity.quickCastIfConnected() {
try {
if (isCasting && castSession != null && castSession!!.isConnected() && isInit_currentCh) {
castCurrent();
}
} catch (e: Exception) {}
}
