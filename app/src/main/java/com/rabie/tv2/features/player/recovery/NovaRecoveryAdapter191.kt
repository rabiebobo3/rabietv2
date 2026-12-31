package com.rabie.tv2.features.player.recovery

import com.rabie.tv2.features.player.binding.NovaRecoveryAdapter191Scope191

import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import java.io.*;
import java.util.*;
import org.json.JSONObject;
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.domain.catalogue.CatalogueSessionCoordinator
import com.rabie.tv2.domain.catalogue.CatalogueSessionPort
import com.rabie.tv2.features.player.player.MainPlayer.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.core.common.ui.getT

// Nova adapter boundary: NovaRecoveryAdapter191. Existing provider/playback order retained.

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun NovaRecoveryAdapter191Scope191.novaError9(error: PlaybackException) {
if (!novaSession191.novaOn9 && handleLiveError136()) return
try {
var httpC: Int = -1
try { httpC = (error.cause as? androidx.media3.datasource.HttpDataSource.InvalidResponseCodeException)?.responseCode ?: -1 } catch (eHC: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eHC) }
try {
var nm: String = error.errorCodeName
novaSession191.novaLastErr9 = nm + (if (httpC > 0) " · http=" + httpC else "")
var nmC: String = (if (playbackResources191.channelReady && playbackResources191.currentCh.n != null) playbackResources191.currentCh.n else "")

} catch (eD9: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eD9) }
var ioErr: Boolean = error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED || error.errorCode == PlaybackException.ERROR_CODE_IO_UNSPECIFIED || error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT || error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS
when (com.rabie.tv2.domain.recovery.NovaErrorRecoveryPolicy191.decide(
    httpC,
    ioErr,
    novaSession191.novaCand9 + 1 < novaSession191.novaQ9.size,
    novaSession191.novaQuick9
)) {
    com.rabie.tv2.domain.recovery.NovaErrorRecoveryPolicy191.Action.REQUIRE_SESSION_RENEWAL -> {
        if (novaRecoverSessionAfterLinkFailure9()) return
        novaFail9("رفض السيرفر التشغيل بعد تجديد الجلسة")
        return
    }
    com.rabie.tv2.domain.recovery.NovaErrorRecoveryPolicy191.Action.RETRY_RATE_LIMIT -> {
        val delayMillis = com.rabie.tv2.domain.recovery.NovaErrorRecoveryPolicy191.rateLimitDelayMillis(novaSession191.novaQuick9)!!
        novaSession191.novaQuick9++
        val my: Int = novaSession191.novaSeq9
        val selectedChannel: Ch? = novaSession191.novaCh9
        val commandGeneration: Long = playbackCommands191.generation()
        uiTasks191.handler.postDelayed({
            try {
                if (recoveryOwnerCurrent191(commandGeneration, my, selectedChannel) && novaSession191.novaQ9.isNotEmpty()) {
                    novaSession191.novaPend9 = -1
                    val uu: String = novaSession191.novaQ9[Math.min(novaSession191.novaCand9, novaSession191.novaQ9.size - 1)]
                    novaStart9(uu)
                }
            } catch (eQ1: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eQ1) }
        }, delayMillis)
        return
    }
    com.rabie.tv2.domain.recovery.NovaErrorRecoveryPolicy191.Action.RATE_LIMIT_EXHAUSTED -> {
        novaSession191.novaQuick9 = 0
        novaFail9("السيرفر رفض الاتصال (" + httpC + ") — انتظر دقيقة ثم أعد المحاولة")
        return
    }
    com.rabie.tv2.domain.recovery.NovaErrorRecoveryPolicy191.Action.REFILL_LINK -> {
        try { novaSession191.novaPhase9 = "انقطاع — طلب رابط بعد صبر الحرس" } catch (eP1: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eP1) }
        novaRefill9("انقطاع الاتصال")
        return
    }
    com.rabie.tv2.domain.recovery.NovaErrorRecoveryPolicy191.Action.NEXT_CANDIDATE -> {
        novaSession191.novaCand9++
        novaResolve9()
        return
    }
    com.rabie.tv2.domain.recovery.NovaErrorRecoveryPolicy191.Action.TRY_SESSION_RENEWAL -> {
        if (novaRecoverSessionAfterLinkFailure9()) return
        novaFail9("فشل التشغيل")
    }
}
} catch (eNE: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eNE) }
}

/** refill8453 حرفياً: تجديد الوصلة قبل النفاد — تهدئة 12ث · حد أربع طلبات */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun NovaRecoveryAdapter191Scope191.novaRefill9(why: String) {
try {
if (novaSession191.novaCh9 == null || novaSession191.novaRefillBusy9) return
var now: Long = System.currentTimeMillis()
when (com.rabie.tv2.domain.recovery.NovaRefillPolicy191.decide(now, novaSession191.novaRefillAt9, novaSession191.novaRefillN9)) {
    com.rabie.tv2.domain.recovery.NovaRefillPolicy191.Action.COOLDOWN -> return
    com.rabie.tv2.domain.recovery.NovaRefillPolicy191.Action.EXHAUSTED -> {
        try { novaFail9("تعذّر التشغيل بعد كل المحاولات") } catch (eRF9: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eRF9) }
        return
    }
    com.rabie.tv2.domain.recovery.NovaRefillPolicy191.Action.REQUEST -> {
        novaSession191.novaRefillBusy9 = true
        novaSession191.novaRefillAt9 = now
        novaSession191.novaRefillN9++
        novaFetchLink9(novaSession191.novaCh9!!, true)
    }
}
} catch (eNF: Exception) { novaSession191.novaRefillBusy9 = false }
}

/** recover8449 حرفياً: ① البديل/HLS ⇒ ② تجديد جلسة البوابة ⇒ ③ إعادة اتصال خلال 3 ثوانٍ */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun NovaRecoveryAdapter191Scope191.novaRecover9(why: String) {
var ownedAttempt: Long = -1L
try {
if (novaSession191.novaRecoverBusy9) return
if (novaSession191.novaCh9 == null) return
val recoveryNow = System.currentTimeMillis()
if (com.rabie.tv2.domain.recovery.NovaStallRecoveryPolicy191.insideCloseCooldown(recoveryNow, novaSession191.novaClosedAt9)) {
    try { novaSession191.novaPhase9 = "صبر الحرس قبل أي محاولة…" } catch (ePR: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(ePR) }
    novaFetchLink9(novaSession191.novaCh9!!, true)
    return
}
val stallDecision = com.rabie.tv2.domain.recovery.NovaStallRecoveryPolicy191.nextStep(
    novaSession191.novaStallStep9,
    novaSession191.novaCand9 + 1 < novaSession191.novaQ9.size
)
novaSession191.novaStallStep9 = stallDecision.step
when (stallDecision.action) {
    com.rabie.tv2.domain.recovery.NovaStallRecoveryPolicy191.Action.NEXT_CANDIDATE -> {
        novaSession191.novaCand9++
        novaResolve9()
    }
    com.rabie.tv2.domain.recovery.NovaStallRecoveryPolicy191.Action.NO_CANDIDATE -> {
        novaSession191.novaStallStep9 = 2
        novaRecover9("لا بديل")
    }
    com.rabie.tv2.domain.recovery.NovaStallRecoveryPolicy191.Action.RECONNECT_AND_REFETCH -> {
        try { reconnectStalkerIfNeeded() } catch (eR4: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eR4) }
        novaFetchLink9(novaSession191.novaCh9!!, true)
    }
    com.rabie.tv2.domain.recovery.NovaStallRecoveryPolicy191.Action.DELAYED_REFETCH -> {
val my: Int = novaSession191.novaSeq9
val c3: Ch? = novaSession191.novaCh9
val commandGeneration: Long = playbackCommands191.generation()
val attempt: Long = novaSession191.novaRecoveryAttemptOwner191.begin()
ownedAttempt = attempt
novaSession191.novaRecoverBusy9 = true
uiTasks191.handler.postDelayed({
try {
// Only the attempt that set busy may clear it. A stale attempt must never unlock a newer one.
// Keep ownership validation and request dispatch inside the same attempt gate.
// Otherwise a new selection could invalidate the attempt after busy is cleared but
// before the old callback starts its network request.
if (!novaSession191.novaRecoveryAttemptOwner191.finishIfCurrent(attempt) {
    novaSession191.novaRecoverBusy9 = false
    if (recoveryOwnerCurrent191(commandGeneration, my, c3) && c3 != null) {
        novaFetchLink9(c3, false)
    }
}) return@postDelayed
} catch (eR5: Exception) {
novaSession191.novaRecoveryAttemptOwner191.finishIfCurrent(attempt) { novaSession191.novaRecoverBusy9 = false }
com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eR5)
}
}, 3000L)
    }
}
} catch (eNC: Exception) {
if (ownedAttempt >= 0L) novaSession191.novaRecoveryAttemptOwner191.finishIfCurrent(ownedAttempt) { novaSession191.novaRecoverBusy9 = false }
com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eNC)
}
}

/** A delayed Nova callback must still own both the command generation and Nova selection. */
private fun NovaRecoveryAdapter191Scope191.recoveryOwnerCurrent191(
    commandGeneration: Long,
    novaSequence: Int,
    channel: Ch?
): Boolean = playbackCommands191.isGenerationCurrent(commandGeneration) &&
    playbackCommands191.state() == com.rabie.tv2.domain.playback.PlaybackCommandOwner191.State.ACTIVE &&
    novaSession191.novaOn9 && novaSession191.novaSeq9 == novaSequence &&
    channel != null && novaSession191.novaCh9 === channel

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun NovaRecoveryAdapter191Scope191.novaFail9(msg: String) {
try { zapCardHide116() } catch (eZC3: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eZC3) }
try {
try { if (playbackResources191.channelReady && getT(playbackResources191.currentCh).equals("live") && tryBackupForCurrent()) return } catch (eBF9: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eBF9) }
if (novaSession191.novaShadowI9 < novaSession191.novaShadowQ9.size) {
var sh: Ch = novaSession191.novaShadowQ9.get(novaSession191.novaShadowI9)
novaSession191.novaShadowI9++

playNovaPlay(sh, novaSession191.novaPosI9)
return
}
} catch (eSH: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eSH) }
try {
if (!novaSession191.novaXBuilt9) { if (!novaSession191.novaXbusy9) { novaSession191.novaXBuilt9 = true; novaSession191.novaXbusy9 = true; novaBuildCross9(msg) }; return }
if (novaSession191.novaXI9 < novaSession191.novaXQ9.size) {
var xC: Ch = novaSession191.novaXQ9.get(novaSession191.novaXI9)
novaSession191.novaXI9++

try { var mk9: String = cleanChName(if (novaSession191.novaCh9 != null && novaSession191.novaCh9!!.n != null) novaSession191.novaCh9!!.n else ""); if (!mk9.isEmpty() && !xC.g.isEmpty()) { var joM9: org.json.JSONObject = org.json.JSONObject(com.rabie.tv2.core.settings.SettingsFeatureAccess191.readString(screenPreferences191.settingsPref, "shadow_mem9", "{}")); if (joM9.has(mk9) || joM9.length() < 30) { joM9.put(mk9, xC.g); com.rabie.tv2.core.settings.SettingsFeatureAccess191.write(screenPreferences191.settingsPref, "shadow_mem9", com.rabie.tv2.domain.settings.SettingValue191.Text(joM9.toString())) } } } catch (eM9: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eM9) }
playNovaPlay(xC, novaSession191.novaPosI9)
return
}
} catch (eXH: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eXH) }
try {
novaSession191.novaOn9 = false
novaStopGuard9()
try { novaSession191.novaStartRun9?.let { uiTasks191.handler.removeCallbacks(it) } } catch (eX1: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eX1) }
showLoading(false)
var nmF: String = (if (novaSession191.novaCh9 != null && novaSession191.novaCh9!!.n != null) novaSession191.novaCh9!!.n else "")

} catch (eNX: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eNX) }
}

/** create_link جديد — القديم ميت قبل الطلب دائماً · قراءة الرد حرفياً كما في playStalkerLive */
/** Kept for source compatibility. Resolving neighbours can consume a portal play session. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun NovaRecoveryAdapter191Scope191.novaArmStartWatch9() {
try { novaSession191.novaStartRun9?.let { uiTasks191.handler.removeCallbacks(it) } } catch (eS0: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eS0) }
var my: Int = novaSession191.novaSeq9
var r: Runnable = object : Runnable {
public override fun run() {
try {
if (my != novaSession191.novaSeq9 || isFinishing || isDestroyed) return
if (novaSession191.novaStarted9) return
var st: Int = try { playbackResources191.exoPlayer!!.getPlaybackState() } catch (eS2: Exception) { -1 }
if (st != androidx.media3.common.Player.STATE_IDLE && st != androidx.media3.common.Player.STATE_ENDED) { uiTasks191.handler.postDelayed(this, 15000); return }
if (novaSession191.novaCand9 + 1 < novaSession191.novaQ9.size) { novaSession191.novaCand9++; novaResolve9(); return }
uiTasks191.handler.postDelayed(this, 20000)
} catch (eS3: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eS3) }
}
}
novaSession191.novaStartRun9 = r
uiTasks191.handler.postDelayed(r, 25000)
}

/** liveGuard حرفياً: تجميع >12ث ⇒ سلّم · وقوف >3.5ث ⇒ قفزة حافة ×2 ثم سلّم · جاهز-لا-يعمل ⇒ استئناف · مخزن منخفض ⇒ refill */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun NovaRecoveryAdapter191Scope191.novaArmGuard9() {
try {
if (novaSession191.novaGuardOn9) return
novaSession191.novaGuardOn9 = true
val guardAttempt = novaSession191.novaGuardAttemptOwner191.begin()
var r: Runnable = object : Runnable {
public override fun run() {
try {
if (!novaSession191.novaGuardOn9 || !novaSession191.novaGuardAttemptOwner191.isCurrent(guardAttempt)) return
if(primaryLive151()){uiTasks191.handler.postDelayed(this,1000);return}
var p: androidx.media3.exoplayer.ExoPlayer? = playbackResources191.exoPlayer
var c: Ch? = novaSession191.novaCh9
var now: Long = System.currentTimeMillis()
if (p == null || c == null || !novaSession191.novaOn9) { uiTasks191.handler.postDelayed(this, 1000); return }
try { if (now < sourceRuntime191.failover.quietUntil) { uiTasks191.handler.postDelayed(this, 1000); return } } catch (eG0: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eG0) }
try {
if (pictureFrozen135() && recoverLive135()) { uiTasks191.handler.postDelayed(this, 1000); return }
var st: Int = p.getPlaybackState()
if (st == androidx.media3.common.Player.STATE_BUFFERING) {
if (novaSession191.novaBufFrom9 == 0L) novaSession191.novaBufFrom9 = now
else if (com.rabie.tv2.domain.recovery.NovaPlaybackGuardPolicy191.bufferingExpired(now, novaSession191.novaBufFrom9)) { novaSession191.novaBufFrom9 = 0L; if (!recoverLive135()) novaRecover9("تجميع طويل") }
} else novaSession191.novaBufFrom9 = 0L
if (st == androidx.media3.common.Player.STATE_READY && p.isPlaying()) {
var pos: Long = try { p.getCurrentPosition() } catch (eG1: Exception) { 0L }
if (pos != novaSession191.novaPosVal9) { novaSession191.novaPosVal9 = pos; novaSession191.novaPosAt9 = now }
else if (com.rabie.tv2.domain.recovery.NovaPlaybackGuardPolicy191.positionStalled(now, novaSession191.novaPosAt9)) {
novaSession191.novaPosAt9 = 0L
if (recoverLive135()) { uiTasks191.handler.postDelayed(this, 1000); return }
if (com.rabie.tv2.domain.recovery.NovaPlaybackGuardPolicy191.maySeekBufferedPosition(now, novaSession191.novaJumpAt9, novaSession191.novaJumpN9)) {
novaSession191.novaJumpN9++; novaSession191.novaJumpAt9 = now
try {
var tgt: Long = p.getBufferedPosition() - 1200L
if (tgt < 0) tgt = 0
p.seekTo(tgt); p.setPlayWhenReady(true); p.play()
} catch (eG2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eG2) }
} else { novaSession191.novaJumpN9 = 0; novaRecover9("الصورة واقفة") }
}
} else if (st == androidx.media3.common.Player.STATE_READY && !p.isPlaying()) {
if (novaSession191.novaPosAt9 == 0L) { novaSession191.novaPosAt9 = now; novaSession191.novaPosVal9 = -2 }
else if (novaSession191.novaPosVal9 == -2L && com.rabie.tv2.domain.recovery.NovaPlaybackGuardPolicy191.positionStalled(now, novaSession191.novaPosAt9)) {
novaSession191.novaPosVal9 = -1; novaSession191.novaPosAt9 = 0L
try { p.setPlayWhenReady(true); p.play() } catch (eG3: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eG3) }
}
} else novaSession191.novaPosVal9 = -1
try {
if (st == androidx.media3.common.Player.STATE_READY && p.isPlaying()) {
var buf: Long = p.getBufferedPosition() - p.getCurrentPosition()
if (com.rabie.tv2.domain.recovery.NovaPlaybackGuardPolicy191.shouldRefill(buf, novaSession191.novaRefillN9, novaSession191.novaPosAt9, now)) { novaRefill9("المخزن على وشك النفاد") }
}
} catch (eG4: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eG4) }
} catch (eG5: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eG5) }
uiTasks191.handler.postDelayed(this, 1000)
} catch (eGR: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eGR) }
}
}
uiTasks191.handler.postDelayed(r, 1000)
} catch (eGA: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eGA) }
}

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun NovaRecoveryAdapter191Scope191.novaStopGuard9() { try { novaSession191.novaGuardOn9 = false; novaSession191.novaGuardAttemptOwner191.begin() } catch (eG6: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eG6) } }

/** playNovaPlay — الباب الواحد: إيقاف كامل (القديم ميت) ⇒ create_link جديد ⇒ قائمة مصادر ⇒ تشغيل */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun NovaRecoveryAdapter191Scope191.novaRecoverSessionAfterLinkFailure9(): Boolean {
    val channel = novaSession191.novaCh9 ?: return false
    if (novaSession191.novaRenewed9 || !novaSession191.novaOn9 || !isStalkerServer()) return false
    novaSession191.novaRenewed9 = true
    novaSession191.cancelCrossSourceSearch191()
    val selection = ++novaSession191.novaSeq9
    val commandGeneration = playbackCommands191.generation()
    val activation = sourceActivationLease(sourceRuntime191.activeServerId)
    novaSession191.novaPend9 = -1
    novaSession191.novaRefillBusy9 = false
    var renewalRequested = false
    val port = object : com.rabie.tv2.domain.catalogue.CatalogueSessionPort {
        override fun valid() = recoveryOwnerCurrent191(commandGeneration, selection, channel) && activation()
        override fun ready() = renewalRequested && stalkerSessionState.basePath.isNotEmpty() && stalkerSessionState.token.isNotEmpty()
        override fun reconnecting(): Boolean {
            if (stalkerSessionState.reconnectOnly) renewalRequested = true
            return stalkerSessionState.reconnectOnly
        }
        override fun renew() {
            if (!valid()) return
            renewalRequested = true
            stalkerSessionState.token = "" // A failed-to-start renewal must not accept the previous token.
            reconnectStalkerIfNeeded(force = true)
        }
        override fun resumeCatalogue() {
            if (!valid()) return
            novaSession191.novaQ9.clear()
            novaSession191.novaCand9 = 0
            novaSession191.novaQuick9 = 0
            novaFetchLink9(channel, true)
        }
        override fun showWaiting() {
            if (valid()) { novaSession191.novaPhase9 = "تجديد الجلسة قبل طلب رابط جديد…"; showLoading(true) }
        }
        override fun showTimeout() {
            if (valid()) novaFail9("لم يكتمل تجديد جلسة السيرفر؛ القوائم محفوظة")
        }
        override fun post(work: Runnable, delayMillis: Long) {
            uiTasks191.handler.postDelayed({
                if (valid()) work.run()
            }, delayMillis)
        }
        override fun nowMillis() = android.os.SystemClock.elapsedRealtime()
    }
    com.rabie.tv2.domain.catalogue.CatalogueSessionCoordinator(port).start()
    return true
}
