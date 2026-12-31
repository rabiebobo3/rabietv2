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
import com.rabie.tv2.domain.sources.BackupChannelIdentity191
import com.rabie.tv2.domain.sources.FailoverRescueDecision191
import com.rabie.tv2.domain.sources.FailoverRescuePolicy191
import com.rabie.tv2.domain.sources.RescueSourceCompletionOwner191
import com.rabie.tv2.domain.sources.PanelRescueChannelIdentity191
import com.rabie.tv2.domain.sources.RescueChannelIdentityPolicy191
import com.rabie.tv2.core.common.diagnostics.Diag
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
        for (section in snapB.children) {
            for (channel in section.children) {
                try {
                    val identity = BackupChannelIdentity191(
                        key = channel.key ?: "",
                        name = channel.child("name").getValue(String::class.java),
                        alternativeNames = channel.child("alt").getValue(String::class.java)
                    )
                    if (RescueChannelIdentityPolicy191.matchesBackupChannel(identity, recoverySession191.backupName116)) {
                        val links = channel.child("links")
                        if (links.exists()) {
                            for (link in links.children) {
                                val url = com.rabie.tv2.domain.sources.RescueLinkCollectionPolicy191.legacyUrl(
                                    link.child("url").getValue(String::class.java),
                                    link.getValue(String::class.java)
                                )
                                backupAddUrl116(url)
                            }
                        }
                    }
                } catch (eC11: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eC11) }
            }
        }
    } catch (eP11: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eP11) }
}


internal fun MainFailoverScope191.processRescueSnap116(snapR: com.google.firebase.database.DataSnapshot) {
    try {
        for (section in snapR.children) {
            for (channel in section.children) {
                try {
                    val identity = PanelRescueChannelIdentity191(
                        key = channel.key ?: "",
                        name = channel.child("name").getValue(String::class.java),
                        aliases = channel.child("aliases").getValue(String::class.java)
                    )
                    if (RescueChannelIdentityPolicy191.matchesPanelRescueChannel(identity, recoverySession191.backupName116)) {
                        val links = com.rabie.tv2.domain.sources.RescueLinkCollectionPolicy191.panelUrls(
                            channel.child("l1").getValue(String::class.java),
                            channel.child("l2").getValue(String::class.java),
                            channel.child("l3").getValue(String::class.java),
                            channel.child("l4").getValue(String::class.java)
                        )
                        for (url in links) backupAddUrl116(url)
                    }
                } catch (eC12: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eC12) }
            }
        }
    } catch (eP13: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eP13) }
}


internal fun MainFailoverScope191.tryBackupForCurrent(): Boolean {
    if(primaryLive151() && !recoverySession191.liveGate151.sent){signalLive151();return true}
    val liveChannel = playbackResources191.channelReady && getT(playbackResources191.currentCh) == "live"
    val name = if (liveChannel) playbackResources191.currentCh.n else null
    val eligible = liveChannel && !name.isNullOrBlank()
    val key = if (eligible) liveKey136() else ""
    val decision = FailoverRescuePolicy191.decide(
        eligibleLiveChannel = eligible,
        sameRequest = eligible && recoverySession191.backupRequestKey136 == key,
        requestBusy = recoverySession191.backupBusy116,
        nextLinkAvailable = recoverySession191.backupIdx116 < recoverySession191.backupUrls116.size,
        hasMatchedLinks = recoverySession191.backupUrls116.isNotEmpty()
    )
    if (decision.resetRequest) {
        recoverySession191.backupRequestGeneration136++
        recoverySession191.backupRequestKey136 = key
        recoverySession191.backupBusy116 = false
        recoverySession191.backupName116 = normN116(name!!)
        recoverySession191.backupIdx116 = 0; recoverySession191.backupUrls116.clear()
        recoverySession191.rescuePlaybackUrl135 = ""; recoverySession191.rescuePlaybackKey135 = ""
    }
    when (decision.action) {
        FailoverRescueDecision191.Action.NOT_APPLICABLE -> return false
        FailoverRescueDecision191.Action.REQUEST_IN_PROGRESS -> return true
        FailoverRescueDecision191.Action.PLAY_NEXT -> { playBackupAt116(); return true }
        FailoverRescueDecision191.Action.EXHAUSTED -> {
            addDebug("Rescue136: all matched rescue links attempted")
            recoverySession191.rescuePlaybackUrl135 = ""; recoverySession191.rescuePlaybackKey135 = ""
            return false
        }
        FailoverRescueDecision191.Action.FETCH_LINKS -> Unit
    }
    val targetName = name!!
    recoverySession191.backupBusy116 = true
    val generation = ++recoverySession191.backupRequestGeneration136
    val completion = RescueSourceCompletionOwner191(expectedSources = 2)
    val fromPanel = java.util.ArrayList<String>()
    val fromLegacy = java.util.ArrayList<String>()
    fun valid(): Boolean = !isFinishing && playbackResources191.channelReady &&
        key == liveKey136() && generation == recoverySession191.backupRequestGeneration136
    fun finish() {
        if (!valid()) return
        recoverySession191.backupBusy116 = false
        recoverySession191.backupUrls116.clear()
        for (url in fromPanel + fromLegacy) backupAddUrl116(url)
        addDebug("Rescue136: panel=" + fromPanel.size + "; legacy=" + fromLegacy.size + "; unique=" + recoverySession191.backupUrls116.size)
        if (recoverySession191.backupUrls116.isNotEmpty()) playBackupAt116()
        else {
            addDebug("Rescue136: no matching accessible links for " + targetName)
            if(primaryLive151() && recoverySession191.liveGate151.sent){recoverySession191.liveGate151.recovered();recoverySession191.liveRetry151=false;val now=android.os.SystemClock.elapsedRealtime();recoverySession191.liveSelectedAt151=now;recoverySession191.liveProgressAt151=now}
            uiTasks191.handler.postDelayed({ if (valid()) reprepareCurrent() }, 2000L)
        }
    }
    fun complete(snapshot: com.google.firebase.database.DataSnapshot?, panel: Boolean) {
        if (!completion.canAccept(valid())) return
        if (snapshot != null) {
            recoverySession191.backupUrls116.clear()
            if (panel) processRescueSnap116(snapshot) else processBackupSnap116(snapshot)
            (if (panel) fromPanel else fromLegacy).addAll(recoverySession191.backupUrls116)
            recoverySession191.backupUrls116.clear()
        }
        when (completion.sourceCompleted(valid())) {
            RescueSourceCompletionOwner191.Completion.FINISH -> finish()
            RescueSourceCompletionOwner191.Completion.WAITING,
            RescueSourceCompletionOwner191.Completion.REJECTED -> Unit
        }
    }
    addDebug("Rescue136: fetching both rescue sources for " + targetName)
    val db = com.google.firebase.database.FirebaseDatabase.getInstance()
    db.getReference("rescue/channels").get()
        .addOnSuccessListener { complete(it, true) }
        .addOnFailureListener { addDebug("Rescue136: panel fetch failed " + it.javaClass.simpleName); complete(null, true) }
    db.getReference("backup_links").get()
        .addOnSuccessListener { complete(it, false) }
        .addOnFailureListener { addDebug("Rescue136: legacy fetch failed " + it.javaClass.simpleName); complete(null, false) }
    uiTasks191.handler.postDelayed({
        if (completion.claimTimeout(valid())) {
            addDebug("Rescue136: fetch timeout")
            finish()
        }
    }, 10000L)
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
