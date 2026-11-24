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
// MainNova.kt — محرك NovaPlay: الروابط، الحراسة، الإعادة، المرايا
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainActivity.bridge9(toFull: Boolean, why: String) {
try {
if (exoPlayer == null) return
var now: Long = System.currentTimeMillis()
if (now - bridgeAt9 < 350L) return
bridgeAt9 = now
try { bridgePos9 = exoPlayer!!.getCurrentPosition() } catch (eB9: Exception) { bridgePos9 = 0 }
moveSurfaceN(toFull)
var target: androidx.media3.ui.PlayerView = (if (toFull) fullPV else smallPV)
try { target.requestLayout() } catch (eB1: Exception) {}
try { target.invalidate() } catch (eB2: Exception) {}
try { applyBoxN(target, aspectMode(), 0f) } catch (eB3: Exception) {}
} catch (eB0: Exception) {}
}

internal fun MainActivity.novaMime9(u: String): String? {
try {
var lo: String = u.toLowerCase()
if (lo.contains(".m3u8")) return "application/x-mpegURL"
if (lo.contains(".mpd")) return "application/dash+xml"
if (lo.contains(".ts") || lo.contains(".m2ts") || lo.contains(".mts") || lo.contains("extension=ts")) return "video/mp2t"
if (lo.contains(".mkv")) return "video/x-matroska"
if (lo.contains(".mp4") || lo.contains(".m4v")) return "video/mp4"
if (lo.contains(".webm")) return "video/webm"
} catch (eNM: Exception) {}
return null
}

/** liveCfg حرفياً: LiveConfiguration على كل قناة حية */
internal fun MainActivity.novaItem9(u: String, name: String): androidx.media3.common.MediaItem {
var b: androidx.media3.common.MediaItem.Builder = androidx.media3.common.MediaItem.Builder().setUri(u).setMimeType(novaMime9(u))
try {
var lb: androidx.media3.common.MediaItem.LiveConfiguration.Builder = androidx.media3.common.MediaItem.LiveConfiguration.Builder()
lb.setTargetOffsetMs(12000L)
lb.setMinOffsetMs(6000L)
lb.setMaxOffsetMs(45000L)
lb.setMinPlaybackSpeed(0.96f)
lb.setMaxPlaybackSpeed(1.04f)
b.setLiveConfiguration(lb.build())
b.setMediaMetadata(androidx.media3.common.MediaMetadata.Builder().setTitle(name).build())
} catch (eLI: Exception) {}
return b.build()
}

/** stopAllPlayback حرفياً: فصل العرضين + pause + stop + تفريغ */
internal fun MainActivity.novaStopAll9() {
try { novaClosedAt9 = System.currentTimeMillis() } catch (eC0: Exception) {}
try { if (isInit_smallPV) smallPV.setPlayer(null) } catch (eN1: Exception) {}
try { if (isInit_fullPV) fullPV.setPlayer(null) } catch (eN2: Exception) {}
try { if (exoPlayer != null) { exoPlayer!!.pause(); exoPlayer!!.stop(); exoPlayer!!.clearMediaItems() } } catch (eN3: Exception) {}
}

internal fun MainActivity.novaSwapPend9() {
try {
var pB: ExoPlayer? = novaPendPlayer9 ?: return
if (novaPendSeq9 != novaSeq9) return
novaPendReady9 = true
novaPendPlayer9 = null
var old: ExoPlayer? = exoPlayer
exoPlayer = pB
pB?.setVideoFrameMetadataListener { _,_,_,_->videoFrameAt135=android.os.SystemClock.elapsedRealtime() }
try {
if (stayFull || (isInit_fullCont && fullCont.getVisibility() == View.VISIBLE)) fullPV.setPlayer(pB) else smallPV.setPlayer(pB)
} catch (eB13: Exception) {}
try { if (old != null) { old.stop(); old.release() } } catch (eR13: Exception) {}
try { if (novaOn9) { novaStarted9 = true; novaRefillN9 = 0; novaQuick9 = 0; novaJumpN9 = 0; novaRecoverBusy9 = false; novaRetryN9 = 0; novaPhase9 = "تعمل ✓"; novaLastErr9 = "" } } catch (eNR13: Exception) {}
try { bufferingStartTime = 0; stallCount = 0; refillN9 = 0; quick429 = 0; fmtSwapped9 = false; showLoading(false) } catch (eS13: Exception) {}
try { applyResizeN() } catch (eAR13: Exception) {}
} catch (eSW13: Exception) {}
}

internal fun MainActivity.novaPendFail9(error: PlaybackException) {
try {
var pB: ExoPlayer? = novaPendPlayer9 ?: return
novaPendPlayer9 = null
try { pB!!.stop(); pB!!.release() } catch (eR14: Exception) {}
zapBroken122 = true
try { if (novaOn9 && isStalkerServer()) { novaError9(error); return } } catch (eN14: Exception) {}
try { if (isInit_currentCh && exoPlayer != null) prepareSmartCore(currentCh.u, 0) } catch (eP14: Exception) {}
} catch (ePF9: Exception) {}
}

internal fun MainActivity.novaPendListener9(): Player.Listener {
return object : Player.Listener {
public override fun onPlaybackStateChanged(s: Int) { if (s == Player.STATE_READY) { try { novaSwapPend9() } catch (eZ1: Exception) {} } }
public override fun onPlayerError(error: PlaybackException) {
if (handleLiveError136()) return
 try { novaPendFail9(error) } catch (eZ2: Exception) {} }
public override fun onIsPlayingChanged(p: Boolean) { try { if (isInit_btnPP) btnPP.setImageResource((if (p) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play)) } catch (eZ3: Exception) {} }
public override fun onVideoSizeChanged(vS: androidx.media3.common.VideoSize) { try { applyResizeN() } catch (eZ4: Exception) {} }
}
}

/** startPlayback حرفياً: stop → setMediaItem → prepare → playWhenReady → ربط السطح الهدف بعد التحضير */
internal fun MainActivity.novaStart9(u: String) {
try {
var c: Ch? = novaCh9
if (c == null || exoPlayer == null) return
// Chromecast LIVE only: the portal has already resolved u. Do not open the
// same provider stream in ExoPlayer merely to immediately stop it for Cast.
if (LiveCastHandoff160.canHandoff(getT(c) == "live", isCasting, castSession?.isConnected == true, u)) {
    playOnCast(u, c.n, c.l, true, u)
    showLoading(false)
    return
}
novaStarted9 = false
try { switchQuietUntil = System.currentTimeMillis() + 2500L } catch (eQ9: Exception) {}
// v125: التسلسل الأصلي — الفصل يحفظ آخر إطار مجمّداً (بلا سواد، بلا مشغّل ثاني)
try { if (isInit_smallPV) smallPV.setPlayer(null) } catch (eS1: Exception) {}
try { if (isInit_fullPV) fullPV.setPlayer(null) } catch (eS2: Exception) {}
exoPlayer!!.stop()
try { prepareSmart(u, 0) } catch (ePS9: Exception) { try { exoPlayer!!.setMediaItem(novaItem9(u, if (c.n != null) c.n else "")); exoPlayer!!.prepare(); exoPlayer!!.setPlayWhenReady(true) } catch (ePS2: Exception) {} }
try {
if (stayFull || (isInit_fullCont && fullCont.getVisibility() == View.VISIBLE)) fullPV.setPlayer(exoPlayer) else smallPV.setPlayer(exoPlayer)
} catch (eB9: Exception) {}
try { if (isCasting && castSession != null && castSession!!.isConnected()) castCurrent() } catch (eC9: Exception) {}
novaArmStartWatch9()
novaArmGuard9()
} catch (eNS: Exception) {}
}

/** resolveAndPlay حرفياً: مصدر بمصدر · مهلة 20ث لكل مصدر · تجديد الجلسة عند نهاية القائمة */
internal fun MainActivity.novaResolve9() {
try {
if (novaCh9 == null) return
if (novaCand9 >= novaQ9.size) {
if (!novaRenewed9) {
novaRenewed9 = true
try { reconnectStalkerIfNeeded() } catch (eR9: Exception) {}
novaCand9 = 0
try { Toast.makeText(this@novaResolve9, "🔁 فشلت كل المصادر ⇒ جدّدنا الجلسة ودورة أخيرة", Toast.LENGTH_SHORT).show() } catch (eT9: Exception) {}
novaResolve9()
return
}
novaFail9("تعذّر التشغيل بعد " + novaQ9.size + " مصدراً")
return
}
var my: Int = novaSeq9
var u: String = novaQ9.get(novaCand9)
var idxNow: Int = novaCand9
novaPend9 = idxNow
try { novaPhase9 = "تحضير المصدر " + (idxNow + 1) + "/" + novaQ9.size + "…" } catch (eP4: Exception) {}

handler.postDelayed({ ->
try {
if (my == novaSeq9 && novaPend9 == idxNow && !novaStarted9) {
novaPend9 = -1
novaCand9 = idxNow + 1
novaResolve9()
}
} catch (eTO: Exception) {}
}, 12000)
novaStart9(u)
} catch (eNR: Exception) {}
}

/** onPlayerError حرفياً من NovaPlay */
internal fun MainActivity.novaError9(error: PlaybackException) {
if (handleLiveError136()) return
try {
var httpC: Int = -1
try { httpC = (error.cause as? androidx.media3.datasource.HttpDataSource.InvalidResponseCodeException)?.responseCode ?: -1 } catch (eHC: Exception) {}
try {
var nm: String = error.errorCodeName
novaLastErr9 = nm + (if (httpC > 0) " · http=" + httpC else "")
var nmC: String = (if (isInit_currentCh && currentCh.n != null) currentCh.n else "")

} catch (eD9: Exception) {}
if (httpC == 429 || httpC == 458 || httpC == 401 || httpC == 403) {
if (novaQuick9 < 2) {
var secs: Int = if (novaQuick9 == 0) 3 else 5
novaQuick9++

var my: Int = novaSeq9
handler.postDelayed({ ->
try {
if (my == novaSeq9 && novaCh9 != null && novaQ9.size > 0) {
novaPend9 = -1
var uu: String = novaQ9.get(Math.min(novaCand9, novaQ9.size - 1))
novaStart9(uu)
}
} catch (eQ1: Exception) {}
}, secs * 1000L)
return
}
novaQuick9 = 0
if (httpC == 458 || httpC == 401) {
try { reconnectStalkerIfNeeded() } catch (eR2: Exception) {}
novaCand9 = 0; novaRenewed9 = false
novaResolve9()
return
}
novaFail9("السيرفر رفض الاتصال (" + httpC + ") — انتظر دقيقة ثم أعد المحاولة")
return
}
var ioErr: Boolean = error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED || error.errorCode == PlaybackException.ERROR_CODE_IO_UNSPECIFIED || error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT || error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS
if (ioErr) {
try { novaPhase9 = "انقطاع — طلب رابط بعد صبر الحرس" } catch (eP1: Exception) {}
novaRefill9("انقطاع الاتصال")
return }
if (novaCand9 + 1 < novaQ9.size) { novaCand9++; novaResolve9(); return }
if (!novaRenewed9) {
novaRenewed9 = true
try { reconnectStalkerIfNeeded() } catch (eR3: Exception) {}
novaCand9 = 0
novaResolve9()
return
}
novaFail9("فشل التشغيل")
} catch (eNE: Exception) {}
}

/** refill8453 حرفياً: تجديد الوصلة قبل النفاد — تهدئة 12ث · حد 3 · صفر عند النجاح */
internal fun MainActivity.novaRefill9(why: String) {
try {
if (novaCh9 == null || novaRefillBusy9) return
var now: Long = System.currentTimeMillis()
if (now - novaRefillAt9 < 12000L) return
if (novaRefillN9 >= 4) { try { novaFail9("تعذّر التشغيل بعد كل المحاولات") } catch (eRF9: Exception) {} ; return }
novaRefillBusy9 = true
novaRefillAt9 = now
novaRefillN9++
novaFetchLink9(novaCh9!!, true)
} catch (eNF: Exception) { novaRefillBusy9 = false }
}

/** recover8449 حرفياً: ① البديل/HLS ⇒ ② تجديد جلسة البوابة ⇒ ③ إعادة اتصال خلال 3 ثوانٍ */
internal fun MainActivity.novaRecover9(why: String) {
try {
if (novaRecoverBusy9) return
if (novaCh9 == null) return
var sinceR: Long = if (novaClosedAt9 > 0L) System.currentTimeMillis() - novaClosedAt9 else 60001L
if (sinceR < 60000L) { try { novaPhase9 = "صبر الحرس قبل أي محاولة…" } catch (ePR: Exception) {}; novaFetchLink9(novaCh9!!, true); return }
novaStallStep9 = (novaStallStep9 % 3) + 1
var step: Int = novaStallStep9
if (step == 1) {
if (novaCand9 + 1 < novaQ9.size) { novaCand9++; novaResolve9() }
else { novaStallStep9 = 2; novaRecover9("لا بديل") }
} else if (step == 2) {
try { reconnectStalkerIfNeeded() } catch (eR4: Exception) {}
novaFetchLink9(novaCh9!!, true)
} else {

var my: Int = novaSeq9
var c3: Ch? = novaCh9
handler.postDelayed({ ->
try {
novaRecoverBusy9 = false
if (my == novaSeq9 && c3 != null) novaFetchLink9(c3, false)
} catch (eR5: Exception) {}
}, 3000L)
}
} catch (eNC: Exception) { novaRecoverBusy9 = false }
}

internal fun MainActivity.novaBuildCross9(msg: String) {
try {
var c9: Ch = if (novaCh9 != null) novaCh9!! else { runOnUiThread { try { novaXbusy9 = false; novaFail9(msg) } catch (eN9: Exception) {} } ; return }
var nm9: String = if (c9.n != null) c9.n.trim() else ""
var memSrv9: String = ""
try { var mk0: String = cleanChName(nm9); var joM0: org.json.JSONObject = org.json.JSONObject(settingsPref.getString("shadow_mem9", "{}") ?: "{}"); memSrv9 = joM0.optString(mk0, "") } catch (eM0: Exception) {}
if (!memSrv9.isEmpty()) { }
Thread {
var found: Int = 0
try {
if (!nm9.isEmpty()) {
var lst: MutableList<Server> = getServersList()
for (passM9 in 0..1) {
for (s in lst) {
var snM9: String = if (s.name != null) s.name else ""
if (passM9 == 0 && !memSrv9.isEmpty() && !snM9.equals(memSrv9)) continue
if (passM9 == 1 && !memSrv9.isEmpty() && snM9.equals(memSrv9)) continue
if (novaXQ9.size >= 3) break
try {
if (s.id.equals(activeServerId)) continue
var ty: String = if (s.type != null) s.type else ""
if (!ty.equals(getString(R.string.server_xtream))) continue
var b: String = if (s.url != null) s.url.trim() else ""
var us: String = if (s.username != null) s.username else ""
var pw: String = if (s.password != null) s.password else ""
if (b.isEmpty() || us.isEmpty() || pw.isEmpty()) continue
if (!b.startsWith("http")) b = "http://" + b
while (b.endsWith("/")) b = b.substring(0, b.length - 1)
var api: String = b + "/player_api.php?username=" + Uri.encode(us) + "&password=" + Uri.encode(pw) + "&action=get_live_streams&search=" + Uri.encode(nm9)
var con: java.net.HttpURLConnection = java.net.URL(api).openConnection() as java.net.HttpURLConnection
con.setConnectTimeout(7000); con.setReadTimeout(9000); con.setRequestProperty("User-Agent", "RabieTV2/1.0")
try {
var code: Int = con.getResponseCode()
if (code == 200) {
var sb9: java.lang.StringBuilder = java.lang.StringBuilder()
var rd9: java.io.BufferedReader = java.io.BufferedReader(java.io.InputStreamReader(con.getInputStream(), "UTF-8"))
var tot9: Int = 0
while (true) { var ln9: String = rd9.readLine() ?: break; sb9.append(ln9); tot9 += ln9.length; if (tot9 > 3000000) break }
try { rd9.close() } catch (eR9: Exception) {}
var bd: String = sb9.toString()
if (bd.startsWith("[")) {
var arr: org.json.JSONArray = org.json.JSONArray(bd)
var n9: Int = arr.length(); if (n9 > 800) n9 = 800
var bestR: Float = 0f; var bestId: String = ""; var bestN: String = ""
for (i in 0 until n9) {
try {
var o: org.json.JSONObject = arr.getJSONObject(i)
var sid: String = o.optString("stream_id", "")
var cn: String = o.optString("name", "")
if (sid.isEmpty() || cn.isEmpty()) continue
var a1: String = cleanChName(cn).lowercase(); var b1: String = cleanChName(nm9).lowercase()
var r: Float = if (a1.equals(b1)) 1.0f else lcsRatio(a1, b1)
if (r > bestR) { bestR = r; bestId = sid; bestN = cn }
} catch (eJ9: Exception) {}
}
if (bestR >= 0.72f && !bestId.isEmpty()) {
var chX: Ch = Ch()
chX.n = nm9; chX.u = b + "/live/" + Uri.encode(us) + "/" + Uri.encode(pw) + "/" + bestId + ".m3u8"; chX.cmd = chX.u; chX.g = if (s.name != null) s.name else "سرفر ثانٍ"
novaXQ9.add(chX); found++
}
}
}
} catch (eRD9: Exception) {}
try { con.disconnect() } catch (eD9: Exception) {}
} catch (eS9: Exception) {}
}
}
}
} catch (eO9: Exception) {}
runOnUiThread {
try {
novaXbusy9 = false

novaFail9(msg)
} catch (eU9: Exception) {}
}
}.start()
} catch (eX9: Exception) { try { novaXbusy9 = false; novaFail9(msg) } catch (e: Exception) {} }
}

internal fun MainActivity.novaFail9(msg: String) {
try { zapCardHide116() } catch (eZC3: Exception) {}
try {
try { if (isInit_currentCh && getT(currentCh).equals("live") && tryBackupForCurrent()) return } catch (eBF9: Exception) {}
if (novaShadowI9 < novaShadowQ9.size) {
var sh: Ch = novaShadowQ9.get(novaShadowI9)
novaShadowI9++

playNovaPlay(sh, novaPosI9)
return
}
} catch (eSH: Exception) {}
try {
if (!novaXBuilt9) { if (!novaXbusy9) { novaXBuilt9 = true; novaXbusy9 = true; novaBuildCross9(msg) }; return }
if (novaXI9 < novaXQ9.size) {
var xC: Ch = novaXQ9.get(novaXI9)
novaXI9++

try { var mk9: String = cleanChName(if (novaCh9 != null && novaCh9!!.n != null) novaCh9!!.n else ""); if (!mk9.isEmpty() && !xC.g.isEmpty()) { var joM9: org.json.JSONObject = org.json.JSONObject(settingsPref.getString("shadow_mem9", "{}") ?: "{}"); if (joM9.has(mk9) || joM9.length() < 30) { joM9.put(mk9, xC.g); settingsPref.edit().putString("shadow_mem9", joM9.toString()).apply() } } } catch (eM9: Exception) {}
playNovaPlay(xC, novaPosI9)
return
}
} catch (eXH: Exception) {}
try {
novaOn9 = false
novaStopGuard9()
try { novaStartRun9?.let { handler.removeCallbacks(it) } } catch (eX1: Exception) {}
showLoading(false)
var nmF: String = (if (novaCh9 != null && novaCh9!!.n != null) novaCh9!!.n else "")


} catch (eNX: Exception) {}
}

/** create_link جديد — القديم ميت قبل الطلب دائماً · قراءة الرد حرفياً كما في playStalkerLive */
internal fun MainActivity.novaPreload9(anchor: Ch) {
try {
if (stalkerBasePath == null || stalkerBasePath.isEmpty()) return
var lst: MutableList<Ch> = ArrayList<Ch>()
try { for ((_, l2) in catalogueSnapshot136(live)) { if (lst.size >= 2) break; for (x in l2) { var xg: String = x.g ?: ""; var ag: String = anchor.g ?: ""; if (xg == ag && x.n != anchor.n && (x.id != null && !x.id.isEmpty())) { var dup9: Boolean = false; for (z in lst) if (z.n == x.n) dup9 = true; if (!dup9) lst.add(x); if (lst.size >= 2) break } } } } catch (eL9: Exception) {}
for (p9 in lst) {
try {
var cmdP9: String = (if (p9.cmd != null && !p9.cmd!!.isEmpty()) p9.cmd else p9.u) ?: ""
if (cmdP9.isEmpty()) continue
var urlP9: String = stalkerBasePath + "/server/load.php?type=itv&action=create_link&cmd=" + Uri.encode(cmdP9) + "&JsHttpRequest=1-xml"
var rqP9: StringRequest = object : StringRequest(Request.Method.GET, urlP9, Response.Listener<String> { response ->
try {
var realP9: String = ""
var obP9: org.json.JSONObject = org.json.JSONObject(response)
if (obP9.has("js")) { var jsP9: Any = obP9.get("js"); if (jsP9 is String) realP9 = jsP9 as String; else if (jsP9 is org.json.JSONObject) { var joP9: org.json.JSONObject = jsP9 as org.json.JSONObject; realP9 = if (joP9.has("cmd")) joP9.optString("cmd") else "" } }
if (realP9.startsWith("ffmpeg ")) realP9 = realP9.substring(7).trim()
if (!realP9.isEmpty()) { putCachedLink("lv:" + ((if (p9.id != null && !p9.id.isEmpty()) p9.id else cmdP9)), realP9);  }
} catch (eP9: Exception) {}
}, Response.ErrorListener { error -> }) {
override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = java.util.HashMap(stalkerHeaders); h.put("Cookie", stalkerCookie); return h }
}
rqP9.setTag(REQUEST_TAG)
rqP9.setRetryPolicy(DefaultRetryPolicy(15000, 0, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT))
requestQueue.add(rqP9)
} catch (eQ9: Exception) {}
}
} catch (eA9: Exception) {}
}

internal fun MainActivity.novaFetchLink9(c: Ch, quiet: Boolean) {
try {
var sinceG: Long = if (novaClosedAt9 > 0L) System.currentTimeMillis() - novaClosedAt9 else 60001L
if (sinceG < 0L) {
var remG: Long = 60000L - sinceG
try { novaPhase9 = "صبر " + (remG / 1000L) + "ث — السرفر يحرس الاتصال القديم" } catch (ePG: Exception) {}
var myG: Int = novaSeq9
var cG: Ch? = c
handler.postDelayed({ ->
try {
if (myG == novaSeq9 && cG != null) { novaRefillBusy9 = false; novaFetchLink9(cG, true) }
} catch (ePG2: Exception) {}
}, remG + 300L)
return
}
if (!quiet) {
try {
var lkC9: String = (if (c.cmd != null && !c.cmd!!.isEmpty()) c.cmd else c.u) ?: ""
var lk9: String = "lv:" + ((if (c.id != null && !c.id.isEmpty()) c.id else lkC9))
var cu9: String? = getCachedLink(lk9)
if (cu9 != null && !cu9.isEmpty()) {
novaSeq9++
novaRefillBusy9 = false
try { novaPhase9 = "⚡ رابط محضّر مسبقاً — تشغيل فوري" } catch (eP9x: Exception) {}

try {
var realCmd9: String = cu9
var hH9x: String = ""
try { var uu9x: android.net.Uri = android.net.Uri.parse(realCmd9); hH9x = (if (uu9x.host != null) uu9x.host else "") ?: "" } catch (eH9x: Exception) {}
if (hH9x.isEmpty()) hH9x = "الكاش"

novaBuildQueries9(realCmd9)
try { novaPhase9 = "تحضير البث (مصدر 1/" + novaQ9.size + ")" } catch (eP9z: Exception) {}
novaCand9 = 0
novaResolve9()
} catch (e9x: Exception) { novaFail9("كاش غير صالح") }
return
}
} catch (eLK9: Exception) {}
}
var my: Int = ++novaSeq9
novaRefillBusy9 = false
try { novaPhase9 = "طلب رابط من البوابة…" } catch (eP2: Exception) {}
var cmdRaw: String = (if (c.cmd != null && !c.cmd!!.isEmpty()) c.cmd else c.u) ?: ""
var url9: String = stalkerBasePath + "/server/load.php?type=itv&action=create_link&cmd=" + Uri.encode(cmdRaw) + "&JsHttpRequest=1-xml"
var rq: StringRequest = object : StringRequest(Request.Method.GET, url9, Response.Listener<String> { response ->
try {
if (my != novaSeq9) return@Listener
var realCmd: String = ""
var obj: org.json.JSONObject = org.json.JSONObject(response)
if (obj.has("js")) { var js: Any = obj.get("js"); if (js is String) realCmd = js as String; else if (js is org.json.JSONObject) { var jo: org.json.JSONObject = js as org.json.JSONObject; realCmd = if (jo.has("cmd")) jo.optString("cmd") else "" } }
if (realCmd.startsWith("ffmpeg ")) realCmd = realCmd.substring(7).trim()
if (realCmd.isEmpty()) { novaFail9("البوابة لم ترجع رابطاً"); return@Listener }
var hH9: String = ""
try { var uu9: android.net.Uri = android.net.Uri.parse(realCmd); hH9 = (if (uu9.host != null) uu9.host else "") ?: "" } catch (eH9: Exception) {}
if (hH9.isEmpty()) hH9 = "البوابة"
try { putCachedLink("lv:" + ((if (c.id != null && !c.id.isEmpty()) c.id else cmdRaw)), realCmd) } catch (ePC9: Exception) {}
try { handler.postDelayed({ -> try { if (novaOn9 && novaCh9 != null && (novaCh9!!.n == c.n)) novaPreload9(c) } catch (eTR9: Exception) {} }, 5000L) } catch (eTR0: Exception) {}
novaBuildQueries9(realCmd)
try { fetchNovaServerInfo9(realCmd) } catch (eFS9: Exception) {}
try { novaPhase9 = "تحضير البث (مصدر 1/" + novaQ9.size + ")" } catch (eP3: Exception) {}
novaCand9 = 0
novaResolve9()
} catch (e: Exception) { novaFail9("رد بوابة غير مفهوم") }
}, Response.ErrorListener { error -> try { if (my == novaSeq9) novaFail9("فشل طلب البوابة") } catch (eE: Exception) {} }) {
override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = java.util.HashMap(stalkerHeaders); h.put("Cookie", stalkerCookie); return h }
}
rq.setTag(REQUEST_TAG)
rq.setRetryPolicy(DefaultRetryPolicy(20000, 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT))
requestQueue.add(rq)
} catch (eNL: Exception) { novaFail9("خطأ طلب الرابط") }
}

/** macPlayQueries حرفياً: الأصلي أولاً · البديل m3u8 آخراً (لا يبدأ بالبديل أبداً) */
internal fun MainActivity.fetchNovaServerInfo9(realCmd: String) {
try {
if (novaHiddenHost9.isNotEmpty()) return
var m: kotlin.text.MatchResult? = Regex("/live/([^/]+)/([^/]+)/").find(realCmd)
if (m == null) return
var user: String = m.groupValues[1]
var pass: String = m.groupValues[2]
var origin: String = realCmd.substringAfter("://").substringBefore('/')
var url: String = "http://" + origin + "/player_api.php?username=" + Uri.encode(user) + "&password=" + Uri.encode(pass)
var rq: StringRequest = object : StringRequest(Request.Method.GET, url, Response.Listener<String> { response ->
try {
var o: org.json.JSONObject = org.json.JSONObject(response)
var si: org.json.JSONObject? = o.optJSONObject("server_info")
if (si != null) {
var su: String = si.optString("url", "")
var sp: Int = si.optInt("port", 0)
if (su.isNotEmpty() && sp > 0) {
var cand: String = su + ":" + sp
if (cand != origin && !cand.startsWith("192.168")) novaHiddenHost9 = cand
}
}
var ui: org.json.JSONObject? = o.optJSONObject("user_info")
if (ui != null) { var ed: Long = ui.optLong("exp_date", 0L); if (ed > 0) novaExpStr9 = ed }
} catch (e2: Exception) {}
}, Response.ErrorListener { }) { override fun getHeaders(): Map<String, String> { var h: MutableMap<String, String> = HashMap(stalkerHeaders); h.put("Cookie", stalkerCookie); return h } }
rq.setRetryPolicy(DefaultRetryPolicy(8000, 0, 1f))
rq.setTag(REQUEST_TAG)
requestQueue.add(rq)
} catch (e: Exception) {}
}

internal fun MainActivity.buildShadow9(c: Ch) {
try {
var nm: String = c.n ?: return
var pre: String = nm.uppercase(java.util.Locale.US)
var idxD: Int = -1
var i: Int = pre.length - 1
while (i >= 0) { var ch: Char = pre[i]; if (ch in '0'..'9') { idxD = i } else if (idxD >= 0) { break }; i-- }
if (idxD <= 0) return
var fam: String = pre.substring(0, idxD).trim()
if (fam.length < 4) return
if (fam == novaShadowFam9 && novaShadowQ9.size > 0) return
novaShadowFam9 = fam
novaShadowQ9.clear()
novaShadowI9 = 0
try {
for ((_, lst) in catalogueSnapshot136(live)) {
for (x in lst) {
if (novaShadowQ9.size >= 3) break
var xn: String = x.n ?: continue
var xu: String = xn.uppercase(java.util.Locale.US)
if (xu == pre) continue
if (xu.startsWith(fam) && x.u != null && !x.u.isEmpty()) {
var dup: Boolean = false
for (s in novaShadowQ9) if (s.n == x.n) dup = true
if (!dup) novaShadowQ9.add(x)
}
}
}
} catch (eS2: Exception) {}
try {
if (novaShadowQ9.size == 0) {
for ((_, lst) in catalogueSnapshot136(live)) {
for (x in lst) {
if (novaShadowQ9.size >= 3) break
var xg: String = x.g ?: ""
if (xg == c.g && x.n != c.n && x.u != null && !x.u.isEmpty()) {
var dup2: Boolean = false
for (s in novaShadowQ9) if (s.n == x.n) dup2 = true
if (!dup2) novaShadowQ9.add(x)
}
}
}
}
} catch (eG9: Exception) {}
} catch (eS1: Exception) {}
}

internal fun MainActivity.novaBuildQueries9(cmd: String) {
try {
novaQ9.clear()
novaQ9.add(cmd)
var alt: String = swapStreamFmt(cmd)
if (alt != null && !alt.isEmpty() && alt != cmd) novaQ9.add(alt)
try {
if (cmd.startsWith("http://")) {
var au: String = cmd.substring(7)
var sl: Int = au.indexOf('/')
var hp: String = if (sl >= 0) au.substring(0, sl) else au
var rest: String = if (sl >= 0) au.substring(sl) else ""
var cl: Int = hp.lastIndexOf(':')
var bare: String = if (cl > 0) hp.substring(0, cl) else hp
var h2: String = "https://" + bare + rest
if (h2 != cmd && novaQ9.indexOf(h2) < 0) novaQ9.add(h2)
}
} catch (eV1: Exception) {}
try {
if (novaHiddenHost9.isNotEmpty()) {
var h3: String = cmd.replaceFirst(Regex("^https?://[^/]+/"), "http://" + novaHiddenHost9 + "/")
if (h3 != cmd && novaQ9.indexOf(h3) < 0) novaQ9.add(h3)
}
} catch (eV2: Exception) {}
} catch (eBQ: Exception) {}
}

/** armStartWatch حرفياً: 25ث · خامل ⇒ المصدر التالي · غير ذلك انتظار 15ث */
internal fun MainActivity.novaArmStartWatch9() {
try { novaStartRun9?.let { handler.removeCallbacks(it) } } catch (eS0: Exception) {}
var my: Int = novaSeq9
var r: Runnable = object : Runnable {
public override fun run() {
try {
if (my != novaSeq9 || isFinishing || isDestroyed) return
if (novaStarted9) return
var st: Int = try { exoPlayer!!.getPlaybackState() } catch (eS2: Exception) { -1 }
if (st != androidx.media3.common.Player.STATE_IDLE && st != androidx.media3.common.Player.STATE_ENDED) { handler.postDelayed(this, 15000); return }
if (novaCand9 + 1 < novaQ9.size) { novaCand9++; novaResolve9(); return }
handler.postDelayed(this, 20000)
} catch (eS3: Exception) {}
}
}
novaStartRun9 = r
handler.postDelayed(r, 25000)
}

/** liveGuard حرفياً: تجميع >12ث ⇒ سلّم · وقوف >3.5ث ⇒ قفزة حافة ×2 ثم سلّم · جاهز-لا-يعمل ⇒ استئناف · مخزن منخفض ⇒ refill */
internal fun MainActivity.novaArmGuard9() {
try {
if (novaGuardOn9) return
novaGuardOn9 = true
var r: Runnable = object : Runnable {
public override fun run() {
try {
if (!novaGuardOn9) return
if(primaryLive151()){handler.postDelayed(this,1000);return}
var p: androidx.media3.exoplayer.ExoPlayer? = exoPlayer
var c: Ch? = novaCh9
var now: Long = System.currentTimeMillis()
if (p == null || c == null || !novaOn9) { handler.postDelayed(this, 1000); return }
try { if (now < switchQuietUntil) { handler.postDelayed(this, 1000); return } } catch (eG0: Exception) {}
try {
if (pictureFrozen135() && recoverLive135()) { handler.postDelayed(this, 1000); return }
var st: Int = p.getPlaybackState()
if (st == androidx.media3.common.Player.STATE_BUFFERING) {
if (novaBufFrom9 == 0L) novaBufFrom9 = now
else if (now - novaBufFrom9 > 12000L) { novaBufFrom9 = 0L; if (!recoverLive135()) novaRecover9("تجميع طويل") }
} else novaBufFrom9 = 0L
if (st == androidx.media3.common.Player.STATE_READY && p.isPlaying()) {
var pos: Long = try { p.getCurrentPosition() } catch (eG1: Exception) { 0L }
if (pos != novaPosVal9) { novaPosVal9 = pos; novaPosAt9 = now }
else if (novaPosAt9 != 0L && now - novaPosAt9 > 3500L) {
novaPosAt9 = 0L
if (recoverLive135()) { handler.postDelayed(this, 1000); return }
if (novaJumpN9 < 2 && now - novaJumpAt9 > 15000L) {
novaJumpN9++; novaJumpAt9 = now
try {
var tgt: Long = p.getBufferedPosition() - 1200L
if (tgt < 0) tgt = 0
p.seekTo(tgt); p.setPlayWhenReady(true); p.play()
} catch (eG2: Exception) {}
} else { novaJumpN9 = 0; novaRecover9("الصورة واقفة") }
}
} else if (st == androidx.media3.common.Player.STATE_READY && !p.isPlaying()) {
if (novaPosAt9 == 0L) { novaPosAt9 = now; novaPosVal9 = -2 }
else if (novaPosVal9 == -2L && now - novaPosAt9 > 3500L) {
novaPosVal9 = -1; novaPosAt9 = 0L
try { p.setPlayWhenReady(true); p.play() } catch (eG3: Exception) {}
}
} else novaPosVal9 = -1
try {
if (st == androidx.media3.common.Player.STATE_READY && p.isPlaying()) {
var buf: Long = p.getBufferedPosition() - p.getCurrentPosition()
if (buf < 4000L && novaRefillN9 < 3 && novaPosAt9 > 0L && now - novaPosAt9 > 2500L) { novaRefill9("المخزن على وشك النفاد") }
}
} catch (eG4: Exception) {}
} catch (eG5: Exception) {}
handler.postDelayed(this, 1000)
} catch (eGR: Exception) {}
}
}
handler.postDelayed(r, 1000)
} catch (eGA: Exception) {}
}

internal fun MainActivity.novaStopGuard9() { try { novaGuardOn9 = false } catch (eG6: Exception) {} }

/** playNovaPlay — الباب الواحد: إيقاف كامل (القديم ميت) ⇒ create_link جديد ⇒ قائمة مصادر ⇒ تشغيل */
fun MainActivity.playNovaPlay(c: Ch, pos: Int) {
try {
if (stalkerBasePath == null || stalkerBasePath.isEmpty()) { playChannel(c, pos, false); return }
var cmdRaw: String = (if (c.cmd != null && !c.cmd!!.isEmpty()) c.cmd else c.u) ?: ""
if (cmdRaw.isEmpty()) { playChannel(c, pos, false); return }

novaOn9 = true
novaSeq9++
try { novaXQ9.clear(); novaXI9 = 0; novaXBuilt9 = false; novaXbusy9 = false } catch (eXR0: Exception) {}
novaStarted9 = false
novaQuick9 = 0; novaRefillN9 = 0; novaJumpN9 = 0; novaRenewed9 = false; novaCand9 = 0; novaPend9 = -1; novaStallStep9 = 0; novaRecoverBusy9 = false; novaRetryN9 = 0
novaBufFrom9 = 0; novaPosVal9 = -1; novaPosAt9 = 0
novaCh9 = c
novaPosI9 = pos
try {
novaPhase9 = "بدء تشغيل: " + (if (c.n != null) c.n else "")
currentCh = c
sideExpandId = null
lastPlayedChannelId = c.id
addToWatchHistory(c)
updateFloatingPermanent()
updateInfoPanel(c)
if (isInit_fullChLogo) Glide.with(this).load(c.l).placeholder(R.drawable.app_logo).error(R.drawable.app_logo).into(fullChLogo)
updateFavIcon()
updateFavPanelButton()
} catch (eLB9: Exception) {}
try { buildShadow9(c) } catch (eBSh: Exception) {}
try {
if (novaExpStr9 > 0L) {
var days: Long = (novaExpStr9 - System.currentTimeMillis()) / 86400000L
if (days < 7L) { try { Toast.makeText(this@playNovaPlay, "🔔 اشتراك السيرفر ينتهي بعد " + days + " يوم", Toast.LENGTH_LONG).show() } catch (eEX9: Exception) {} }
}
} catch (eEX0: Exception) {}
try { switchQuietUntil = System.currentTimeMillis() + 2500L } catch (eP9: Exception) {}
novaStopAll9()
showLoading(true)
var myP: Int = novaSeq9
try { if (myP == novaSeq9) novaFetchLink9(c, false) } catch (ePD9: Exception) {}
} catch (ePN: Exception) { try { novaOn9 = false } catch (ePN2: Exception) {} }
}
