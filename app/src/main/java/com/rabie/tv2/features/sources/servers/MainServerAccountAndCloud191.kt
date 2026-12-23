package com.rabie.tv2.features.sources.servers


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
import com.rabie.tv2.domain.model.ServerRecord as Server;
import java.io.*;
import java.util.*;
import org.json.JSONObject;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.core.common.ui.PremiumDialogBuilder152
import com.rabie.tv2.features.catalogue.screen.*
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
sourceCatalogueAccess191.firebaseMsg = sp.getString(      "welcome_msg"      ,       ""      ) ?:     ""    ;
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
sourceCatalogueAccess191.forceReload = true;
try { java.io.File(getFilesDir(),       "smart_cache_"       + sourceRuntime191.activeServerId +       ".json"      ).delete(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
try { java.io.File(getFilesDir(),       "smart_cache_default.json"      ).delete(); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
sp.edit().remove(      "pending_server"      ).apply();
Toast.makeText(this,       "🔑 تم تفعيل: "       + s.name, Toast.LENGTH_LONG).show();
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}

internal fun MainServersScope191.maybeShowFirebaseWelcome() {
try {
if (sourceCatalogueAccess191.firebaseMsg == null || sourceCatalogueAccess191.firebaseMsg.isEmpty()) return;
var m: String = sourceCatalogueAccess191.firebaseMsg
sourceCatalogueAccess191.firebaseMsg =       ""      ;
getSharedPreferences(      "fb_session"      , MODE_PRIVATE).edit().remove(      "welcome_msg"      ).apply();
PremiumDialogBuilder152(this)
.setTitle(      "✨ رسالة من Rabie Pro"      )
.setMessage(m)
.setPositiveButton(      "👍 حسناً"      , null)
.show();
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}

internal fun MainServersScope191.startLiveVerify(cacheShown: Boolean) {
    serverVerification191.start(isFinishing || isDestroyed, cacheShown, sourceCatalogueAccess191.loadedThisSession, System.currentTimeMillis()) {
        sourceCatalogueAccess191.forceReload = true
        sourceCatalogueAccess191.loadedThisSession = false
        loadData()
        maybeShowFirebaseWelcome()
    }
}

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
