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
// MainLiveRecovery.kt — مراقبة البث المباشر والتعافي من التقطيع/التجمد
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainActivity.primaryLive151():Boolean=isInit_currentCh && getT(currentCh)=="live" && !isCasting && !CastProxyService143.active && rescuePlaybackUrl135.isEmpty()

internal fun MainActivity.signalLive151(started:Long=android.os.SystemClock.elapsedRealtime()) {
    if(!liveForeground151 || !primaryLive151() || liveUserPaused151)return
    val now=android.os.SystemClock.elapsedRealtime()
    liveGate151.fail(liveKey136(),now,started)
    showLoading(true)
    if(!liveRetry151){liveRetry151=true
        val key=liveKey136()
        handler.post{if(liveForeground151 && primaryLive151() && liveKey136()==key && liveGate151.waiting())reprepareCurrent()}
    }
}

internal fun MainActivity.liveKey136(): String = activeServerId + "|" + currentCh.id + "|" + currentCh.n

internal fun MainActivity.handleLiveError136(): Boolean {
    if (!isInit_currentCh || getT(currentCh) != "live") return false
    if(primaryLive151()){signalLive151();return true}
    val key = liveKey136()
    val action = liveErrors136.record(key, android.os.SystemClock.elapsedRealtime())
    showLoading(true)
    if (action == 0) {
        // A different rescue URL can fail immediately; don't lose that real error as a duplicate.
        handler.postDelayed({
            if (!isFinishing && isInit_currentCh && liveKey136() == key && exoPlayer?.playerError != null) handleLiveError136()
        }, 1100L)
        return true
    }
    if (action >= 2) {
        addDebug("Rescue136: repeated live error; requesting rescue links")
        if (tryBackupForCurrent()) return true
        addDebug("Rescue136: no further rescue link")
    } else addDebug("Rescue136: retry original source first")
    handler.postDelayed({
        if (!isFinishing && isInit_currentCh && liveKey136() == key) reprepareCurrent()
    }, 2000L)
    return true
}

internal fun MainActivity.recoverLive135(): Boolean {
    if(primaryLive151()){signalLive151();return true}
    if (!isInit_currentCh || !getT(currentCh).equals("live")) return false
    val key = currentCh.id + "|" + currentCh.n
    if (key != recoveryKey135) { recoveryKey135 = key; recoveryEvents135.clear(); recoveryLast135 = 0L }
    val now = android.os.SystemClock.elapsedRealtime()
    if (now - recoveryLast135 < 7000L) return true
    while (!recoveryEvents135.isEmpty() && now - recoveryEvents135.peekFirst() > 120000L) recoveryEvents135.removeFirst()
    recoveryEvents135.addLast(now); recoveryLast135 = now; videoFrameAt135 = 0L
    showLoading(true)
    if (recoveryEvents135.size >= 3) {
        recoveryEvents135.clear()
        if (tryBackupForCurrent()) return true
    }
    reprepareCurrent()
    return true
}

internal fun MainActivity.startHeartbeat() {
stopHeartbeat();
bufferingStartTime = 0;
stallStage = 0;
heartbeatRunnable = object : Runnable {
 public override fun run() {
try {
if (isInit_currentCh && exoPlayer != null) {
if (novaOn9) { heartbeatHandler.postDelayed(this, 1000); return }
if (!primaryLive151() && pictureFrozen135() && recoverLive135()) { heartbeatHandler.postDelayed(this, 1000); return }
var isBuffering: Boolean = exoPlayer!!.getPlaybackState() == Player.STATE_BUFFERING
try { var mS: androidx.media3.exoplayer.upstream.DefaultBandwidthMeter? = smartMeter; var spT: android.widget.TextView? = speedChip; if (mS != null && spT != null && spT.getVisibility() == View.VISIBLE) { var bps: Long = mS.getBitrateEstimate(); var txtS: String = if (bps >= 1000000) String.format(java.util.Locale.US, "📶 %.1f Mbps", bps / 1000000.0) else if (bps >= 1000) "📶 " + (bps / 1000) + " Kbps" else "📶 --"; spT.setText(txtS) } } catch (eSp: Exception) {}
// 🔒 حارس التجمّد الصامت: الصورة واقفة بلا حدث تخزين → عجلة + إعادة تحميل من السيرفر
try { if (!primaryLive151() && isInit_currentCh && getT(currentCh).equals("live") && exoPlayer!!.getPlaybackState() == Player.STATE_READY && exoPlayer!!.getPlayWhenReady()) { var pN: Long = exoPlayer!!.getCurrentPosition(); if (Math.abs(pN - smartPosMs) < 400) smartStallTicks++ else { smartStallTicks = 0; smartStallReloads = 0 }; smartPosMs = pN; if (smartStallTicks >= 4) { smartStallTicks = 0; if (recoverLive135()) { handler.postDelayed(this, 2000); return }; smartStallReloads++; if (smartStallReloads <= 3) { handler.post({ -> try { if (isInit_currentCh && exoPlayer != null) { addDebug("حارس التجمّد: إعادة جلب من السيرفر"); showLoading(true); exoPlayer!!.stop(); reprepareCurrent() } } catch (eW: Exception) {} }) } else { smartStallReloads = 0; handler.post({ -> try { if (isInit_currentCh) failoverNext("تجمّد طويل") } catch (eW2: Exception) {} }) } } } else { smartStallTicks = 0; smartStallReloads = 0 } } catch (eW0: Exception) {}
// 📡 الرادار: سرعة الوصول الفعلية ≈ ما هو متوفر في الخزان الآن
try { var buffMs: Long = exoPlayer!!.getTotalBufferedDuration(); smartBandwidthBps = buffMs
if (smartRadar && !isBuffering && buffMs < 2500) { smartLowStreak++; smartGoodTicks = 0 } else if (buffMs > 6000) { smartLowStreak = 0; smartGoodTicks++; if (smartGoodTicks >= 15 && smartQLevel > 0 && !dataSaver) { smartQLevel--; applySmartQ(); smartGoodTicks = 0; addDebug("تحسّن الشبكة: رفع الجودة للمستوى " + smartQLevel) } } } catch (eR: Exception) {}
if (isBuffering && !primaryLive151()) {
if (bufferingStartTime == 0L || System.currentTimeMillis() < switchQuietUntil) bufferingStartTime = System.currentTimeMillis();
else {
var elB: Long = System.currentTimeMillis() - bufferingStartTime
if (elB > 3500 && stallStage == 0 && System.currentTimeMillis() >= switchQuietUntil) {
// تجمّد 7 ثوانٍ → إعادة تحميل صامتة لنفس الرابط (تصلح النكات القصيرة)
stallStage = 1; bufferingStartTime = System.currentTimeMillis(); stallCount++;
if (recoverLive135()) { handler.postDelayed(this, 2000); return }
handler.post({ ->
try { if (isInit_currentCh && exoPlayer != null) {
var stCache: Boolean = (linkCacheUsed && linkCacheLastKey != null && currentCh.u != null && currentCh.u.equals(linkCacheUrl.get(linkCacheLastKey)))
if (stCache && linkCacheOriginCh != null) { linkCacheUrl.remove(linkCacheLastKey); linkCacheTime.remove(linkCacheLastKey); linkCacheUsed = false; var ocS: Ch? = linkCacheOriginCh; if (      "episode"      .equals(ocS!!.streamType)) playStalkerEpisode(ocS!!); else playStalkerMovie(ocS!!, -1, true); return@post; }
showLoading(true); exoPlayer!!.stop(); reprepareCurrent(); } } catch (e: Exception) {}
});
} else if (elB > 6000 && stallStage == 1 && System.currentTimeMillis() >= switchQuietUntil) {
// ما زال مجمداً بعد إعادة التحميل → تبديل فوري للسيرفر التالي (المجموع ~13 ثانية بدل 40)
stallStage = 0; bufferingStartTime = 0; stallCount++; try { var swU: String = swapStreamFmt(currentCh.u); if (!swU.equals(currentCh.u)) { currentCh.u = swU; addDebug("تبديل صيغة البث تلقائياً") } } catch (eSW: Exception) {}
if (stallCount >= 2) { stallCount = 0; handler.post({ -> if (!recoverLive135()) failoverNext("تجمّد طويل") }); } else {
handler.post({ ->
try { if (isInit_currentCh && exoPlayer != null) {
var stCache: Boolean = (linkCacheUsed && linkCacheLastKey != null && currentCh.u != null && currentCh.u.equals(linkCacheUrl.get(linkCacheLastKey)))
if (stCache && linkCacheOriginCh != null) { linkCacheUrl.remove(linkCacheLastKey); linkCacheTime.remove(linkCacheLastKey); linkCacheUsed = false; var ocS: Ch? = linkCacheOriginCh; if (      "episode"      .equals(ocS!!.streamType)) playStalkerEpisode(ocS!!); else playStalkerMovie(ocS!!, -1, true); return@post; }
showLoading(true); exoPlayer!!.stop(); reprepareCurrent(); } } catch (e: Exception) {}
});
}
}
}
} else { bufferingStartTime = 0; stallStage = 0; errRetryCount = 0; }
}
} catch (e: Exception) {}
hbTicks++;
try {
try {
if (false && smartRadar && !failoverBusy && isStalkerServer() && smartLowStreak >= 5 && refillN9 < 3 && System.currentTimeMillis() - refillLast9 > 12000L) {
refillLast9 = System.currentTimeMillis(); refillN9++; smartLowStreak = 0
try { switchQuietUntil = System.currentTimeMillis() + 1800L; stallCount = 0; stallStage = 0; bufferingStartTime = 0 } catch (eQ2: Exception) {}
handler.post({ -> try { reprepareCurrent() } catch (eRF: Exception) {} })
return
}
if (false && smartRadar && !failoverBusy && smartLowStreak >= 8 && System.currentTimeMillis() - smartRadarLastSwitch > 120000) {
smartLowStreak = 0; smartRadarLastSwitch = System.currentTimeMillis()
if (userQ < 0 && smartQLevel < 3) { smartQLevel++; applySmartQ(); addDebug("ضغط شبكة: خفض الجودة تلقائياً للمستوى " + smartQLevel) }
else { handler.post({ -> try { if (isInit_currentCh && failoverServers.size >= 2) failoverNext("رادار استباقي: ضعف وصول") } catch (eF: Exception) {} }) }
}
} catch (eR2: Exception) {}
var dbEmpty: Boolean = false
synchronized(database) { dbEmpty = database.isEmpty() }
if (!refreshActive151 && watchdogArmed && !failoverBusy && dbEmpty && System.currentTimeMillis() - watchdogT > 25000) { watchdogArmed = false; failoverNext("لا يوجد محتوى من السيرفر"); }
} catch (e: Exception) {}
try { if (hbTicks % 600 == 0) tryReturnToPrimary(); } catch (e: Exception) {}
try { if (smartRadar && hbTicks % 240 == 0 && failoverServers.size >= 2) startMirrorRace(); } catch (eM: Exception) {}
try { if (hbTicks % 45 == 0) com.rabie.tv2.PrayerManager.checkAndTrigger(this@startHeartbeat); } catch (e: Exception) {}
try { if (smartHudTv != null && hbTicks % 2 == 0) updateSmartHud(); } catch (eH: Exception) {}
heartbeatHandler.postDelayed(this, 1000);
}
};
heartbeatHandler.post(heartbeatRunnable);
}
// ═══════ 🔄 محرك التبديل التلقائي بين السيرفرات ═══════
// القاعدة: قائمة سيرفرات مرتبة (Firebase users/{u}/servers = "id1,id2,id3" أو كل السيرفرات المحفوظة محلياً)
// التبديل: عند خطأ تشغيل متكرر أو تقطيع 45 ثانية → السيرفر التالي + استئناف نفس المحتوى
// الرجوع: كل 10 دقائق فحص السيرفر الأساسي؛ إن كان حياً يرجع إليه تلقائياً

internal fun MainActivity.startLiveVerify(cacheShown: Boolean) {
if (verifyInFlight) return
verifyInFlight = true
Thread({
var alive: Server? = null
try { var act: Server? = getActiveServer()
if (act != null) { if (probeServer(act)) alive = act; if (alive == null) { try { Thread.sleep(1500) } catch (eS1: Exception) {}; if (probeServer(act)) alive = act } }
if (alive == null) { for (pid in panelAltIds()) { if (act != null && pid.equals(act.id)) continue; var cand: Server? = serverByIdLive(pid); if (cand != null && probeServer(cand)) { alive = cand; break } } } } catch (eP: Exception) {}
runOnUiThread({
verifyInFlight = false; lastVerifyAt = System.currentTimeMillis()
try {
if (alive != null) {
serverVerifiedOk = true
var al: Server = alive!!
var switched: Boolean = false
if (!al.id.equals(activeServerId)) {
activeServerId = al.id
serverPref.edit().putString("active_server", activeServerId).apply()
var ls: MutableList<Server> = getServersList(); var found: Boolean = false
for (x in ls) if (x.id.equals(al.id)) { x.isActive = "1"; found = true } else x.isActive = "0"
if (!found) { al.isActive = "1"; ls.add(al) }
saveServersList(ls)
switched = true
}
if (switched) {
try { deleteSmartCacheFile() } catch (eD: Exception) {}
skipSmartCacheOnce = true
try { clearLinkCache() } catch (eC: Exception) {}
forceReload = true; loadedThisSession = false
loadData(); maybeShowFirebaseWelcome()
} else if (!cacheShown && !loadedThisSession) {
forceReload = true; loadedThisSession = false
loadData(); maybeShowFirebaseWelcome()
} else {
addDebug("السيرفر حي — العرض السريع مؤكد")
}
if (gatePendCh != null) { var gC: Ch = gatePendCh!!; var gP: Int = gatePendPos; var gD: Boolean = gatePendDbl; gatePendCh = null; handler.postDelayed({ -> try { if (exoPlayer != null && isLive()) playChannel(gC, gP, gD) else playChannel(gC, gP, gD) } catch (eG2: Exception) {} }, 600) }
} else {
serverVerifiedOk = false
gatePendCh = null
if (cacheShown) clearDisplayedContent()
showAccountCheckDialog()
}
} catch (eU: Exception) { serverVerifiedOk = false; try { if (cacheShown) clearDisplayedContent() } catch (eC: Exception) {}; showAccountCheckDialog() }
})
}).start()
}

internal fun MainActivity.isLive(): Boolean { try { if (isInit_currentCh) { var t: String = getT(currentCh); return t != null && t.equals("live") } } catch (eIL: Exception) {}; return true }

internal fun MainActivity.freezeStart9() {
try {
if (freezeRun9 != null) return
var rr: Runnable = object : Runnable {
public override fun run() {
try { freezeCheck9() } catch (eF0: Exception) {}
freezeRun9 = this
handler.postDelayed(this, 6000)
}
}
freezeRun9 = rr
handler.postDelayed(rr, 6000)
} catch (eF1: Exception) {}
}

internal fun MainActivity.freezeStop9() { try { freezeRun9?.let { handler.removeCallbacks(it) }; freezeRun9 = null; freezePos9 = -1; freezeBad9 = 0 } catch (eF2: Exception) {} }

internal fun MainActivity.freezeCheck9() {
try {
if(primaryLive151()) return
if (novaOn9) return
if (exoPlayer == null) return
var nowQ9: Long = System.currentTimeMillis()
try { if (nowQ9 < switchQuietUntil || nowQ9 < noRelinkUntil9) { freezePos9 = -1; freezeBad9 = 0; return } } catch (eQF: Exception) {}
if (!exoPlayer!!.isPlaying() || exoPlayer!!.getPlaybackState() != androidx.media3.common.Player.STATE_READY) { freezePos9 = -1; freezeBad9 = 0; return }
var pos9: Long = 0
try { pos9 = exoPlayer!!.getCurrentPosition() } catch (eP9: Exception) {}
if (freezePos9 < 0) { freezePos9 = pos9; return }
if (pos9 - freezePos9 >= 250) { freezePos9 = pos9; freezeBad9 = 0; return }
freezeBad9++
if (freezeBad9 == 1) {
try { rebindN("صورة واقفة ⇒ إعادة ربط السطح") } catch (eRB9: Exception) {}
} else if (freezeBad9 >= 2) {
var now9: Long = System.currentTimeMillis()
if (now9 - freezeFull9 > 30000L) {
freezeFull9 = now9; freezeBad9 = 0
try {
var isL9: Boolean = isInit_currentCh && getT(currentCh).equals("live")
if (isL9 && exoPlayer!!.getBufferedPosition() - exoPlayer!!.getCurrentPosition() > 1500L) {
var tgt9: Long = exoPlayer!!.getBufferedPosition() - 1200L
if (tgt9 < 0) tgt9 = 0
exoPlayer!!.seekTo(tgt9)
exoPlayer!!.setPlayWhenReady(true)
exoPlayer!!.play()
} else if (System.currentTimeMillis() >= noRelinkUntil9) {
reprepareCurrent()
}
} catch (eRF9: Exception) {}
}
}
freezePos9 = pos9
} catch (eF3: Exception) {}
}

fun MainActivity.startMirrorRace() {
try {
if (failoverServers.isEmpty()) return
smartMirrorIdx = (smartMirrorIdx + 1) % failoverServers.size
var cand: Server = failoverServers.get(smartMirrorIdx)
if (cand.id.equals(activeServerId)) return
var u3: String = (if (cand.url != null) cand.url.trim() else "") ?: ""
if (u3.isEmpty()) return
if (u3.contains("?")) u3 += "&" else u3 += "?"
u3 += "smart_race_" + System.currentTimeMillis()
Thread(object : Runnable { public override fun run() {
try {
var c3: java.net.HttpURLConnection = (java.net.URL(u3).openConnection() as java.net.HttpURLConnection)
c3.setRequestMethod("HEAD"); c3.setConnectTimeout(5000); c3.setReadTimeout(5000)
var code3: Int = c3.getResponseCode(); try { c3.disconnect() } catch (e3: Exception) {}
addDebug("سباق المرايا: " + cand.name + " → " + code3)
} catch (e3: Exception) { addDebug("سباق المرايا: " + cand.name + " → فشل") }
} }).start()
} catch (e: Exception) {}
}

internal fun MainActivity.tryReturnToPrimary() {
try {
if (failoverIdx <= 0 || failoverBusy || failoverServers.isEmpty()) return;
var p: Server = failoverServers.get(0)
if (p.id.equals(activeServerId)) return;
var host: String = (if (p.url != null && !p.url!!.isEmpty()) p.url else (if (p.mac != null && !p.mac!!.isEmpty()) p.mac else ""))
if (host == null || host.isEmpty()) return;
if (!host.startsWith("http")) host = "http://" + host;
Thread(object : Runnable {
 public override fun run() {
try {
var c: java.net.HttpURLConnection = java.net.URL(host).openConnection() as java.net.HttpURLConnection
c.setConnectTimeout(4000); c.setReadTimeout(4000); c.setRequestMethod("GET");
var code: Int = c.getResponseCode();
try { c.disconnect(); } catch (e2: Exception) {}
if (code > 0) handler.post({ -> failoverTo(0, "رجوع تلقائي للسيرفر الأساسي") });
} catch (e: Exception) {}
}
}).start();
} catch (e: Exception) {}
}
// ═══════ نهاية محرك التبديل ═══════

internal fun MainActivity.stopHeartbeat() { if (heartbeatHandler != null && isInit_heartbeatRunnable) heartbeatHandler.removeCallbacks(heartbeatRunnable); bufferingStartTime = 0; }
