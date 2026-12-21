package com.rabie.tv2.features.player.recovery

import com.rabie.tv2.domain.model.ServerRecord as Server;

import com.rabie.tv2.features.player.binding.MainLiveRecoveryScope191

import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import java.io.*;
import java.util.*;
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.features.cast.service.CastProxyService143
import com.rabie.tv2.features.login.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.domain.account.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.core.common.ui.getT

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
    val recoveryAttempt = recoverySession191.playbackRecovery191.begin("live-player-error", Int.MAX_VALUE) ?: return true
    val action = recoverySession191.liveErrors136.record(key, android.os.SystemClock.elapsedRealtime())
    showLoading(true)
    if (action == 0) {
        // A different rescue URL can fail immediately; don't lose that real error as a duplicate.
        uiTasks191.handler.postDelayed({
            recoverySession191.playbackRecovery191.deliverIfCurrent(recoveryAttempt) {
                if (!isFinishing && playbackResources191.channelReady && liveKey136() == key && playbackResources191.exoPlayer?.playerError != null) {
                    handleLiveError136()
                }
            }
        }, 1100L)
        return true
    }
    if (action >= 2) {
        addDebug("Rescue136: repeated live error; requesting rescue links")
        var backupStarted = false
        recoverySession191.playbackRecovery191.deliverIfCurrent(recoveryAttempt) { backupStarted = tryBackupForCurrent() }
        if (backupStarted) return true
        addDebug("Rescue136: no further rescue link")
    } else addDebug("Rescue136: retry original source first")
    uiTasks191.handler.postDelayed({
        recoverySession191.playbackRecovery191.deliverIfCurrent(recoveryAttempt) {
            if (!isFinishing && playbackResources191.channelReady && liveKey136() == key) reprepareCurrent()
        }
    }, 2000L)
    return true
}

internal fun MainLiveRecoveryScope191.recoverLive135(): Boolean {
    if(primaryLive151()){signalLive151();return true}
    if (!playbackResources191.channelReady || !getT(playbackResources191.currentCh).equals("live")) return false
    // Recovery history belongs to the active source as well as the channel. A failover to
    // another server must not inherit the previous server's cooldown/rescue counter.
    val key = sourceRuntime191.activeServerId + "|" + playbackResources191.currentCh.id + "|" + playbackResources191.currentCh.n
    val now = android.os.SystemClock.elapsedRealtime()
    val recoveryAttempt = recoverySession191.playbackRecovery191.begin("live-watchdog", Int.MAX_VALUE) ?: return true
    val decision = recoverySession191.liveRecoveryWindow135.record(key, now)
    if (decision == com.rabie.tv2.domain.recovery.LiveRecoveryWindow191.Decision.COOLDOWN) return true
    recoverySession191.videoFrameAt135 = 0L
    showLoading(true)
    if (decision == com.rabie.tv2.domain.recovery.LiveRecoveryWindow191.Decision.REQUEST_RESCUE) {
        var backupStarted = false
        recoverySession191.playbackRecovery191.deliverIfCurrent(recoveryAttempt) { backupStarted = tryBackupForCurrent() }
        if (backupStarted) return true
    }
    recoverySession191.playbackRecovery191.deliverIfCurrent(recoveryAttempt) { reprepareCurrent() }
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

internal fun MainLiveRecoveryScope191.isLive(): Boolean { try { if (playbackResources191.channelReady) { var t: String = getT(playbackResources191.currentCh); return t != null && t.equals("live") } } catch (eIL: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eIL) }; return true }

internal fun MainLiveRecoveryScope191.freezeStart9() {
try {
if (recoverySession191.freezeRun9 != null) return
var rr: Runnable = object : Runnable {
public override fun run() {
try { freezeCheck9() } catch (eF0: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eF0) }
recoverySession191.freezeRun9 = this
uiTasks191.handler.postDelayed(this, 6000)
}
}
recoverySession191.freezeRun9 = rr
uiTasks191.handler.postDelayed(rr, 6000)
} catch (eF1: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eF1) }
}

internal fun MainLiveRecoveryScope191.freezeStop9() { try { recoverySession191.freezeRun9?.let { uiTasks191.handler.removeCallbacks(it) }; recoverySession191.freezeRun9 = null; recoverySession191.freezePos9 = -1; recoverySession191.freezeBad9 = 0 } catch (eF2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eF2) } }

internal fun MainLiveRecoveryScope191.freezeCheck9() = freezeGuard191.check()

internal fun MainLiveRecoveryScope191.startMirrorRace() {
    try {
        if (sourceRuntime191.failover.servers.isEmpty()) return
        smartPlayback191.smartMirrorIdx = (smartPlayback191.smartMirrorIdx + 1) % sourceRuntime191.failover.servers.size
        val candidate = sourceRuntime191.failover.servers[smartPlayback191.smartMirrorIdx]
        if (candidate.id == sourceRuntime191.activeServerId) return
        var url = candidate.url?.trim().orEmpty()
        if (url.isEmpty()) return
        url += if (url.contains("?")) "&" else "?"
        url += "smart_race_" + System.currentTimeMillis()
        val isCurrent = sourceActivationLease(sourceRuntime191.activeServerId)
        serverReachabilityProbe191.probe(url, "HEAD", 5000, 5000) { code ->
            uiTasks191.handler.post {
                if (!isCurrent()) return@post
                addDebug("سباق المرايا: " + candidate.name + " → " + (code?.toString() ?: "فشل"))
            }
        }
    } catch (error: Exception) { Diag.swallowed(error) }
}

internal fun MainLiveRecoveryScope191.tryReturnToPrimary() {
    try {
        val failover = sourceRuntime191.failover
        if (failover.index <= 0 || failover.busy || failover.servers.isEmpty()) return
        val primary = failover.servers[0]
        if (primary.id == sourceRuntime191.activeServerId) return
        var url = primary.url?.takeIf { it.isNotEmpty() } ?: primary.mac?.takeIf { it.isNotEmpty() } ?: return
        if (!url.startsWith("http", ignoreCase = true)) url = "http://" + url
        val isCurrent = sourceActivationLease(sourceRuntime191.activeServerId)
        serverReachabilityProbe191.probe(url, "GET", 4000, 4000) { code ->
            if (code == null || code <= 0) return@probe
            uiTasks191.handler.post {
                if (isCurrent() && !isFinishing && !isDestroyed) {
                    failoverTo(0, "رجوع تلقائي للسيرفر الأساسي")
                }
            }
        }
    } catch (error: Exception) { Diag.swallowed(error) }
}
// ═══════ نهاية محرك التبديل ═══════

internal fun MainLiveRecoveryScope191.stopHeartbeat() { heartbeatTaskOwner191.stop(); recoverySession191.bufferingStartTime = 0; }
