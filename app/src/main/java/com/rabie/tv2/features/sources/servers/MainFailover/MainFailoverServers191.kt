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
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.features.sources.m3u.*

import com.rabie.tv2.core.settings.SettingsFeatureAccess191
import com.rabie.tv2.domain.sources.RescueLinkCollectionPolicy191
// ═══════════════════════════════════════════════════════════════════
// MainFailover.kt — السيرفرات الاحتياطية والتحويل عند الفشل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════


internal fun MainFailoverScope191.inlinePanelServer(raw: String) {
    try {
        val identity = com.rabie.tv2.domain.sources.InlinePanelServerPolicy191.fromUrl(raw) ?: return
        val server = Server().apply {
            id = identity.id
            name = identity.name
            url = identity.url
            type = getString(R.string.server_xtream)
        }
        val servers = getServersList()
        if (com.rabie.tv2.domain.sources.InlinePanelServerPolicy191.shouldPersist(servers, server.id)) {
            servers.add(server)
            saveServersList(servers)
        }

        sourceRuntime191.failover.servers = ArrayList(
            com.rabie.tv2.domain.sources.InlinePanelServerPolicy191.mergeFailoverServers(
                sourceRuntime191.failover.servers,
                getServersList(),
                server.id
            )
        )
        addDebug("Panel inline: " + identity.name)
    } catch (e: Exception) {
        com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e)
    }
}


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
sourceRuntime191.failover.index = com.rabie.tv2.domain.sources.AssignedFailoverSelectionPolicy191.select(ordered, sourceRuntime191.activeServerId).index;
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
var ids: MutableList<String> = ArrayList(com.rabie.tv2.domain.sources.AssignedFailoverServerPolicy191.parseIds(v))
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
val resolved = com.rabie.tv2.domain.sources.AssignedFailoverServerPolicy191.fromRemoteFields(id, m)
var s3: Server = Server()
s3.id = resolved.remoteId;
s3.name = resolved.name;
s3.url = resolved.url;
s3.username = resolved.username;
s3.password = resolved.password;
s3.mac = resolved.mac;
s3.type = (when (resolved.protocol) {
    com.rabie.tv2.domain.sources.AssignedPanelServer191.Protocol.MAC -> getString(R.string.server_mac)
    com.rabie.tv2.domain.sources.AssignedPanelServer191.Protocol.M3U -> getString(R.string.server_m3u)
    com.rabie.tv2.domain.sources.AssignedPanelServer191.Protocol.XTREAM -> getString(R.string.server_xtream)
});
var list: MutableList<Server> = getServersList()
var dup: Boolean = false
for (x in list) if (x.id.equals(id)) { dup = true; break }
if (!dup) { list.add(s3); saveServersList(list); }
var latest: MutableList<Server> = getServersList()
var ord2: MutableList<Server> = ArrayList(com.rabie.tv2.domain.sources.AssignedFailoverServerPolicy191.ordered(ids, latest))
// صارم: قائمة المشترك فقط — لا سرفرات أخرى أبداً
if (!latest.isEmpty()) { var keep: MutableList<Server> = ArrayList(); for (s5 in ord2) keep.add(s5); ord2 = keep }
sourceRuntime191.failover.servers = ord2;
var csvA: String = com.rabie.tv2.domain.sources.AssignedFailoverServerPolicy191.idsCsv(ids); SettingsFeatureAccess191.write(screenPreferences191.settingsPref, "assigned_ids", com.rabie.tv2.domain.settings.SettingValue191.Text(csvA))
val selection = com.rabie.tv2.domain.sources.AssignedFailoverSelectionPolicy191.select(ord2, sourceRuntime191.activeServerId)
sourceRuntime191.failover.index = selection.index
if (selection.shouldSwitch && selection.selectedServerId != null) { var first: Server = ord2.get(selection.index); sourceRuntime191.activeServerId = selection.selectedServerId; SettingsFeatureAccess191.write(screenPreferences191.serverPref, "active_server", com.rabie.tv2.domain.settings.SettingValue191.Text(sourceRuntime191.activeServerId)); var allS: MutableList<Server> = getServersList(); for (x in allS) x.isActive = (if (x.id.equals(sourceRuntime191.activeServerId)) "1" else "0"); saveServersList(allS); sourceCatalogueAccess191.forceReload = true; addDebug("🔒 الالتزام بسرفر الحساب: " + first.name); try { loadData() } catch (eL9: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eL9) } }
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
