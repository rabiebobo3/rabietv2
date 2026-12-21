package com.rabie.tv2.features.sources.servers.MainFailover

import android.content.Context.MODE_PRIVATE;
import com.rabie.tv2.domain.model.ServerRecord as Server;
import java.net.URL;

import com.rabie.tv2.features.sources.binding.MainFailoverScope191

import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.FirebaseDatabase;
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import java.io.*;
import java.util.*;
import com.rabie.tv2.core.common.ui.*
import com.rabie.tv2.domain.compat.RescueNames136
import com.rabie.tv2.domain.sources.RescueChannelMatcher191
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

// ═══════════════════════════════════════════════════════════════════
// MainFailover.kt — السيرفرات الاحتياطية والتحويل عند الفشل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════


internal fun MainFailoverScope191.processBackupSnap116(snapB: com.google.firebase.database.DataSnapshot) {
    try {
        for (secS in snapB.children) {
            for (chS in secS.children) {
                try {
                    var keysB: StringBuilder = StringBuilder()
                    keysB.append(normN116(chS.key ?: "")).append("|")
                    var nmF: String? = chS.child("name").getValue(String::class.java); if (nmF != null) keysB.append(normN116(nmF)).append("|")
                    var alF: String? = chS.child("alt").getValue(String::class.java); if (alF != null) { for (alP in alF.split("|", ",", "،")) keysB.append(normN116(alP)).append("|") }
                    val candidatesB = keysB.toString().split('|').filter { it.isNotBlank() }
                    if (RescueChannelMatcher191.matches(candidatesB, recoverySession191.backupName116)) {
                        var lkS = chS.child("links")
                        if (lkS.exists()) { for (lS in lkS.children) { var uE: String? = lS.child("url").getValue(String::class.java); if (uE == null) uE = lS.getValue(String::class.java); backupAddUrl116(uE) } }
                    }
                } catch (eC11: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eC11) }
            }
        }
    } catch (eP11: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eP11) }
}


internal fun MainFailoverScope191.processRescueSnap116(snapR: com.google.firebase.database.DataSnapshot) {
    try {
        for (secS in snapR.children) {
            for (chS in secS.children) {
                try {
                    var keysR: StringBuilder = StringBuilder()
                    keysR.append(normN116(chS.key ?: "")).append("|")
                    var nmR: String? = chS.child("name").getValue(String::class.java); if (nmR != null) keysR.append(normN116(nmR)).append("|")
                    var alR: String? = chS.child("aliases").getValue(String::class.java); if (alR != null) { for (alP in RescueNames136.aliases(alR)) keysR.append(normN116(alP)).append("|") }
                    val candidatesR = keysR.toString().split('|').filter { it.isNotBlank() }
                    if (RescueChannelMatcher191.matches(candidatesR, recoverySession191.backupName116)) {
                        for (lkK in arrayOf("l1", "l2", "l3", "l4")) { var uR: String? = chS.child(lkK).getValue(String::class.java); backupAddUrl116(uR) }
                    }
                } catch (eC12: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eC12) }
            }
        }
    } catch (eP13: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eP13) }
}


internal fun MainFailoverScope191.tryBackupForCurrent(): Boolean {
    if(primaryLive151() && !recoverySession191.liveGate151.sent){signalLive151();return true}
    if (!playbackResources191.channelReady || getT(playbackResources191.currentCh) != "live") return false
    val name = playbackResources191.currentCh.n ?: return false
    if (name.isBlank()) return false
    val key = liveKey136()
    if (recoverySession191.backupRequestKey136 != key) {
        recoverySession191.backupRequestGeneration136++
        recoverySession191.backupRequestKey136 = key
        recoverySession191.backupBusy116 = false
        recoverySession191.backupName116 = normN116(name)
        recoverySession191.backupIdx116 = 0; recoverySession191.backupUrls116.clear()
        recoverySession191.rescuePlaybackUrl135 = ""; recoverySession191.rescuePlaybackKey135 = ""
    }
    if (recoverySession191.backupBusy116) return true
    if (recoverySession191.backupIdx116 < recoverySession191.backupUrls116.size) { playBackupAt116(); return true }
    if (recoverySession191.backupUrls116.isNotEmpty()) {
        addDebug("Rescue136: all matched rescue links attempted")
        recoverySession191.rescuePlaybackUrl135 = ""; recoverySession191.rescuePlaybackKey135 = ""
        return false
    }
    recoverySession191.backupBusy116 = true
    val generation = ++recoverySession191.backupRequestGeneration136
    val done = java.util.concurrent.atomic.AtomicBoolean(false)
    var remaining = 2
    val fromPanel = java.util.ArrayList<String>()
    val fromLegacy = java.util.ArrayList<String>()
    fun valid(): Boolean = !isFinishing && playbackResources191.channelReady &&
        key == liveKey136() && generation == recoverySession191.backupRequestGeneration136
    fun finish() {
        if (!valid() || !done.compareAndSet(false, true)) return
        recoverySession191.backupBusy116 = false
        recoverySession191.backupUrls116.clear()
        for (url in fromPanel + fromLegacy) backupAddUrl116(url)
        addDebug("Rescue136: panel=" + fromPanel.size + "; legacy=" + fromLegacy.size + "; unique=" + recoverySession191.backupUrls116.size)
        if (recoverySession191.backupUrls116.isNotEmpty()) playBackupAt116()
        else {
            addDebug("Rescue136: no matching accessible links for " + name)
            if(primaryLive151() && recoverySession191.liveGate151.sent){recoverySession191.liveGate151.recovered();recoverySession191.liveRetry151=false;val now=android.os.SystemClock.elapsedRealtime();recoverySession191.liveSelectedAt151=now;recoverySession191.liveProgressAt151=now}
            uiTasks191.handler.postDelayed({ if (valid()) reprepareCurrent() }, 2000L)
        }
    }
    fun complete(snapshot: com.google.firebase.database.DataSnapshot?, panel: Boolean) {
        if (!valid() || done.get()) return
        if (snapshot != null) {
            recoverySession191.backupUrls116.clear()
            if (panel) processRescueSnap116(snapshot) else processBackupSnap116(snapshot)
            (if (panel) fromPanel else fromLegacy).addAll(recoverySession191.backupUrls116)
            recoverySession191.backupUrls116.clear()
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
    uiTasks191.handler.postDelayed({ if (valid() && !done.get()) { addDebug("Rescue136: fetch timeout"); finish() } }, 10000L)
    return true
}


internal fun MainFailoverScope191.playBackupAt116() {
    try {
        if (recoverySession191.backupIdx116 >= recoverySession191.backupUrls116.size) { ; recoverySession191.backupUrls116.clear(); recoverySession191.backupIdx116 = 0; return }
        var uB: String = recoverySession191.backupUrls116.get(recoverySession191.backupIdx116); recoverySession191.backupIdx116++
        var bc: Ch = Ch()
        bc.n = playbackResources191.currentCh.n; bc.u = uB; bc.cmd = uB; bc.g = playbackResources191.currentCh.g; bc.l = playbackResources191.currentCh.l
        bc.id = playbackResources191.currentCh.id; bc.pid = playbackResources191.currentCh.pid; bc.isF = playbackResources191.currentCh.isF; bc.streamType = playbackResources191.currentCh.streamType
        showLoading(true)
        recoverySession191.rescuePlaybackUrl135 = uB
        recoverySession191.rescuePlaybackKey135 = playbackResources191.currentCh.id + "|" + playbackResources191.currentCh.n
        novaSession191.novaSeq9++
        novaSession191.novaOn9 = false; novaStopGuard9()
        novaSession191.novaStartRun9?.let { uiTasks191.handler.removeCallbacks(it) }
        try { novaSession191.takePendingPlayer()?.release() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
        addDebug("Rescue136: attempting link " + recoverySession191.backupIdx116 + "/" + recoverySession191.backupUrls116.size)
        prepareSmart(uB, 0)
        bindPlayerSurface191(playbackResources191.exoPlayer)
    } catch (eP12: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eP12) }
}
