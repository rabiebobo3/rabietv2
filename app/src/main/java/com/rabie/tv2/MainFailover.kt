package com.rabie.tv2
import android.content.Context.MODE_PRIVATE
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
// MainFailover.kt — السيرفرات الاحتياطية والتحويل عند الفشل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainActivity.probeServer(sv: Server?): Boolean { try { if (sv == null) return false; var u0: String = sv.url ?: return false; if (u0.trim().isEmpty()) return false; var isMac: Boolean = sv.type != null && sv.type!!.equals(getString(R.string.server_mac)); var isM3u: Boolean = sv.type != null && sv.type!!.equals(getString(R.string.server_m3u)); var b: String = u0.trim(); var probeUrl: String
if (isMac) { if (!b.endsWith("/")) b += "/"; probeUrl = b + "portal.php?type=stb&action=handshake&JsHttpRequest=1-xml" } else if (isM3u) { probeUrl = b } else { if (!b.endsWith("/")) b += "/"; probeUrl = b + "player_api.php?username=" + java.net.URLEncoder.encode(if (sv.username != null) sv.username else "", "UTF-8") + "&password=" + java.net.URLEncoder.encode(if (sv.password != null) sv.password else "", "UTF-8") }
var conn: java.net.HttpURLConnection = java.net.URL(probeUrl).openConnection() as java.net.HttpURLConnection; conn.setConnectTimeout(30000); conn.setReadTimeout(30000); conn.setRequestMethod("GET"); conn.setInstanceFollowRedirects(true); conn.setRequestProperty("User-Agent", "Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/533.3 (KHTML, like Gecko) MAG200 stbapp ver: 2 rev: 250 Safari/533.3")
if (isMac) { var pMac: String = (if (sv.mac != null) sv.mac.trim() else ""); if (pMac.isEmpty()) pMac = "00:1A:79:00:00:00"; conn.setRequestProperty("Cookie", "mac=" + pMac + "; stb_lang=en; timezone=Africa/Algiers"); conn.setRequestProperty("X-User-Agent", "Model: MAG250; Link: WiFi") }
var code: Int = conn.getResponseCode()
if (isMac) return code in 200..399
var body: String = try { conn.getInputStream().bufferedReader().use { val prefix135 = CharArray(32768); val n135 = it.read(prefix135); if (n135 > 0) String(prefix135, 0, n135) else "" }.also { conn.disconnect() } } catch (eX: Exception) { "" }
if (isM3u) return code in 200..399 && body.length > 20
return code in 200..399 && (body.contains("\"auth\":true") || body.contains("\"auth\": 1") || body.contains("\"auth\":1") || (!body.contains("\"auth\"") && body.length > 40)) } catch (e: Exception) { return false } }

internal fun MainActivity.panelAltIds(): MutableList<String> { try { var uid: String = getSharedPreferences("fb_session", MODE_PRIVATE).getString("username", "") ?: ""; if (uid.isEmpty()) return ArrayList(); var jn: String = java.net.URL("https://rabiepro-bb7e9-default-rtdb.firebaseio.com/users/" + java.net.URLEncoder.encode(uid, "UTF-8") + "/servers.json").readText(); var out: MutableList<String> = ArrayList(); if (jn != null && !jn.equals("null")) { var v: String = jn.replace("\"", "").trim(); for (x in v.split(",")) { var t: String = x.trim(); if (!t.isEmpty()) out.add(t) } }; return out } catch (e: Exception) { return ArrayList() } }

internal fun MainActivity.serverByIdLive(id: String): Server? { try { for (x in getServersList()) if (x.id.equals(id)) return x; var jn: String = java.net.URL("https://rabiepro-bb7e9-default-rtdb.firebaseio.com/servers/" + java.net.URLEncoder.encode(id, "UTF-8") + ".json").readText(); if (jn == null || jn.equals("null")) return null; var jo: org.json.JSONObject = org.json.JSONObject(jn); var s3: Server = Server(); s3.id = id; s3.name = jo.optString("name", id); s3.url = jo.optString("url", ""); s3.username = jo.optString("username", ""); s3.password = jo.optString("password", ""); s3.mac = jo.optString("mac", ""); if (s3.url.isEmpty()) s3.url = jo.optString("portal", ""); var t: String = jo.optString("type", "xtream"); s3.type = (if (t.equals("mac")) getString(R.string.server_mac) else (if (t.equals("m3u")) getString(R.string.server_m3u) else getString(R.string.server_xtream))); return s3 } catch (e: Exception) { return null } }

internal fun MainActivity.inlinePanelServer(raw: String) { try { if (!raw.contains("://")) return; var host: String = raw.replace("https://","").replace("http://","").split("/").get(0); var s3: Server = Server(); s3.id = "panel_" + raw.hashCode().toString().replace("-","n"); s3.name = host; s3.url = raw; s3.type = getString(R.string.server_xtream); var lst: MutableList<Server> = getServersList(); var dup: Boolean = false; for (x in lst) if (x.id.equals(s3.id)) dup = true; if (!dup) { lst.add(s3); saveServersList(lst) }; var ord2: MutableList<Server> = ArrayList(); for (s4 in failoverServers) ord2.add(s4); for (s4 in getServersList()) if (s4.id.equals(s3.id) && !ord2.contains(s4)) ord2.add(s4); failoverServers = ord2; addDebug("Panel inline: " + host) } catch (e: Exception) {} }

internal fun MainActivity.backupAddUrl116(uE: String?) {
    try { if (uE != null && uE.startsWith("http") && !backupUrls116.contains(uE)) backupUrls116.add(uE) } catch (eA16: Exception) {}
}

internal fun MainActivity.processBackupSnap116(snapB: com.google.firebase.database.DataSnapshot) {
    try {
        for (secS in snapB.children) {
            for (chS in secS.children) {
                try {
                    var keysB: StringBuilder = StringBuilder()
                    keysB.append(normN116(chS.key ?: "")).append("|")
                    var nmF: String? = chS.child("name").getValue(String::class.java); if (nmF != null) keysB.append(normN116(nmF)).append("|")
                    var alF: String? = chS.child("alt").getValue(String::class.java); if (alF != null) { for (alP in alF.split("|", ",", "،")) keysB.append(normN116(alP)).append("|") }
                    if (keysB.toString().contains("|" + backupName116 + "|") || keysB.toString().startsWith(backupName116 + "|")) {
                        var lkS = chS.child("links")
                        if (lkS.exists()) { for (lS in lkS.children) { var uE: String? = lS.child("url").getValue(String::class.java); if (uE == null) uE = lS.getValue(String::class.java); backupAddUrl116(uE) } }
                    }
                } catch (eC11: Exception) {}
            }
        }
    } catch (eP11: Exception) {}
}

internal fun MainActivity.processRescueSnap116(snapR: com.google.firebase.database.DataSnapshot) {
    try {
        for (secS in snapR.children) {
            for (chS in secS.children) {
                try {
                    var keysR: StringBuilder = StringBuilder()
                    keysR.append(normN116(chS.key ?: "")).append("|")
                    var nmR: String? = chS.child("name").getValue(String::class.java); if (nmR != null) keysR.append(normN116(nmR)).append("|")
                    var alR: String? = chS.child("aliases").getValue(String::class.java); if (alR != null) { for (alP in RescueNames136.aliases(alR)) keysR.append(normN116(alP)).append("|") }
                    if (keysR.toString().contains("|" + backupName116 + "|") || keysR.toString().startsWith(backupName116 + "|")) {
                        for (lkK in arrayOf("l1", "l2", "l3", "l4")) { var uR: String? = chS.child(lkK).getValue(String::class.java); backupAddUrl116(uR) }
                    }
                } catch (eC12: Exception) {}
            }
        }
    } catch (eP13: Exception) {}
}

internal fun MainActivity.tryBackupForCurrent(): Boolean {
    if(primaryLive151() && !liveGate151.sent){signalLive151();return true}
    if (!isInit_currentCh || getT(currentCh) != "live") return false
    val name = currentCh.n ?: return false
    if (name.isBlank()) return false
    val key = liveKey136()
    if (backupRequestKey136 != key) {
        backupRequestGeneration136++
        backupRequestKey136 = key
        backupBusy116 = false
        backupName116 = normN116(name)
        backupIdx116 = 0; backupUrls116.clear()
        rescuePlaybackUrl135 = ""; rescuePlaybackKey135 = ""
    }
    if (backupBusy116) return true
    if (backupIdx116 < backupUrls116.size) { playBackupAt116(); return true }
    if (backupUrls116.isNotEmpty()) {
        addDebug("Rescue136: all matched rescue links attempted")
        rescuePlaybackUrl135 = ""; rescuePlaybackKey135 = ""
        return false
    }
    backupBusy116 = true
    val generation = ++backupRequestGeneration136
    val done = java.util.concurrent.atomic.AtomicBoolean(false)
    var remaining = 2
    val fromPanel = java.util.ArrayList<String>()
    val fromLegacy = java.util.ArrayList<String>()
    fun valid(): Boolean = !isFinishing && isInit_currentCh &&
        key == liveKey136() && generation == backupRequestGeneration136
    fun finish() {
        if (!valid() || !done.compareAndSet(false, true)) return
        backupBusy116 = false
        backupUrls116.clear()
        for (url in fromPanel + fromLegacy) backupAddUrl116(url)
        addDebug("Rescue136: panel=" + fromPanel.size + "; legacy=" + fromLegacy.size + "; unique=" + backupUrls116.size)
        if (backupUrls116.isNotEmpty()) playBackupAt116()
        else {
            addDebug("Rescue136: no matching accessible links for " + name)
            if(primaryLive151() && liveGate151.sent){liveGate151.recovered();liveRetry151=false;val now=android.os.SystemClock.elapsedRealtime();liveSelectedAt151=now;liveProgressAt151=now}
            handler.postDelayed({ if (valid()) reprepareCurrent() }, 2000L)
        }
    }
    fun complete(snapshot: com.google.firebase.database.DataSnapshot?, panel: Boolean) {
        if (!valid() || done.get()) return
        if (snapshot != null) {
            // Existing parsers preserve the panel and legacy data shapes.
            backupUrls116.clear()
            if (panel) processRescueSnap116(snapshot) else processBackupSnap116(snapshot)
            (if (panel) fromPanel else fromLegacy).addAll(backupUrls116)
            backupUrls116.clear()
        }
        remaining--
        if (remaining == 0) finish()
    }
    addDebug("Rescue136: fetching both rescue sources for " + name)
    val db = com.google.firebase.database.FirebaseDatabase.getInstance()
    db.getReference("rescue/channels").get()
        .addOnSuccessListener { complete(it, true) }
        .addOnFailureListener { addDebug("Rescue136: panel fetch failed " + it.javaClass.simpleName); complete(null, true) }
    db.getReference("backup_links").get()
        .addOnSuccessListener { complete(it, false) }
        .addOnFailureListener { addDebug("Rescue136: legacy fetch failed " + it.javaClass.simpleName); complete(null, false) }
    handler.postDelayed({ if (valid() && !done.get()) { addDebug("Rescue136: fetch timeout"); finish() } }, 10000L)
    return true
}

internal fun MainActivity.playBackupAt116() {
    try {
        if (backupIdx116 >= backupUrls116.size) { ; backupUrls116.clear(); backupIdx116 = 0; return }
        var uB: String = backupUrls116.get(backupIdx116); backupIdx116++
        var bc: Ch = Ch()
        bc.n = currentCh.n; bc.u = uB; bc.cmd = uB; bc.g = currentCh.g; bc.l = currentCh.l
        bc.id = currentCh.id; bc.pid = currentCh.pid; bc.isF = currentCh.isF; bc.streamType = currentCh.streamType
        showLoading(true)
        rescuePlaybackUrl135 = uB
        rescuePlaybackKey135 = currentCh.id + "|" + currentCh.n
        // Invalidate pending MAC resolutions/retries before playing a direct rescue URL.
        novaSeq9++
        novaOn9 = false; novaStopGuard9()
        novaStartRun9?.let { handler.removeCallbacks(it) }
        try { novaPendPlayer9?.release(); novaPendPlayer9 = null } catch (e: Exception) {}
        addDebug("Rescue136: attempting link " + backupIdx116 + "/" + backupUrls116.size)
        prepareSmart(uB, 0)
        if (stayFull || (isInit_fullCont && fullCont.visibility == View.VISIBLE)) fullPV.player = exoPlayer else smallPV.player = exoPlayer
    } catch (eP12: Exception) {}
}

internal fun MainActivity.loadFailoverServers() {
try {
// قاعدة جديدة: البدائل = ما يحدده الإدارك للمشترك في لوحته فقط (users/{u}/servers).
// السرفرات المحفوظة محلياً لا تدخل في التبديل تلقائياً.
var all: MutableList<Server> = getServersList()
var ordered: MutableList<Server> = ArrayList()
for (s in all) if (s.id.equals(activeServerId)) ordered.add(s);
failoverServers = ordered;
failoverIdx = 0;
for (i in 0 until ordered.size) if (ordered.get(i).id.equals(activeServerId)) failoverIdx = i;
// قائمة المشترك من Firebase (أولوية أعلى — هو من يرتب سيرفرات مشتركيه)
try {
var uid: String = getSharedPreferences("fb_session", MODE_PRIVATE).getString("username", "") ?: ""
if (!uid.isEmpty()) {
var ref = com.google.firebase.database.FirebaseDatabase.getInstance().getReference("users").child(uid).child("servers")
ref.get().addOnSuccessListener({ snap ->
try {
var v: String = (if (snap.getValue() != null) snap.getValue().toString() else "")
if (v.isEmpty()) settingsPref.edit().putString("assigned_ids", "").apply()
if (!v.isEmpty()) {
var ids: MutableList<String> = ArrayList()
for (x in v.split(",")) ids.add(x.trim());
ids.removeAll { it.isEmpty() }
var srvRef = com.google.firebase.database.FirebaseDatabase.getInstance().getReference("servers")
for (id in ids) {
if (id.isEmpty()) continue;
var exists: Boolean = false
for (s2 in failoverServers) if (s2.id.equals(id)) { exists = true; break }
if (!exists) {
srvRef.child(id).get().addOnSuccessListener({ ss ->
try {
var m: java.util.Map<String, Any> = ss.getValue() as java.util.Map<String, Any>
if (m != null) {
var s3: Server = Server()
s3.id = id;
s3.name = (if (m.get("name") != null) m.get("name").toString() else id);
s3.url = (if (m.get("url") != null) m.get("url").toString() else "");
s3.username = (if (m.get("username") != null) m.get("username").toString() else "");
s3.password = (if (m.get("password") != null) m.get("password").toString() else "");
s3.mac = (if (m.get("mac") != null) m.get("mac").toString() else "");
if (s3.url.isEmpty() && m.get("portal") != null) s3.url = m.get("portal").toString(); // البوابة من لوحة الإدارة = الرابط
var t: String = (if (m.get("type") != null) m.get("type").toString() else "xtream");
s3.type = (if (t.equals("mac")) getString(R.string.server_mac) else (if (t.equals("m3u")) getString(R.string.server_m3u) else getString(R.string.server_xtream)));
var list: MutableList<Server> = getServersList()
var dup: Boolean = false
for (x in list) if (x.id.equals(id)) { dup = true; break }
if (!dup) { list.add(s3); saveServersList(list); }
var ord2: MutableList<Server> = ArrayList()
var latest: MutableList<Server> = getServersList()
for (x in ids) { for (s4 in latest) if (s4.id.equals(x) && !ord2.contains(s4)) ord2.add(s4); }
// صارم: قائمة المشترك فقط — لا سرفرات أخرى أبداً
if (!latest.isEmpty()) { var keep: MutableList<Server> = ArrayList(); for (s5 in ord2) keep.add(s5); ord2 = keep }
failoverServers = ord2;
var csvA: String = ""; for (iA in 0 until ids.size) { if (iA > 0) csvA += ","; csvA += ids.get(iA) }; settingsPref.edit().putString("assigned_ids", csvA).apply()
for (i2 in 0 until ord2.size) if (ord2.get(i2).id.equals(activeServerId)) failoverIdx = i2;
var inA: Boolean = false; for (s6 in ord2) if (s6.id.equals(activeServerId)) { inA = true; break }
if (!ord2.isEmpty() && !inA) { var first: Server = ord2.get(0); activeServerId = first.id; serverPref.edit().putString("active_server", activeServerId).apply(); var allS: MutableList<Server> = getServersList(); for (x in allS) x.isActive = (if (x.id.equals(activeServerId)) "1" else "0"); saveServersList(allS); failoverIdx = 0; forceReload = true; addDebug("🔒 الالتزام بسرفر الحساب: " + first.name); try { loadData() } catch (eL9: Exception) {} }
addDebug("Failover list: " + ord2.size + " servers")
} else inlinePanelServer(id);
} catch (e: Exception) {}
}).addOnFailureListener({ e -> inlinePanelServer(id) })
}
}
}
} catch (e: Exception) {}
}).addOnFailureListener({ e -> })
}
} catch (e: Exception) {}
} catch (e: Exception) {}
}

internal fun MainActivity.failoverNext(reason: String) {
if(refreshActive151){finishRefresh151(false);return}
try {
if (failoverBusy) return;
try { if (isInit_currentCh && getT(currentCh).equals("live") && tryBackupForCurrent()) return } catch (eB22: Exception) {}
try { oldFailN9++ } catch (eOF9: Exception) {}
if (System.currentTimeMillis() < switchQuietUntil) return;
if (failoverEarliestAt > 0 && System.currentTimeMillis() < failoverEarliestAt) return;
failoverEarliestAt = System.currentTimeMillis() + 60000L

reprepareCurrent()
} catch (e: Exception) {}
}

internal fun MainActivity.failoverTo(idx: Int, label: String) {
try {
if (failoverBusy || idx < 0 || idx >= failoverServers.size) return;
var target: Server = failoverServers.get(idx)
failoverSilent = true;
// تحصين: السيرفر يجب أن يكون له عنوان حقيقي (رابط أو بوابة أو ملف) — وإلا اقفز للتالي
var tHost: String = (if (target.url != null) target.url.trim() else "")
var tMac: String = (if (target.mac != null) target.mac.trim() else "")
var tFile: String = (if (target.filePath != null) target.filePath.trim() else "")
if (tHost.isEmpty() && tMac.isEmpty() && tFile.isEmpty()) {

var nxt: Int = idx + 1
if (nxt >= failoverServers.size) { Toast.makeText(this, "⚠️ لا يوجد سيرفر بديل صالح — كلهم بلا عنوان", Toast.LENGTH_LONG).show(); return; }
failoverTo(nxt, label); return;
}
if (target.id.equals(activeServerId)) return;
failoverBusy = true;
stallCount = 0;
var sName: String = ""; var sType: String = ""; var sPos: Long = 0
try { if (isInit_currentCh) { sName = currentCh.n; sType = getT(currentCh); if (exoPlayer != null) sPos = exoPlayer!!.getCurrentPosition(); } } catch (e: Exception) {}
try { if (exoPlayer != null) exoPlayer!!.stop(); } catch (e: Exception) {}
try { clearLinkCache(); } catch (e: Exception) {}
try { requestQueue.cancelAll(REQUEST_TAG); } catch (e: Exception) {}
try { stalkerToken = ""; stalkerCookie = ""; stalkerBasePath = ""; stalkerHeaders.clear(); stalkerGenres.clear(); stalkerMovieCategories.clear(); stalkerSeriesCategories.clear(); } catch (e: Exception) {}
// صامت: لا أي كتابة على الشاشة أثناء التبديل التلقائي
forceReload = true; loadedThisSession = false; skipSmartCacheOnce = true; // جلب حقيقي من السيرفر الجديد — بلا تخزين ذكي عند التبديل
try { if ((target.url == null || target.url!!.trim().isEmpty()) && target.mac != null && !target.mac!!.trim().isEmpty()) { var allS: MutableList<Server> = getServersList(); for (sx in allS) if (sx.id.equals(target.id)) { target.url = sx.url; break } } } catch (e: Exception) {}
activateServer(target, null);
failoverIdx = idx;
var waited: Int = 0
var poll = object : Runnable {
 public override fun run() {
var size: Int = 0
try { synchronized(database) { size = database.size } } catch (e: Exception) {}
if (size > 3) { failoverBusy = false; if (!sName.isEmpty()) replayOnFailover(sName, sType, sPos); failoverSilent = false; }
else if (waited >= 40) { failoverBusy = false; if (!sName.isEmpty()) { if (failoverSilent) { failoverNext("البديل لا يعطي محتوى"); } else { replayOnFailover(sName, sType, sPos); } }; if (!failoverBusy) { failoverSilent = false; }; }
else { waited++; handler.postDelayed(this, 1000); }
}
};
handler.postDelayed(poll, 2500);
} catch (e: Exception) { failoverBusy = false; }
}

internal fun MainActivity.replayOnFailover(name: String, type: String, pos: Long) {
try {
var normS: String = name.toLowerCase().replace(" ", "").replace("|", "")
var best: Ch? = null
synchronized(database) {
for (c in databaseSnapshot136()) { if (c.isDeleted || !getT(c).equals(type)) continue; var n: String = c.n.toLowerCase().replace(" ", "").replace("|", ""); if (n.equals(normS)) { best = c; break } }
if (best == null) { for (c in databaseSnapshot136()) { if (c.isDeleted || !getT(c).equals(type)) continue; var n: String = c.n.toLowerCase().replace(" ", "").replace("|", ""); if ((!n.isEmpty() && (n.contains(normS) || normS.contains(n)))) { best = c; break } } }
}
if (best != null) {  actuallyPlayChannel(best!!, -1, false, pos); }
else { failoverNext("القناة غير موجودة على البديل"); }
} catch (e: Exception) {}
}

// 📡 قنوات MAC المباشرة: طلب create_link إلزامي (روابط البوابات الصارمة موقّعة لحظياً)
internal fun MainActivity.stalkerFallback(c: Ch, pos: Int, doubleClick: Boolean) { try { var fb: String = (if (c.cmd != null && !c.cmd!!.isEmpty()) c.cmd else c.u) ?: ""; if (fb.startsWith("ffmpeg ")) fb = fb.substring(7).trim(); if (fb.startsWith("http")) { var pc: Ch = Ch(); pc.n = c.n; pc.u = fb; pc.cmd = c.cmd; pc.g = c.g; pc.l = c.l; pc.id = c.id; pc.pid = c.pid; pc.isF = c.isF; pc.streamType = c.streamType; pc.streamId = c.streamId; playChannel(pc, pos, doubleClick) } else { try { Toast.makeText(this, "⏳ البوابة لم تجهز رابط القناة — أعد المحاولة", Toast.LENGTH_SHORT).show() } catch (eT9: Exception) {}; try { showLoading(false) } catch (eL9: Exception) {} } } catch (e9: Exception) {} }
