package com.rabie.tv2.features.sources.servers.MainFailover

import com.google.firebase.database.DataSnapshot;
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import java.net.URL;
import com.rabie.tv2.R

import com.rabie.tv2.features.sources.binding.MainFailoverScope191

import android.content.Context.MODE_PRIVATE;
import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.google.firebase.database.FirebaseDatabase;
import com.rabie.tv2.domain.model.ServerRecord as Server;
import java.io.*;
import java.util.*;
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.sources.m3u.*

import com.rabie.tv2.core.settings.SettingsFeatureAccess191
import com.rabie.tv2.domain.sources.RescueLinkCollectionPolicy191
// ═══════════════════════════════════════════════════════════════════
// MainFailover.kt — السيرفرات الاحتياطية والتحويل عند الفشل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════


internal fun MainFailoverScope191.inlinePanelServer(raw: String) { try { if (!raw.contains("://")) return; var host: String = raw.replace("https://","").replace("http://","").split("/").get(0); var s3: Server = Server(); s3.id = "panel_" + raw.hashCode().toString().replace("-","n"); s3.name = host; s3.url = raw; s3.type = getString(R.string.server_xtream); var lst: MutableList<Server> = getServersList(); var dup: Boolean = false; for (x in lst) if (x.id.equals(s3.id)) dup = true; if (!dup) { lst.add(s3); saveServersList(lst) }; var ord2: MutableList<Server> = ArrayList(); for (s4 in sourceRuntime191.failover.servers) ord2.add(s4); for (s4 in getServersList()) if (s4.id.equals(s3.id) && !ord2.contains(s4)) ord2.add(s4); sourceRuntime191.failover.servers = ord2; addDebug("Panel inline: " + host) } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) } }


internal fun MainFailoverScope191.backupAddUrl116(uE: String?) {
    try { if (RescueLinkCollectionPolicy191.shouldAdd(uE, recoverySession191.backupUrls116)) recoverySession191.backupUrls116.add(uE!!) } catch (eA16: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eA16) }
}


internal fun MainFailoverScope191.loadFailoverServers() {
try {
// قاعدة جديدة: البدائل = ما يحدده الإدارك للمشترك في لوحته فقط (users/{u}/servers).
// السرفرات المحفوظة محلياً لا تدخل في التبديل تلقائياً.
var all: MutableList<Server> = getServersList()
var ordered: MutableList<Server> = ArrayList()
for (s in all) if (s.id.equals(sourceRuntime191.activeServerId)) ordered.add(s);
sourceRuntime191.failover.servers = ordered;
sourceRuntime191.failover.index = 0;
for (i in 0 until ordered.size) if (ordered.get(i).id.equals(sourceRuntime191.activeServerId)) sourceRuntime191.failover.index = i;
// قائمة المشترك من Firebase (أولوية أعلى — هو من يرتب سيرفرات مشتركيه)
try {
var uid: String = getSharedPreferences("fb_session", MODE_PRIVATE).getString("username", "") ?: ""
if (!uid.isEmpty()) {
var ref = com.google.firebase.database.FirebaseDatabase.getInstance().getReference("users").child(uid).child("servers")
ref.get().addOnSuccessListener({ snap ->
try {
var v: String = (if (snap.getValue() != null) snap.getValue().toString() else "")
if (v.isEmpty()) SettingsFeatureAccess191.write(screenPreferences191.settingsPref, "assigned_ids", com.rabie.tv2.domain.settings.SettingValue191.Text(""))
if (!v.isEmpty()) {
var ids: MutableList<String> = ArrayList()
for (x in v.split(",")) ids.add(x.trim());
ids.removeAll { it.isEmpty() }
var srvRef = com.google.firebase.database.FirebaseDatabase.getInstance().getReference("servers")
for (id in ids) {
if (id.isEmpty()) continue;
var exists: Boolean = false
for (s2 in sourceRuntime191.failover.servers) if (s2.id.equals(id)) { exists = true; break }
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
if (s3.url.isEmpty() && m.get("portal") != null) s3.url = m.get("portal").toString();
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
sourceRuntime191.failover.servers = ord2;
var csvA: String = ""; for (iA in 0 until ids.size) { if (iA > 0) csvA += ","; csvA += ids.get(iA) }; SettingsFeatureAccess191.write(screenPreferences191.settingsPref, "assigned_ids", com.rabie.tv2.domain.settings.SettingValue191.Text(csvA))
for (i2 in 0 until ord2.size) if (ord2.get(i2).id.equals(sourceRuntime191.activeServerId)) sourceRuntime191.failover.index = i2;
var inA: Boolean = false; for (s6 in ord2) if (s6.id.equals(sourceRuntime191.activeServerId)) { inA = true; break }
if (!ord2.isEmpty() && !inA) { var first: Server = ord2.get(0); sourceRuntime191.activeServerId = first.id; SettingsFeatureAccess191.write(screenPreferences191.serverPref, "active_server", com.rabie.tv2.domain.settings.SettingValue191.Text(sourceRuntime191.activeServerId)); var allS: MutableList<Server> = getServersList(); for (x in allS) x.isActive = (if (x.id.equals(sourceRuntime191.activeServerId)) "1" else "0"); saveServersList(allS); sourceRuntime191.failover.index = 0; navigationState191.forceReload = true; addDebug("🔒 الالتزام بسرفر الحساب: " + first.name); try { loadData() } catch (eL9: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eL9) } }
addDebug("Failover list: " + ord2.size + " servers")
} else {
    inlinePanelServer(id)
}
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}).addOnFailureListener({ e -> inlinePanelServer(id) })
}
}
}
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}).addOnFailureListener({ e -> })
}
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}
