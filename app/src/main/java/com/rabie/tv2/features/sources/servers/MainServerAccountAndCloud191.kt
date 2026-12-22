package com.rabie.tv2.features.sources.servers

import com.rabie.tv2.domain.sources.CloudServerCsvParser191

import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONArray;
import com.rabie.tv2.domain.sources.ServerRepository
import com.rabie.tv2.presentation.adapters.CatalogueServerAdapter191
import com.rabie.tv2.R

import com.rabie.tv2.features.sources.binding.MainServersScope191

import android.content.Context.MODE_PRIVATE;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.*;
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
import java.util.*;
import org.json.JSONObject;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.core.common.ui.PremiumDialogBuilder152
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.login.LoginActivity
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.features.sources.m3u.*
import com.rabie.tv2.presentation.adapters.*
import com.rabie.tv2.core.settings.SettingsFeatureAccess191
// Account lifecycle and cloud-server presentation workflows extracted from MainServers.kt.

internal fun MainServersScope191.applyPendingFirebaseServer() {
try {
var sp: SharedPreferences = getSharedPreferences(      "fb_session"      , MODE_PRIVATE)
navigationState191.firebaseMsg = sp.getString(      "welcome_msg"      ,       ""      ) ?:     ""    ;
var pending: String? = sp.getString(      "pending_server"      ,       ""      ) ?:     ""
if (pending == null || pending!!.isEmpty()) return;
try { var asg0: String = SettingsFeatureAccess191.readString(screenPreferences191.settingsPref, "assigned_ids", ""); if (!asg0.isEmpty()) { sp.edit().remove("pending_server").apply(); addDebug("🔒 تجاهل سرفر دفعي — المشترك مخصص له: " + asg0); return } } catch (eA0: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eA0) }
val pendingPayload = org.json.JSONObject(pending)
val decoded = com.rabie.tv2.domain.sources.PendingPanelServerPolicy191.decode(
    type = pendingPayload.optString("type", "m3u"),
    name = pendingPayload.optString("name", "سيرفر RabiePro"),
    url = pendingPayload.optString("url", ""),
    portal = pendingPayload.optString("portal", ""),
    portalPresent = pendingPayload.has("portal"),
    username = pendingPayload.optString("username", ""),
    password = pendingPayload.optString("password", ""),
    mac = pendingPayload.optString("mac", "")
) ?: return
val s: Server = Server()
s.name = decoded.name
s.url = decoded.url
when (decoded.protocol) {
    com.rabie.tv2.domain.sources.PendingPanelServer191.Protocol.XTREAM -> {
        s.id = "fb_xtream"
        s.type = getString(R.string.server_xtream)
        s.username = decoded.username
        s.password = decoded.password
    }
    com.rabie.tv2.domain.sources.PendingPanelServer191.Protocol.MAC -> {
        s.id = "fb_mac"
        s.type = getString(R.string.server_mac)
        s.mac = decoded.mac
    }
    com.rabie.tv2.domain.sources.PendingPanelServer191.Protocol.M3U -> {
        s.id = "fb_m3u"
        s.type = getString(R.string.server_m3u)
    }
}
var servers: MutableList<Server> = getServersList()
var exists: Boolean = false
for (x in servers!!) if (x.id.equals(s.id)) { x.name = s.name; x.url = s.url; x.username = s.username; x.password = s.password; x.mac = s.mac; x.isActive =       "1"      ; exists = true; }
if (!exists) servers!!.add(s);
for (x in servers!!) x.isActive =(if (x.id.equals(s.id))     "1"     else     "0"    );
sourceRuntime191.activeServerId = s.id;
saveServersList(servers);
SettingsFeatureAccess191.write(screenPreferences191.serverPref, "active_server", com.rabie.tv2.domain.settings.SettingValue191.Text(sourceRuntime191.activeServerId));
navigationState191.forceReload = true;
try { java.io.File(getFilesDir(),       "smart_cache_"       + sourceRuntime191.activeServerId +       ".json"      ).delete(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
try { java.io.File(getFilesDir(),       "smart_cache_default.json"      ).delete(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
sp.edit().remove(      "pending_server"      ).apply();
Toast.makeText(this,       "🔑 تم تفعيل: "       + s.name, Toast.LENGTH_LONG).show();
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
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
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}

internal fun MainServersScope191.startLiveVerify(cacheShown: Boolean) {
    serverVerification191.start(isFinishing || isDestroyed, cacheShown, navigationState191.loadedThisSession, System.currentTimeMillis()) {
        navigationState191.forceReload = true
        navigationState191.loadedThisSession = false
        loadData()
        maybeShowFirebaseWelcome()
    }
}

internal fun MainServersScope191.logoutToLogin() {
try {
try { saveCurrentPlaybackTime(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
getSharedPreferences(      "fb_session"      , MODE_PRIVATE).edit().clear().apply();
var i: Intent = Intent(this, LoginActivity::class.java)
i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK);
startActivity(i);
finishAffinity();
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}

internal fun MainServersScope191.showAccountCheckDialog() { try { try { showLoading(false) } catch (eL: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eL) }; var b: android.app.AlertDialog.Builder = android.app.AlertDialog.Builder(this); b.setTitle("⚠️ تحقق من الحساب"); b.setMessage("تعذر الاتصال بسيرفر اشتراكك. تحقق من الحساب أو من الإنترنت ثم أعد المحاولة."); b.setCancelable(false); b.setPositiveButton("🔄 إعادة المحاولة", DialogInterface.OnClickListener { d, w -> d.dismiss(); startLiveVerify(false) }); b.setNegativeButton("إغلاق", DialogInterface.OnClickListener { d, w -> d.dismiss() }); b.show() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }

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
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
});
container.addView(serverBtn);
}
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}).addOnFailureListener({ e ->
try {
container.removeAllViews();
var e2: TextView = TextView(this); e2.setText(      "⚠️ تعذر الاتصال بـ Firebase — تحقق من الإنترنت"      ); e2.setTextColor(0xFFFF7B7B.toInt()); e2.setGravity(android.view.Gravity.CENTER); container.addView(e2)
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
});
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}

internal fun MainServersScope191.fbStr(c: DataSnapshot): String { try { var v: Any? = c.getValue(); return(if (v == null)     ""     else java.util.Objects.toString(v).trim()); } catch (e: Exception) { return       ""      ; } }

internal fun MainServersScope191.parseCsvAndDisplayCloud(csvData: String, container: LinearLayout) {
    container.removeAllViews()
    val parsedServers = CloudServerCsvParser191.parse(csvData)
    val servers = ArrayList<ServerItem>()
    for (row in parsedServers) {
        val appType = when (row.type.trim().lowercase(Locale.ROOT)) {
            "stalker", "mac", "portal" -> getString(R.string.server_mac)
            "xtream" -> getString(R.string.server_xtream)
            "github" -> getString(R.string.server_github)
            "m3u" -> getString(R.string.server_m3u)
            else -> continue
        }
        if (row.name.isBlank() || row.host.isBlank()) continue
        if (appType == getString(R.string.server_mac) && row.mac.isBlank()) continue
        servers.add(ServerItem(row.name, row.type, row.host.trim().trimEnd('/'), row.mac.trim().uppercase(Locale.ROOT), appType))
    }

    if (servers.isEmpty()) {
        val empty = TextView(this)
        empty.text = "لا توجد سيرفرات"
        empty.setTextColor(android.graphics.Color.GRAY)
        empty.gravity = android.view.Gravity.CENTER
        container.addView(empty)
        return
    }

    for (server in servers) {
        val serverBtn = Button(this)
        serverBtn.text = server.name
        serverBtn.textSize = 16f
        serverBtn.isAllCaps = false
        serverBtn.setTextColor(android.graphics.Color.WHITE)
        serverBtn.setBackgroundResource(R.drawable.tab_button_style)
        serverBtn.isFocusable = true
        serverBtn.isSingleLine = true
        serverBtn.gravity = android.view.Gravity.CENTER
        val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        params.setMargins(0, 8, 0, 8)
        serverBtn.layoutParams = params
        serverBtn.setOnClickListener {
            val newServer = Server()
            newServer.id = UUID.randomUUID().toString()
            newServer.name = server.name
            newServer.type = server.appType
            newServer.url = server.host
            newServer.mac = server.mac
            newServer.isActive = "0"
            val existingServers = getServersList()
            existingServers.add(newServer)
            saveServersList(existingServers)
            activateServer(newServer, null)
            if (!sourceRuntime191.failover.silent) Toast.makeText(this, "✅ تم تفعيل: " + server.name, Toast.LENGTH_SHORT).show()
            if (serverScreen191.cloudReady && serverScreen191.cloudDialog.isShowing) serverScreen191.cloudDialog.dismiss()
        }
        container.addView(serverBtn)
    }
}
