package com.rabie.tv2.features.playback.recovery

import com.rabie.tv2.features.playback.binding.MainLiveRecoveryScope191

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
import com.rabie.tv2.core.memory.*
import com.rabie.tv2.features.cast.service.CastProxyService143
import com.rabie.tv2.features.login.*
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.core.diagnostics.Diag
import com.rabie.tv2.domain.account.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.playback.player.MainPlayer.*
import com.rabie.tv2.features.sources.m3u.*
import com.rabie.tv2.features.sources.servers.MainFailover.*
import com.rabie.tv2.core.ui.getT

// ═══════════════════════════════════════════════════════════════════
// MainLiveRecovery.kt — مراقبة البث المباشر والتعافي من التقطيع/التجمد
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════

internal fun MainLiveRecoveryScope191.primaryLive151():Boolean=playbackResources191.channelReady && getT(playbackResources191.currentCh)=="live" && !castOwner191.casting && !CastProxyService143.active && recoverySession191.rescuePlaybackUrl135.isEmpty()

internal fun MainLiveRecoveryScope191.signalLive151(started: Long = android.os.SystemClock.elapsedRealtime()) = recoveryWatch191.signal(started)

internal fun MainLiveRecoveryScope191.liveKey136(): String = sourceRuntime191.activeServerId + "|" + playbackResources191.currentCh.id + "|" + playbackResources191.currentCh.n

internal fun MainLiveRecoveryScope191.handleLiveError136(): Boolean {
    if (!playbackResources191.channelReady || getT(playbackResources191.currentCh) != "live") return false
    if(primaryLive151()){signalLive151();return true}
    val key = liveKey136()
    val action = recoverySession191.liveErrors136.record(key, android.os.SystemClock.elapsedRealtime())
    showLoading(true)
    if (action == 0) {
        // A different rescue URL can fail immediately; don't lose that real error as a duplicate.
        uiTasks191.handler.postDelayed({
            if (!isFinishing && playbackResources191.channelReady && liveKey136() == key && playbackResources191.exoPlayer?.playerError != null) handleLiveError136()
        }, 1100L)
        return true
    }
    if (action >= 2) {
        addDebug("Rescue136: repeated live error; requesting rescue links")
        if (tryBackupForCurrent()) return true
        addDebug("Rescue136: no further rescue link")
    } else addDebug("Rescue136: retry original source first")
    uiTasks191.handler.postDelayed({
        if (!isFinishing && playbackResources191.channelReady && liveKey136() == key) reprepareCurrent()
    }, 2000L)
    return true
}

internal fun MainLiveRecoveryScope191.recoverLive135(): Boolean {
    if(primaryLive151()){signalLive151();return true}
    if (!playbackResources191.channelReady || !getT(playbackResources191.currentCh).equals("live")) return false
    val key = playbackResources191.currentCh.id + "|" + playbackResources191.currentCh.n
    if (key != recoverySession191.recoveryKey135) { recoverySession191.recoveryKey135 = key; recoverySession191.recoveryEvents135.clear(); recoverySession191.recoveryLast135 = 0L }
    val now = android.os.SystemClock.elapsedRealtime()
    if (now - recoverySession191.recoveryLast135 < 7000L) return true
    while (!recoverySession191.recoveryEvents135.isEmpty() && now - recoverySession191.recoveryEvents135.peekFirst() > 120000L) recoverySession191.recoveryEvents135.removeFirst()
    recoverySession191.recoveryEvents135.addLast(now); recoverySession191.recoveryLast135 = now; recoverySession191.videoFrameAt135 = 0L
    showLoading(true)
    if (recoverySession191.recoveryEvents135.size >= 3) {
        recoverySession191.recoveryEvents135.clear()
        if (tryBackupForCurrent()) return true
    }
    reprepareCurrent()
    return true
}

internal fun MainLiveRecoveryScope191.startHeartbeat() {
// start() retires the previous generation atomically; avoid a separate stop/start gap.
recoverySession191.bufferingStartTime = 0
recoverySession191.stallStage = 0
heartbeatTaskOwner191.start { heartbeatCoordinator191.create() }
}
// ═══════ 🔄 محرك التبديل التلقائي بين السيرفرات ═══════
// القاعدة: قائمة سيرفرات مرتبة (Firebase users/{u}/servers = "id1,id2,id3" أو كل السيرفرات المحفوظة محلياً)
// التبديل: عند خطأ تشغيل متكرر أو تقطيع 45 ثانية → السيرفر التالي + استئناف نفس المحتوى
// الرجوع: كل 10 دقائق فحص السيرفر الأساسي؛ إن كان حياً يرجع إليه تلقائياً

/** Compatibility entrypoint. The real source loader owns authentication and errors.
 * A guessed portal.php preflight must not gate server/load.php or discard good cache. */
internal fun MainLiveRecoveryScope191.startLiveVerify(cacheShown: Boolean) {
    serverVerification191.start(isFinishing || isDestroyed, cacheShown, navigationState191.loadedThisSession, System.currentTimeMillis()) {
        navigationState191.forceReload = true
        navigationState191.loadedThisSession = false
        loadData()
        maybeShowFirebaseWelcome()
    }
}

internal fun MainLiveRecoveryScope191.isLive(): Boolean { try { if (playbackResources191.channelReady) { var t: String = getT(playbackResources191.currentCh); return t != null && t.equals("live") } } catch (eIL: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eIL) }; return true }

internal fun MainLiveRecoveryScope191.freezeStart9() {
try {
if (recoverySession191.freezeRun9 != null) return
var rr: Runnable = object : Runnable {
public override fun run() {
try { freezeCheck9() } catch (eF0: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eF0) }
recoverySession191.freezeRun9 = this
uiTasks191.handler.postDelayed(this, 6000)
}
}
recoverySession191.freezeRun9 = rr
uiTasks191.handler.postDelayed(rr, 6000)
} catch (eF1: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eF1) }
}

internal fun MainLiveRecoveryScope191.freezeStop9() { try { recoverySession191.freezeRun9?.let { uiTasks191.handler.removeCallbacks(it) }; recoverySession191.freezeRun9 = null; recoverySession191.freezePos9 = -1; recoverySession191.freezeBad9 = 0 } catch (eF2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eF2) } }

internal fun MainLiveRecoveryScope191.freezeCheck9() = freezeGuard191.check()

internal fun MainLiveRecoveryScope191.startMirrorRace() {
try {
if (sourceRuntime191.failover.servers.isEmpty()) return
smartPlayback191.smartMirrorIdx = (smartPlayback191.smartMirrorIdx + 1) % sourceRuntime191.failover.servers.size
var cand: Server = sourceRuntime191.failover.servers.get(smartPlayback191.smartMirrorIdx)
if (cand.id.equals(sourceRuntime191.activeServerId)) return
var u3: String = (if (cand.url != null) cand.url.trim() else "") ?: ""
if (u3.isEmpty()) return
if (u3.contains("?")) u3 += "&" else u3 += "?"
u3 += "smart_race_" + System.currentTimeMillis()
Thread(object : Runnable { public override fun run() {
try {
var c3: java.net.HttpURLConnection = (java.net.URL(u3).openConnection() as java.net.HttpURLConnection)
c3.setRequestMethod("HEAD"); c3.setConnectTimeout(5000); c3.setReadTimeout(5000)
var code3: Int = c3.getResponseCode(); try { c3.disconnect() } catch (e3: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e3) }
addDebug("سباق المرايا: " + cand.name + " → " + code3)
} catch (e3: Exception) { addDebug("سباق المرايا: " + cand.name + " → فشل") }
} }).start()
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
}

internal fun MainLiveRecoveryScope191.tryReturnToPrimary() {
try {
if (sourceRuntime191.failover.index <= 0 || sourceRuntime191.failover.busy || sourceRuntime191.failover.servers.isEmpty()) return;
var p: Server = sourceRuntime191.failover.servers.get(0)
if (p.id.equals(sourceRuntime191.activeServerId)) return;
var host: String = (if (p.url != null && !p.url!!.isEmpty()) p.url else (if (p.mac != null && !p.mac!!.isEmpty()) p.mac else ""))
if (host == null || host.isEmpty()) return;
if (!host.startsWith("http")) host = "http://" + host;
Thread(object : Runnable {
 public override fun run() {
try {
var c: java.net.HttpURLConnection = java.net.URL(host).openConnection() as java.net.HttpURLConnection
c.setConnectTimeout(4000); c.setReadTimeout(4000); c.setRequestMethod("GET");
var code: Int = c.getResponseCode();
try { c.disconnect(); } catch (e2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e2) }
if (code > 0) uiTasks191.handler.post({ -> failoverTo(0, "رجوع تلقائي للسيرفر الأساسي") });
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
}
}).start();
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
}
// ═══════ نهاية محرك التبديل ═══════

internal fun MainLiveRecoveryScope191.stopHeartbeat() { heartbeatTaskOwner191.stop(); recoverySession191.bufferingStartTime = 0; }
