package com.rabie.tv2.features.sources.servers

import com.rabie.tv2.R

import com.rabie.tv2.features.sources.binding.MainServersScope191

import android.content.Context.MODE_PRIVATE;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.*;
import android.provider.OpenableColumns;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.FirebaseDatabase;
import com.rabie.tv2.domain.model.ServerRecord as Server;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import org.json.JSONArray;
import org.json.JSONObject;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.memory.*
import com.rabie.tv2.core.ui.PremiumDialogBuilder152
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.login.LoginActivity
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.core.diagnostics.Diag
import com.rabie.tv2.domain.sources.ServerRepository
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.playback.player.MainPlayer.*
import com.rabie.tv2.features.playback.recovery.*
import com.rabie.tv2.features.sources.m3u.*
import com.rabie.tv2.presentation.adapters.*
import com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191
// ═══════════════════════════════════════════════════════════════════
// MainServers.kt — إدارة السيرفرات: القائمة، السحابة، الفحص، الحساب
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainServersScope191.applyPendingFirebaseServer() {
try {
var sp: SharedPreferences = getSharedPreferences(      "fb_session"      , MODE_PRIVATE)
navigationState191.firebaseMsg = sp.getString(      "welcome_msg"      ,       ""      ) ?:     ""    ;
var pending: String? = sp.getString(      "pending_server"      ,       ""      ) ?:     ""  
if (pending == null || pending!!.isEmpty()) return;
try { var asg0: String = screenPreferences191.settingsPref.getString("assigned_ids", "") ?: ""; if (!asg0.isEmpty()) { sp.edit().remove("pending_server").apply(); addDebug("🔒 تجاهل سرفر دفعي — المشترك مخصص له: " + asg0); return } } catch (eA0: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eA0) }
var o = org.json.JSONObject(pending)
var s: Server = Server()
var type: String = o.optString(      "type"      ,       "m3u"      )
if (type!!.equals(      "xtream"      )) {
s.id =       "fb_xtream"      ; s.type = getString(R.string.server_xtream);
s.url = o.optString(      "url"      ,       ""      ); s.username = o.optString(      "username"      ,       ""      ); s.password = o.optString(      "password"      ,       ""      );
} else if (type!!.equals(      "mac"      )) {
s.id =       "fb_mac"      ; s.type = getString(R.string.server_mac);
s.url = o.optString(      "url"      ,       ""      ); s.mac = o.optString(      "mac"      ,       ""      );
if (s.url.isEmpty() && o.has(      "portal"      )) s.url = o.optString(      "portal"      ); // البوابة من اللوحة
} else {
s.id =       "fb_m3u"      ; s.type = getString(R.string.server_m3u);
s.url = o.optString(      "url"      ,       ""      );
}
s.name = o.optString(      "name"      ,       "سيرفر RabiePro"      );
if (s.url == null || s.url!!.isEmpty()) return;
var servers: MutableList<Server> = getServersList()
var exists: Boolean = false
for (x in servers!!) if (x.id.equals(s.id)) { x.name = s.name; x.url = s.url; x.username = s.username; x.password = s.password; x.mac = s.mac; x.isActive =       "1"      ; exists = true; }
if (!exists) servers!!.add(s);
for (x in servers!!) x.isActive =(if (x.id.equals(s.id))     "1"     else     "0"    );
sourceRuntime191.activeServerId = s.id;
saveServersList(servers);
screenPreferences191.serverPref.edit().putString(      "active_server"      , sourceRuntime191.activeServerId).apply();
navigationState191.forceReload = true;
try { java.io.File(getFilesDir(),       "smart_cache_"       + sourceRuntime191.activeServerId +       ".json"      ).delete(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
try { java.io.File(getFilesDir(),       "smart_cache_default.json"      ).delete(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
sp.edit().remove(      "pending_server"      ).apply();
Toast.makeText(this,       "🔑 تم تفعيل: "       + s.name, Toast.LENGTH_LONG).show();
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
}

internal fun MainServersScope191.maybeShowFirebaseWelcome() {
try {
if (navigationState191.firebaseMsg == null || navigationState191.firebaseMsg.isEmpty()) return;
var m: String = navigationState191.firebaseMsg
navigationState191.firebaseMsg =       ""      ;
getSharedPreferences(      "fb_session"      , MODE_PRIVATE).edit().remove(      "welcome_msg"      ).apply();
PremiumDialogBuilder152(this)
.setTitle(      "✨ رسالة من Rabie Pro"      )
.setMessage(m)
.setPositiveButton(      "👍 حسناً"      , null)
.show();
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
}

internal fun MainServersScope191.logoutToLogin() {
try {
try { saveCurrentPlaybackTime(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
getSharedPreferences(      "fb_session"      , MODE_PRIVATE).edit().clear().apply();
var i: Intent = Intent(this, LoginActivity::class.java)
i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK);
startActivity(i);
finishAffinity();
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
}

internal fun MainServersScope191.showAccountCheckDialog() { try { try { showLoading(false) } catch (eL: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eL) }; var b: android.app.AlertDialog.Builder = android.app.AlertDialog.Builder(this); b.setTitle("⚠️ تحقق من الحساب"); b.setMessage("تعذر الاتصال بسيرفر اشتراكك. تحقق من الحساب أو من الإنترنت ثم أعد المحاولة."); b.setCancelable(false); b.setPositiveButton("🔄 إعادة المحاولة", DialogInterface.OnClickListener { d, w -> d.dismiss(); startLiveVerify(false) }); b.setNegativeButton("إغلاق", DialogInterface.OnClickListener { d, w -> d.dismiss() }); b.show() } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) } }

internal fun MainServersScope191.getActiveServer(): Server? { if (sourceRuntime191.activeServerId == null || sourceRuntime191.activeServerId.isEmpty()) return null; for (s in getServersList()) if (s.id.equals(sourceRuntime191.activeServerId)) return s; return null; }

internal fun MainServersScope191.showCloudServersDialog() {
var dialogView: View = LayoutInflater.from(this).inflate(R.layout.dialog_cloud_servers, null)
var container: LinearLayout = dialogView.findViewById<LinearLayout>(R.id.cloudServersContainer)
var btnRefresh: Button = dialogView.findViewById<Button>(R.id.btnRefreshCloud)
var btnClose: Button = dialogView.findViewById<Button>(R.id.btnCloseCloud)
serverScreen191.cloudDialog = PremiumDialogBuilder152(this).setView(dialogView).setCancelable(true).create();
btnClose.setOnClickListener({ v ->  serverScreen191.cloudDialog.dismiss() });
if (btnRefresh != null) btnRefresh.setVisibility(View.GONE);
container.removeAllViews();
var info: TextView = TextView(this)
info.setText(      "🔒 قائمتك مرتبطة بحسابك ويديرها المدير من اللوحة.\n\nلا توجد قوائم إضافية متاحة — لتغيير سيرفرك تواصل مع الإدارة."      );
info.setTextColor(android.graphics.Color.WHITE);
info.setTextSize(15f);
info.setGravity(android.view.Gravity.CENTER);
info.setPadding(24, 40, 24, 40);
container.addView(info);
animateDialogShow(serverScreen191.cloudDialog);
serverScreen191.cloudDialog.show();
}

internal fun MainServersScope191.fetchCloudServers(container: LinearLayout) {
container.removeAllViews();
var loading: TextView = TextView(this); loading.setText(      "🔄 جاري جلب السيرفرات من Firebase..."      ); loading.setTextColor(android.graphics.Color.WHITE); loading.setTextSize(16f); container.addView(loading)
try {
FirebaseDatabase.getInstance().getReference(      "servers"      ).get()
.addOnSuccessListener({ snap ->
try {
container.removeAllViews();
if (snap == null || !snap.exists()) { var e2: TextView = TextView(this); e2.setText(      "لا توجد سيرفرات في Firebase — أضفها من لوحة تحكم المدير"      ); e2.setTextColor(android.graphics.Color.GRAY); e2.setGravity(android.view.Gravity.CENTER); container.addView(e2); return@addOnSuccessListener; }
for (c in snap.getChildren()) {
var sid: String = c.getKey()!!
var nameT: String = fbStr(c.child(      "name"      )); var type: String = fbStr(c.child(      "type"      )).toLowerCase()
if (nameT.isEmpty()) nameT = sid;
var name: String = nameT
var serverBtn: Button = Button(this); serverBtn.setText(      "🖥️ "       + name +       " ("       + type +       ")"      ); serverBtn.setTextSize(16f); serverBtn.setAllCaps(false); serverBtn.setTextColor(android.graphics.Color.WHITE); serverBtn.setBackgroundResource(R.drawable.tab_button_style); serverBtn.setFocusable(true); serverBtn.setSingleLine(true); serverBtn.setGravity(android.view.Gravity.CENTER)
var params: LinearLayout.LayoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); params.setMargins(0, 8, 0, 8); serverBtn.setLayoutParams(params)
serverBtn.setOnClickListener({ v ->
try {
var s: Server = Server()
s.id =       "fb_"       + sid;
if (type!!.equals(      "xtream"      )) { s.type = getString(R.string.server_xtream); s.url = fbStr(c.child(      "url"      )); s.username = fbStr(c.child(      "username"      )); s.password = fbStr(c.child(      "password"      )); }
else if (type!!.equals(      "mac"      )) { s.type = getString(R.string.server_mac); s.url = fbStr(c.child(      "portal"      )); s.mac = fbStr(c.child(      "mac"      )); }
else { s.type = getString(R.string.server_m3u); s.url = fbStr(c.child(      "url"      )); }
s.name = name;
if (s.url == null || s.url!!.isEmpty()) { Toast.makeText(this,       "⚠️ بيانات السيرفر ناقصة"      , Toast.LENGTH_SHORT).show(); return@setOnClickListener; }
activateServer(s, null);
Toast.makeText(this,       "✅ تم تفعيل: "       + name, Toast.LENGTH_SHORT).show();
if (serverScreen191.cloudReady && serverScreen191.cloudDialog.isShowing()) serverScreen191.cloudDialog.dismiss();
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
});
container.addView(serverBtn);
}
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
}).addOnFailureListener({ e ->
try {
container.removeAllViews();
var e2: TextView = TextView(this); e2.setText(      "⚠️ تعذر الاتصال بـ Firebase — تحقق من الإنترنت"      ); e2.setTextColor(0xFFFF7B7B.toInt()); e2.setGravity(android.view.Gravity.CENTER); container.addView(e2)
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
});
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
}

internal fun MainServersScope191.fbStr(c: DataSnapshot): String { try { var v: Any? = c.getValue(); return(if (v == null)     ""     else java.util.Objects.toString(v).trim()); } catch (e: Exception) { return       ""      ; } }

internal fun MainServersScope191.parseCsvAndDisplayCloud(csvData: String, container: LinearLayout) {
container.removeAllViews(); var servers: MutableList<ServerItem> = ArrayList(); var records: MutableList<String> = ArrayList(); var currentRecord: StringBuilder = StringBuilder(); var inQuotes: Boolean = false;
for (i in 0 until csvData.length) { var c: Char = csvData[i]; if (c ==       '"'      ) { inQuotes = !inQuotes; currentRecord.append(c); } else if ((c ==       '\n'       || c ==       '\r'      ) && !inQuotes) { if (currentRecord.length > 0) { records.add(currentRecord.toString()); currentRecord.setLength(0); } } else currentRecord.append(c); }
if (currentRecord.length > 0) records.add(currentRecord.toString());
for (i in 1 until records.size) {
var record: String = records.get(i).trim(); if (record.isEmpty()) continue
var columns: MutableList<String>? = parseCsvLine(record); if (columns!!.size < 3) continue
var name: String = cleanCsvValue(columns!!.get(0)); var type: String = (if (columns!!.size > 1) cleanCsvValue(columns!!.get(1)) else     ""    ); var host: String = (if (columns!!.size > 2) cleanCsvValue(columns!!.get(2)) else     ""    ); var mac: String = (if (columns!!.size > 3) cleanCsvValue(columns!!.get(3)) else     ""    )
var appType: String = getString(R.string.server_m3u)
if (type!!.equals(      "stalker"      , ignoreCase = true) || type!!.equals(      "mac"      , ignoreCase = true) || type!!.equals(      "portal"      , ignoreCase = true)) appType = getString(R.string.server_mac);
else if (type!!.equals(      "xtream"      , ignoreCase = true)) appType = getString(R.string.server_xtream);
else if (type!!.equals(      "github"      , ignoreCase = true)) appType = getString(R.string.server_github);
else if (type!!.equals(      "m3u"      , ignoreCase = true)) appType = getString(R.string.server_m3u); else continue;
if (name!!.isEmpty() || host!!.isEmpty()) continue;
if (appType.equals(getString(R.string.server_mac)) && mac.isEmpty()) continue;
host = host!!.trim()!!.replace(Regex(      "/+$"      ),     ""      ); mac = mac.trim().toUpperCase();
servers!!.add(ServerItem(name, type, host, mac, appType));
}
if (servers!!.isEmpty()) { var empty: TextView = TextView(this); empty.setText(      "لا توجد سيرفرات"      ); empty.setTextColor(android.graphics.Color.GRAY); empty.setGravity(android.view.Gravity.CENTER); container.addView(empty); }
else {
for (server in servers!!) {
var serverBtn: Button = Button(this); serverBtn.setText(server.name); serverBtn.setTextSize(16f); serverBtn.setAllCaps(false); serverBtn.setTextColor(android.graphics.Color.WHITE); serverBtn.setBackgroundResource(R.drawable.tab_button_style); serverBtn.setFocusable(true); serverBtn.setSingleLine(true); serverBtn.setGravity(android.view.Gravity.CENTER)
var params: LinearLayout.LayoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); params.setMargins(0, 8, 0, 8); serverBtn.setLayoutParams(params)
serverBtn.setOnClickListener({ v ->
var newServer: Server = Server(); newServer.id = UUID.randomUUID().toString(); newServer.name = server.name; newServer.type = server.appType; newServer.url = server.host; newServer.mac = server.mac; newServer.isActive =       "0"  
var existingServers: MutableList<Server>? = getServersList(); existingServers!!.add(newServer); saveServersList(existingServers); activateServer(newServer, null)
if (!sourceRuntime191.failover.silent) Toast.makeText(this,       "✅ تم تفعيل: "       + server.name, Toast.LENGTH_SHORT).show();
if (serverScreen191.cloudReady && serverScreen191.cloudDialog.isShowing()) serverScreen191.cloudDialog.dismiss();
});
container.addView(serverBtn);
}
}
}

internal fun MainServersScope191.cleanCsvValue(value: String): String { if (value == null) return       ""      ; return value.trim().replace(Regex(      "^\"|\"$"      ),     ""      ).trim(); }

internal fun MainServersScope191.parseCsvLine(line: String): MutableList<String> { var tokens: MutableList<String> = ArrayList(); var inQuotes: Boolean = false; var sb: StringBuilder = StringBuilder(); var i: Int = 0; while (i < line.length) { var c: Char = line[i]; if (c ==       '"'      ) { if (inQuotes && i + 1 < line.length && line[i + 1] ==       '"'      ) { sb.append(      '"'      ); i++; } else inQuotes = !inQuotes; } else if (c ==       ','       && !inQuotes) { tokens.add(sb.toString().trim()); sb.setLength(0); } else sb.append(c); i++; }; tokens.add(sb.toString().trim()); return tokens; }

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
} catch (t0: Throwable) { com.rabie.tv2.core.diagnostics.Diag.swallowed(t0) }
} }).start();
} catch (e: Throwable) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
}

internal fun MainServersScope191.pingUrl(u: String): Int {
try {
var uu: String = u; var qi: Int = uu.indexOf('?'); if (qi > 0) uu = uu.substring(0, qi);
var conn: java.net.HttpURLConnection = (java.net.URL(uu).openConnection() as java.net.HttpURLConnection);
conn.setRequestMethod("GET"); conn.setConnectTimeout(4000); conn.setReadTimeout(4000); conn.setInstanceFollowRedirects(true);
var t0: Long = System.currentTimeMillis();
var code: Int = conn.getResponseCode();
var dt: Int = (System.currentTimeMillis() - t0).toInt();
try { conn.getInputStream().close(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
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
runOnUiThread({ try { PremiumDialogBuilder152(this@pingServers).setTitle("🚀 نتائج فحص السرعة").setMessage(report.toString() + tip).setPositiveButton("فهمت", null).show(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) } });
} }).start();
}

internal fun MainServersScope191.showServerManager() { try { var dialogView: View = LayoutInflater.from(this).inflate(R.layout.dialog_server_manager, null); var rvServers: RecyclerView = dialogView.findViewById<RecyclerView>(R.id.rv_servers); var btnAdd: Button = dialogView.findViewById(R.id.btn_add_server); var btnCloud: Button = dialogView.findViewById(R.id.btn_cloud_servers); var servers: MutableList<Server> = getServersList(); rvServers.setLayoutManager(LinearLayoutManager(this)); var adapter: com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191<Server> = this@showServerManager.createServerAdapter191(servers); rvServers.setAdapter(adapter); btnAdd.setOnClickListener({ v ->  showServerForm(null, servers, adapter) }); btnCloud.setOnClickListener({ v ->  showCloudServersDialog() });
var btnSpeed: Button = dialogView.findViewById(R.id.btn_speed_test); btnSpeed.setOnClickListener({ v -> pingServers(servers) }); serverScreen191.serverDialog = PremiumDialogBuilder152(this).setView(dialogView).setCancelable(true).create(); serverScreen191.serverDialog.show(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) } }

/** Compatibility adapter: UI still receives the same mutable legacy Server model. */
private fun MainServersScope191.serverRepository(): com.rabie.tv2.domain.sources.ServerRepository<Server> =
    screenPreferences191.serverRepository()

internal fun MainServersScope191.getServersList(): MutableList<Server> = serverRepository().load()

internal fun MainServersScope191.saveServersList(list: MutableList<Server>) {
    serverRepository().save(list)
}

internal fun MainServersScope191.getFileName(uri: Uri): String { var name: String =  ""      ; try { if (uri.getScheme().equals(      "content"      )) { var cursor: Cursor? = getContentResolver().query(uri, null, null, null, null); if (cursor != null && cursor.moveToFirst()) { var idx: Int = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME); if (idx != -1) name = cursor.getString(idx); cursor.close(); } } else name = uri.getLastPathSegment() ?: ""; } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }; return name; }

internal fun MainServersScope191.showServerForm(editServer: Server?, servers: MutableList<Server>, adapter: com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191<Server>) { var formView: View = LayoutInflater.from(this).inflate(R.layout.dialog_server_form, null); var spinner: Spinner = formView.findViewById<Spinner>(R.id.spinner_type); var edtName: EditText = formView.findViewById(R.id.edt_name); var edtUrl: EditText = formView.findViewById(R.id.edt_url); var edtUser: EditText = formView.findViewById(R.id.edt_username); var edtPass: EditText = formView.findViewById(R.id.edt_password); var edtMac: EditText = formView.findViewById(R.id.edt_mac); var lblUrl: TextView = formView.findViewById(R.id.lbl_url); var lblUser: TextView = formView.findViewById(R.id.lbl_username); var lblPass: TextView = formView.findViewById(R.id.lbl_password); var lblMac: TextView = formView.findViewById(R.id.lbl_mac); var lblFile: TextView = formView.findViewById(R.id.lbl_file); var btnPickFile: Button = formView.findViewById(R.id.btn_pick_file); var btnSave: Button = formView.findViewById(R.id.btn_save); var btnCancel: Button = formView.findViewById(R.id.btn_cancel); var types: MutableList<String>? = arrayListOf(getString(R.string.server_local), getString(R.string.server_m3u), getString(R.string.server_github), getString(R.string.server_xtream), getString(R.string.server_mac)); var typeAdapter: ArrayAdapter<String> = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, types!!); spinner.setAdapter(typeAdapter); spinner.setOnItemSelectedListener(object : AdapterView.OnItemSelectedListener {override fun onItemSelected(p: AdapterView<*>, v: View, pos: Int, id: Long) { var isLocal: Boolean = (pos == 0); var isXtream: Boolean = (pos == 3); var isMac: Boolean = (pos == 4); lblUrl.setVisibility((if (isLocal) View.GONE else View.VISIBLE)); edtUrl.setVisibility((if (isLocal) View.GONE else View.VISIBLE)); lblFile.setVisibility((if (isLocal) View.VISIBLE else View.GONE)); btnPickFile.setVisibility((if (isLocal) View.VISIBLE else View.GONE)); lblUser.setVisibility((if (isXtream) View.VISIBLE else View.GONE)); edtUser.setVisibility((if (isXtream) View.VISIBLE else View.GONE)); lblPass.setVisibility((if (isXtream) View.VISIBLE else View.GONE)); edtPass.setVisibility((if (isXtream) View.VISIBLE else View.GONE)); lblMac.setVisibility((if (isMac) View.VISIBLE else View.GONE)); edtMac.setVisibility((if (isMac) View.VISIBLE else View.GONE)); }; public override fun onNothingSelected(p: AdapterView<*>){} }); if (editServer != null) { for (i in 0 until types!!.size) if (types[i].equals(editServer.type)) { spinner.setSelection(i); break; }; edtName.setText(editServer.name); edtUrl.setText((if (editServer.url != null) editServer.url else     ""    )); edtUser.setText((if (editServer.username != null) editServer.username else     ""    )); edtPass.setText((if (editServer.password != null) editServer.password else     ""    )); edtMac.setText((if (editServer.mac != null) editServer.mac else     ""    )); serverScreen191.selectedFilePath =(if (editServer.filePath != null) editServer.filePath else     ""    ); }; btnPickFile.setOnClickListener({ v ->  serverScreen191.filePicker.launch(      "*/*"      ) }); serverScreen191.formDialog = PremiumDialogBuilder152(this).setView(formView).setCancelable(true).create(); serverScreen191.formDialog.show(); btnSave.setOnClickListener({ v ->  try { var name: String = edtName.getText().toString().trim(); var type: String? = types[spinner.getSelectedItemPosition()]; var url: String = edtUrl.getText().toString().trim(); if (name!!.isEmpty()) { Toast.makeText(this,       "أدخل اسم السيرفر"      , Toast.LENGTH_SHORT).show(); return@setOnClickListener; }; if (!type!!.equals(getString(R.string.server_local)) && url!!.isEmpty() && serverScreen191.selectedFilePath.isEmpty()) { Toast.makeText(this,       "أدخل الرابط"      , Toast.LENGTH_SHORT).show(); return@setOnClickListener; }; var server: Server = (if (editServer != null) editServer else Server()); if (editServer == null) server.id = UUID.randomUUID().toString(); server.name = name; server.type = type; server.url = url; server.username = edtUser.getText().toString(); server.password = edtPass.getText().toString(); server.mac = edtMac.getText().toString(); server.filePath = serverScreen191.selectedFilePath; server.isActive =       "0"      ; if (editServer == null) servers!!.add(server); saveServersList(servers); if (adapter != null) adapter.notifyDataSetChanged(); Toast.makeText(this,       "✅ تم الحفظ"      , Toast.LENGTH_SHORT).show(); if (serverScreen191.formReady && serverScreen191.formDialog.isShowing()) serverScreen191.formDialog.dismiss(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) } }); btnCancel.setOnClickListener({ v ->  if (serverScreen191.formReady && serverScreen191.formDialog.isShowing()) serverScreen191.formDialog.dismiss(); }); }

internal fun MainServersScope191.activateServer(server: Server, adapter: com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191<Server>?) {
    activateServerScoped(server, adapter, false, null)
}

internal fun MainServersScope191.activateServerForFailover(server: Server, scopeReady: (() -> Boolean) -> Unit) {
    activateServerScoped(server, null, true, scopeReady)
}

private fun MainServersScope191.activateServerScoped(server: Server, adapter: com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191<Server>?, ownedByFailover: Boolean,
    scopeReady: ((() -> Boolean) -> Unit)?) { try {
if (adapter != null) sourceRuntime191.failover.silent = false; var servers: MutableList<Server> = getServersList(); for (s in servers!!) s.isActive =       "0"      ; server.isActive =       "1"      ; sourceRuntime191.activeServerId = server.id; failoverActivationStarted(ownedByFailover); scopeReady?.invoke(sourceActivationLease(server.id)); screenPreferences191.serverPref.edit().putString(      "active_server"      , sourceRuntime191.activeServerId).apply(); saveServersList(servers); if (adapter != null) adapter.notifyDataSetChanged(); Toast.makeText(this,       "✅ تم تفعيل: "       + server.name, Toast.LENGTH_SHORT).show(); if (serverScreen191.serverReady && serverScreen191.serverDialog.isShowing()) serverScreen191.serverDialog.dismiss(); for (i in 0 until sourceRuntime191.failover.servers.size) if (sourceRuntime191.failover.servers.get(i).id.equals(server.id)) sourceRuntime191.failover.index = i; serverVerification191.verified = true; serverVerification191.lastAttemptAt = System.currentTimeMillis(); playbackResources191.skipSmartCacheOnce = true; navigationState191.forceReload = true; navigationState191.loadedThisSession = false; try { clearLinkCache() } catch (eC: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eC) }; loadData();} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) } }

internal fun MainServersScope191.deleteServer(id: String, servers: MutableList<Server>, adapter: com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191<Server>) { try { if (id!!.equals(sourceRuntime191.activeServerId)) { sourceRuntime191.activeServerId =       ""      ; screenPreferences191.serverPref.edit().remove(      "active_server"      ).apply(); }; servers!!.removeAll { s -> s.id.equals(id) }; saveServersList(servers); if (adapter != null) adapter.notifyDataSetChanged(); Toast.makeText(this,       "🗑️ تم الحذف"      , Toast.LENGTH_SHORT).show(); } catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) } }
