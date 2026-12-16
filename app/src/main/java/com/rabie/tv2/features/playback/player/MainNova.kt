package com.rabie.tv2.features.playback.player

import com.rabie.tv2.R

import com.rabie.tv2.features.playback.binding.MainNovaScope191

import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.bumptech.glide.Glide;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import java.io.*;
import java.util.*;
import com.rabie.tv2.application.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.diagnostics.Diag
import com.rabie.tv2.features.library.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.playback.player.MainPlayer.*

// Nova adapter boundary: MainNova. Existing provider/playback order retained.

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainNovaScope191.novaResolve9() {
try {
if (novaSession191.novaCh9 == null) return
if (novaSession191.novaCand9 >= novaSession191.novaQ9.size) {
if (novaRecoverSessionAfterLinkFailure9()) return
novaFail9("تعذّر التشغيل بعد " + novaSession191.novaQ9.size + " مصدراً")
return
}
var my: Int = novaSession191.novaSeq9
var u: String = novaSession191.novaQ9.get(novaSession191.novaCand9)
var idxNow: Int = novaSession191.novaCand9
novaSession191.novaPend9 = idxNow
try { novaSession191.novaPhase9 = "تحضير المصدر " + (idxNow + 1) + "/" + novaSession191.novaQ9.size + "…" } catch (eP4: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eP4) }

// Preserve the existing receiver timeout path; local admission must not govern Cast.
if (castConnected191) {
    uiTasks191.handler.postDelayed({
        try {
            if (my == novaSession191.novaSeq9 && novaSession191.novaPend9 == idxNow && !novaSession191.novaStarted9) {
                novaSession191.novaPend9 = -1
                novaSession191.novaCand9 = idxNow + 1
                novaResolve9()
            }
        } catch (eTO: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eTO) }
    }, 12000L)
} else {
val timeout191 = com.rabie.tv2.domain.playback.NovaActiveTimeout191(12000L)
val timeoutRun191 = object : Runnable {
    override fun run() {
        try {
            if (my != novaSession191.novaSeq9 || novaSession191.novaPend9 != idxNow || novaSession191.novaStarted9 || isFinishing || isDestroyed) return
            val player = playbackResources191.exoPlayer
            val eligible = com.rabie.tv2.domain.playback.NovaWatchAdmission191.mayInspect(
                recoverySession191.liveForeground151, player != null, player?.playWhenReady == true)
            if (timeout191.elapsed(android.os.SystemClock.elapsedRealtime(), eligible)) {
                novaSession191.novaPend9 = -1
                novaSession191.novaCand9 = idxNow + 1
                novaResolve9()
            } else uiTasks191.handler.postDelayed(this, 1000L)
        } catch (eTO: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eTO) }
    }
}
uiTasks191.handler.postDelayed(timeoutRun191, 1000L)
}
novaStart9(u)
} catch (eNR: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eNR) }
}

/** onPlayerError حرفياً من NovaPlay */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainNovaScope191.playNovaPlay(c: Ch, pos: Int) {
try {
if (stalkerSessionState.basePath == null || stalkerSessionState.basePath.isEmpty()) { playChannel(c, pos, false); return }
var cmdRaw: String = (if (c.cmd != null && !c.cmd!!.isEmpty()) c.cmd else c.u) ?: ""
if (cmdRaw.isEmpty()) { playChannel(c, pos, false); return }

novaSession191.novaOn9 = true
novaSession191.localUserPaused191 = false
novaSession191.novaSeq9++
try { novaSession191.novaXQ9.clear(); novaSession191.novaXI9 = 0; novaSession191.novaXBuilt9 = false; novaSession191.novaXbusy9 = false } catch (eXR0: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eXR0) }
novaSession191.novaStarted9 = false
novaSession191.novaQuick9 = 0; novaSession191.novaRefillN9 = 0; novaSession191.novaJumpN9 = 0; novaSession191.novaRenewed9 = false; novaSession191.novaCand9 = 0; novaSession191.novaPend9 = -1; novaSession191.novaStallStep9 = 0; novaSession191.novaRecoverBusy9 = false; novaSession191.novaRetryN9 = 0
novaSession191.novaBufFrom9 = 0; novaSession191.novaPosVal9 = -1; novaSession191.novaPosAt9 = 0
novaSession191.novaCh9 = c
novaSession191.novaPosI9 = pos
try {
novaSession191.novaPhase9 = "بدء تشغيل: " + (if (c.n != null) c.n else "")
playbackResources191.currentCh = c
navigationState191.sideExpandId = null
playbackResources191.lastPlayedChannelId = c.id
addToWatchHistory(c)
updateFloatingPermanent()
updateInfoPanel(c)
if (screenViews191.ready_fullChLogo) Glide.with(this).load(c.l).placeholder(R.drawable.app_logo).error(R.drawable.app_logo).into(screenViews191.fullChLogo)
updateFavIcon()
updateFavPanelButton()
} catch (eLB9: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eLB9) }
try { buildShadow9(c) } catch (eBSh: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eBSh) }
try {
if (novaSession191.novaExpStr9 > 0L) {
var days: Long = (novaSession191.novaExpStr9 - System.currentTimeMillis()) / 86400000L
if (days < 7L) { try { Toast.makeText(this@playNovaPlay, "🔔 اشتراك السيرفر ينتهي بعد " + days + " يوم", Toast.LENGTH_LONG).show() } catch (eEX9: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eEX9) } }
}
} catch (eEX0: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eEX0) }
try { sourceRuntime191.failover.quietUntil = System.currentTimeMillis() + 2500L } catch (eP9: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eP9) }
novaStopAll9()
showLoading(true)
var myP: Int = novaSession191.novaSeq9
try { if (myP == novaSession191.novaSeq9) novaFetchLink9(c, false) } catch (ePD9: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(ePD9) }
} catch (ePN: Exception) { try { novaSession191.novaOn9 = false } catch (ePN2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(ePN2) } }
}

/** One recovery per selection: renew, wait, then obtain a NEW link, never replay the old queue. */
