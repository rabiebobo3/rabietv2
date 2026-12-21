package com.rabie.tv2.features.sources.servers

import android.content.Context.MODE_PRIVATE;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import androidx.appcompat.app.AlertDialog;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.FirebaseDatabase;
import com.rabie.tv2.features.login.LoginActivity

import com.rabie.tv2.features.sources.binding.MainServersScope191

import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.domain.model.ServerRecord as Server;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import org.json.JSONArray;
import org.json.JSONObject;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.core.common.ui.PremiumDialogBuilder152
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.domain.sources.ServerRepository
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.features.sources.m3u.*
import com.rabie.tv2.presentation.adapters.*
import com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191
import com.rabie.tv2.core.settings.SettingsFeatureAccess191
// ═══════════════════════════════════════════════════════════════════
// MainServers.kt — إدارة السيرفرات: القائمة، السحابة، الفحص، الحساب
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════



// === SMART CACHE SYSTEM ===
internal fun MainServersScope191.exportHomeSummary() {
try {
Thread(object : Runnable { public override fun run() {
try {
var arrL: org.json.JSONArray = org.json.JSONArray(); var arrM: org.json.JSONArray = org.json.JSONArray(); var arrS: org.json.JSONArray = org.json.JSONArray()
synchronized (catalogueStore191.database) {
for (c in databaseSnapshot136()) {
if (c.isDeleted || c.n == null || c.n.isEmpty() || c.pid == null || !c.pid.equals("root")) continue;
var st: String = (if (c.streamType == null) "" else c.streamType)
var isSerie: Boolean = "1".equals(c.isF) || "series".equals(st) || "season".equals(st)
var t: String
if (isSerie) { t = "series" } else if ("movie".equals(st)) { t = "movie" } else { t = "live" }
if (t.equals("live") && arrL.length() >= 60) continue;
if (t.equals("movie") && arrM.length() >= 60) continue;
if (t.equals("series") && arrS.length() >= 60) continue;
var o: org.json.JSONObject = org.json.JSONObject()
o.put("n", c.n); o.put("l", (if (c.l == null) "" else c.l)); o.put("g", (if (c.g == null) "" else c.g)); o.put("st", t)
if (t.equals("live")) arrL.put(o); else if (t.equals("movie")) arrM.put(o); else arrS.put(o)
}
}
var root: org.json.JSONObject = org.json.JSONObject()
root.put("live", arrL); root.put("movie", arrM); root.put("series", arrS)
root.put("ts", System.currentTimeMillis())
var f: java.io.File = java.io.File(getFilesDir(), "home_summary.json")
var fos: java.io.FileOutputStream = java.io.FileOutputStream(f)
fos.write(root.toString().toByteArray()); fos.close()
} catch (t0: Throwable) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(t0) }
} }).start();
} catch (e: Throwable) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}

internal fun MainServersScope191.pingUrl(u: String): Int {
try {
var uu: String = u; var qi: Int = uu.indexOf('?'); if (qi > 0) uu = uu.substring(0, qi);
var conn: java.net.HttpURLConnection = (java.net.URL(uu).openConnection() as java.net.HttpURLConnection);
conn.setRequestMethod("GET"); conn.setConnectTimeout(4000); conn.setReadTimeout(4000); conn.setInstanceFollowRedirects(true);
var t0: Long = System.currentTimeMillis();
var code: Int = conn.getResponseCode();
var dt: Int = (System.currentTimeMillis() - t0).toInt();
try { conn.getInputStream().close(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
conn.disconnect();
if (code > 0) return dt; return -1;
} catch (e: Exception) { return -1; }
}

internal fun MainServersScope191.pingServers(servers: MutableList<Server>) {
Toast.makeText(this, "🚀 بدأ فحص السرعة — انتظر لحظات...", Toast.LENGTH_SHORT).show();
Thread(object : Runnable { public override fun run() {
var report: StringBuilder = StringBuilder();
var bestName: String = ""; var bestMs: Int = -1; var found: Boolean = false
for (s in servers) {
var u: String = (if (s.url != null) s.url.trim() else "");
if (u.isEmpty()) { report.append("⏭️ ").append(s.name).append(" — بلا عنوان\n"); continue; }
var ms: Int = pingUrl(u);
if (ms > 0) { report.append("✅ ").append(s.name).append(" — ").append(ms).append(" ms\n"); if (bestMs < 0 || ms < bestMs) { bestMs = ms; bestName = s.name; found = true; } }
else report.append("❌ ").append(s.name).append(" — لا يستجيب\n");
}
var tip: String = (if (found) "\n🏆 الأسرع: " + bestName + " (" + bestMs + " ms) — اجعله الأساسي" else "\n⚠️ لا يوجد سيرفر يستجيب — تحقق من الإنترنت");
runOnUiThread({ try { PremiumDialogBuilder152(this@pingServers).setTitle("🚀 نتائج فحص السرعة").setMessage(report.toString() + tip).setPositiveButton("فهمت", null).show(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } });
} }).start();
}


/** Compatibility adapter: UI still receives the same mutable legacy Server model. */
private fun MainServersScope191.serverRepository(): com.rabie.tv2.domain.sources.ServerRepository<Server> =
    screenPreferences191.serverRepository()

internal fun MainServersScope191.getServersList(): MutableList<Server> = serverRepository().load()

internal fun MainServersScope191.saveServersList(list: MutableList<Server>) {
    serverRepository().save(list)
}


internal fun MainServersScope191.activateServer(server: Server, adapter: com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191<Server>?) {
    activateServerScoped(server, adapter, false, null)
}

internal fun MainServersScope191.activateServerForFailover(server: Server, scopeReady: (() -> Boolean) -> Unit) {
    activateServerScoped(server, null, true, scopeReady)
}

private fun MainServersScope191.activateServerScoped(server: Server, adapter: com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191<Server>?, ownedByFailover: Boolean,
    scopeReady: ((() -> Boolean) -> Unit)?) { try {
if (adapter != null) sourceRuntime191.failover.silent = false; var servers: MutableList<Server> = getServersList(); for (s in servers!!) s.isActive =       "0"      ; server.isActive =       "1"      ; sourceRuntime191.activeServerId = server.id; failoverActivationStarted(ownedByFailover); scopeReady?.invoke(sourceActivationLease(server.id)); SettingsFeatureAccess191.write(screenPreferences191.serverPref, "active_server", com.rabie.tv2.domain.settings.SettingValue191.Text(sourceRuntime191.activeServerId)); saveServersList(servers); if (adapter != null) adapter.notifyDataSetChanged(); Toast.makeText(this,       "✅ تم تفعيل: "       + server.name, Toast.LENGTH_SHORT).show(); if (serverScreen191.serverReady && serverScreen191.serverDialog.isShowing()) serverScreen191.serverDialog.dismiss(); for (i in 0 until sourceRuntime191.failover.servers.size) if (sourceRuntime191.failover.servers.get(i).id.equals(server.id)) sourceRuntime191.failover.index = i; serverVerification191.verified = true; serverVerification191.lastAttemptAt = System.currentTimeMillis(); playbackResources191.skipSmartCacheOnce = true; navigationState191.forceReload = true; navigationState191.loadedThisSession = false; try { clearLinkCache() } catch (eC: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eC) }; loadData();} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }

internal fun MainServersScope191.deleteServer(id: String, servers: MutableList<Server>, adapter: com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191<Server>) { try { if (id!!.equals(sourceRuntime191.activeServerId)) { sourceRuntime191.activeServerId =       ""      ; SettingsFeatureAccess191.remove(screenPreferences191.serverPref, "active_server"); }; servers!!.removeAll { s -> s.id.equals(id) }; saveServersList(servers); if (adapter != null) adapter.notifyDataSetChanged(); Toast.makeText(this,       "🗑️ تم الحذف"      , Toast.LENGTH_SHORT).show(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }
