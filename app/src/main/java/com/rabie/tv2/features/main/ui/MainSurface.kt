package com.rabie.tv2.features.main.ui

import com.rabie.tv2.features.main.binding.MainSurfaceScope191

import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import java.io.*;
import java.util.*;
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.domain.playback.SurfaceCoordinator191
import com.rabie.tv2.features.player.player.MainPlayer.*

// ═══════════════════════════════════════════════════════════════════
// MainSurface.kt — تبديل الشاشة الصغيرة/الكبيرة وربط السطح
// (دوال محصورة في MainSurfaceScope191؛ ربط الأسطح يمر عبر SurfaceCoordinator191)
// ═══════════════════════════════════════════════════════════════════

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainSurfaceScope191.applyBoxN(v: androidx.media3.ui.PlayerView, rm: Int, ratio: Float) {
try {
try { v.setResizeMode(rm) } catch (eA0: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eA0) }
var par: android.view.View? = try { v.getParent() as? android.view.View } catch (eA1: Exception) { null }
var lp: android.widget.FrameLayout.LayoutParams? = try { v.getLayoutParams() as? android.widget.FrameLayout.LayoutParams } catch (eA2: Exception) { null }
if (lp == null) return
if (ratio <= 0f) {
try { lp.width = android.widget.FrameLayout.LayoutParams.MATCH_PARENT; lp.height = android.widget.FrameLayout.LayoutParams.MATCH_PARENT; v.setLayoutParams(lp) } catch (eA3: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eA3) }
try { v.requestLayout(); v.invalidate() } catch (eA4: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eA4) }
return
}
var pw: Int = try { par!!.getWidth() } catch (eA5: Exception) { 0 }
var ph: Int = try { par!!.getHeight() } catch (eA6: Exception) { 0 }
if (pw <= 0 || ph <= 0) { pw = getResources().getDisplayMetrics().widthPixels; ph = getResources().getDisplayMetrics().heightPixels }
var nw: Int = pw; var nh: Int = pw
try { nh = (pw / ratio).toInt() } catch (eA7: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eA7) }
if (nh > ph) { nh = ph; nw = (ph * ratio).toInt() }
try { lp.width = nw; lp.height = nh; v.setLayoutParams(lp) } catch (eA8: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eA8) }
try { v.requestLayout(); v.invalidate() } catch (eA9: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eA9) }
} catch (eAB: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eAB) }
}

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainSurfaceScope191.applyResizeN() {
try {
var rm: Int = aspectMode()
try { applyBoxN(screenViews191.smallPV, rm, 0f) } catch (eAA: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eAA) }
try { applyBoxN(screenViews191.fullPV, rm, 0f) } catch (eAB2: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eAB2) }
} catch (eAR: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eAR) }
}

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainSurfaceScope191.surfaceOK(pvv: androidx.media3.ui.PlayerView?): Boolean {
try {
if (pvv == null) return false
var sv: android.view.TextureView? = pvv.getVideoSurfaceView() as? android.view.TextureView
if (sv != null) return sv.isAvailable()
} catch (eSR: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eSR) }
return false
}

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainSurfaceScope191.surfaceReadyN(v: androidx.media3.ui.PlayerView?): Boolean { try { if (v == null) return false; var sv: android.view.TextureView? = v.getVideoSurfaceView() as? android.view.TextureView; if (sv != null) return sv.isAvailable() } catch (eSR: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eSR) }; return false }

// نقل NovaPlay حرفياً: switchTargetView فوري + إعادة تأكيد ×4 كل 150ms (كل إعادة تُصلح ما فات)
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainSurfaceScope191.moveSurfaceN(toFull: Boolean) = surfaceCoordinator191.moveSurfaceN(toFull)

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainSurfaceScope191.moveWhenReadyN(toFull: Boolean, tries: Int) = surfaceCoordinator191.moveWhenReadyN(toFull, tries)

// rebind8465 حرفياً: ربط السطح مباشرة بتجاوز PlayerView
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainSurfaceScope191.rebindN(why: String): Boolean = surfaceCoordinator191.rebindN(why)

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainSurfaceScope191.swapWatchN(tag: String) = surfaceCoordinator191.swapWatchN(tag)

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainSurfaceScope191.toggleSwapN(toFull: Boolean) = surfaceCoordinator191.toggleSwapN(toFull)

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainSurfaceScope191.toggleFull(full: Boolean) = surfaceCoordinator191.toggleFull(full)


/** All Nova player-view detach/bind operations pass through the surface owner. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainSurfaceScope191.detachPlayerSurfaces191() = surfaceCoordinator191.detachBothViews()

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainSurfaceScope191.bindPlayerSurface191(player: androidx.media3.exoplayer.ExoPlayer?) = surfaceCoordinator191.bindCurrentView(player)


/** Preserve playback-start surface visibility/swap order while routing PlayerView writes through the owner. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainSurfaceScope191.alignPlaybackStartSurface191(doubleClick: Boolean, player: androidx.media3.exoplayer.ExoPlayer?) {
    if (screenViews191.ready_smallPV) screenViews191.smallPV.visibility = View.VISIBLE
    if (screenViews191.ready_fullPV) screenViews191.fullPV.visibility = View.GONE
    if (screenViews191.fullCont.visibility == View.VISIBLE || doubleClick) {
        if (screenViews191.fullCont.visibility == View.VISIBLE) toggleSwapN(true)
        else try {
            if (screenViews191.ready_smallPV && screenViews191.smallPV.player !== player) {
                surfaceCoordinator191.bindSpecificView(player, false)
            }
        } catch (error: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(error) }
    } else toggleSwapN(false)
}

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainSurfaceScope191.bindPlaybackStartSurface191(doubleClick: Boolean, player: androidx.media3.exoplayer.ExoPlayer?) {
    surfaceCoordinator191.bindSpecificView(
        player,
        screenViews191.fullCont.visibility == View.VISIBLE || doubleClick
    )
}
