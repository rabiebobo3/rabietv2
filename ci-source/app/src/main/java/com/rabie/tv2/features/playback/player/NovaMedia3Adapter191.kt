package com.rabie.tv2

import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.MediaMetadata;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import java.io.*;
import java.util.*;

// Nova adapter boundary: NovaMedia3Adapter191. Existing provider/playback order retained.

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun NovaMedia3Adapter191Scope191.bridge9(toFull: Boolean, why: String) {
try {
if (playbackResources191.exoPlayer == null) return
var now: Long = System.currentTimeMillis()
if (now - playbackResources191.bridgeAt9 < 350L) return
playbackResources191.bridgeAt9 = now
try { playbackResources191.bridgePos9 = playbackResources191.exoPlayer!!.getCurrentPosition() } catch (eB9: Exception) { playbackResources191.bridgePos9 = 0 }
moveSurfaceN(toFull)
var target: androidx.media3.ui.PlayerView = (if (toFull) screenViews191.fullPV else screenViews191.smallPV)
try { target.requestLayout() } catch (eB1: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eB1) }
try { target.invalidate() } catch (eB2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eB2) }
try { applyBoxN(target, aspectMode(), 0f) } catch (eB3: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eB3) }
} catch (eB0: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eB0) }
}

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun NovaMedia3Adapter191Scope191.novaMime9(u: String): String? {
try {
var lo: String = u.toLowerCase()
if (lo.contains(".m3u8")) return "application/x-mpegURL"
if (lo.contains(".mpd")) return "application/dash+xml"
if (lo.contains(".ts") || lo.contains(".m2ts") || lo.contains(".mts") || lo.contains("extension=ts")) return "video/mp2t"
if (lo.contains(".mkv")) return "video/x-matroska"
if (lo.contains(".mp4") || lo.contains(".m4v")) return "video/mp4"
if (lo.contains(".webm")) return "video/webm"
} catch (eNM: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eNM) }
return null
}

/** liveCfg حرفياً: LiveConfiguration على كل قناة حية */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun NovaMedia3Adapter191Scope191.novaItem9(u: String, name: String): androidx.media3.common.MediaItem {
var b: androidx.media3.common.MediaItem.Builder = androidx.media3.common.MediaItem.Builder().setUri(u).setMimeType(novaMime9(u))
try {
var lb: androidx.media3.common.MediaItem.LiveConfiguration.Builder = androidx.media3.common.MediaItem.LiveConfiguration.Builder()
lb.setTargetOffsetMs(12000L)
lb.setMinOffsetMs(6000L)
lb.setMaxOffsetMs(45000L)
lb.setMinPlaybackSpeed(0.96f)
lb.setMaxPlaybackSpeed(1.04f)
b.setLiveConfiguration(lb.build())
b.setMediaMetadata(androidx.media3.common.MediaMetadata.Builder().setTitle(name).build())
} catch (eLI: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eLI) }
return b.build()
}

/** stopAllPlayback حرفياً: فصل العرضين + pause + stop + تفريغ */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun NovaMedia3Adapter191Scope191.novaStopAll9() {
try { novaSession191.novaClosedAt9 = System.currentTimeMillis() } catch (eC0: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eC0) }
try { if (screenViews191.ready_smallPV) screenViews191.smallPV.setPlayer(null) } catch (eN1: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eN1) }
try { if (screenViews191.ready_fullPV) screenViews191.fullPV.setPlayer(null) } catch (eN2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eN2) }
try { if (playbackResources191.exoPlayer != null) { playbackResources191.exoPlayer!!.pause(); playbackResources191.exoPlayer!!.stop(); playbackResources191.exoPlayer!!.clearMediaItems() } } catch (eN3: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eN3) }
}

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun NovaMedia3Adapter191Scope191.novaSwapPend9() {
try {
var pB: ExoPlayer? = novaSession191.novaPendPlayer9 ?: return
if (novaSession191.novaPendSeq9 != novaSession191.novaSeq9) return
novaSession191.novaPendReady9 = true
novaSession191.novaPendPlayer9 = null
var old: ExoPlayer? = playbackResources191.exoPlayer
playbackResources191.exoPlayer = pB
pB?.setVideoFrameMetadataListener { _,_,_,_->recoverySession191.videoFrameAt135=android.os.SystemClock.elapsedRealtime() }
try {
if (playbackResources191.stayFull || (screenViews191.ready_fullCont && screenViews191.fullCont.getVisibility() == View.VISIBLE)) screenViews191.fullPV.setPlayer(pB) else screenViews191.smallPV.setPlayer(pB)
} catch (eB13: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eB13) }
try { if (old != null) { old.stop(); old.release() } } catch (eR13: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eR13) }
try { if (novaSession191.novaOn9) { novaSession191.novaStarted9 = true; novaSession191.novaRefillN9 = 0; novaSession191.novaQuick9 = 0; novaSession191.novaJumpN9 = 0; novaSession191.novaRecoverBusy9 = false; novaSession191.novaRetryN9 = 0; novaSession191.novaPhase9 = "تعمل ✓"; novaSession191.novaLastErr9 = "" } } catch (eNR13: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eNR13) }
try { recoverySession191.bufferingStartTime = 0; recoverySession191.stallCount = 0; smartPlayback191.refillN9 = 0; smartPlayback191.quick429 = 0; smartPlayback191.fmtSwapped9 = false; showLoading(false) } catch (eS13: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eS13) }
try { applyResizeN() } catch (eAR13: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eAR13) }
} catch (eSW13: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eSW13) }
}

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun NovaMedia3Adapter191Scope191.novaPendFail9(error: PlaybackException) {
try {
var pB: ExoPlayer? = novaSession191.novaPendPlayer9 ?: return
novaSession191.novaPendPlayer9 = null
try { pB!!.stop(); pB!!.release() } catch (eR14: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eR14) }
playbackResources191.zapBroken122 = true
try { if (novaSession191.novaOn9 && isStalkerServer()) { novaError9(error); return } } catch (eN14: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eN14) }
try { if (playbackResources191.channelReady && playbackResources191.exoPlayer != null) prepareSmartCore(playbackResources191.currentCh.u, 0) } catch (eP14: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eP14) }
} catch (ePF9: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(ePF9) }
}

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun NovaMedia3Adapter191Scope191.novaPendListener9(): Player.Listener {
return object : Player.Listener {
public override fun onPlaybackStateChanged(s: Int) { if (s == Player.STATE_READY) { try { novaSwapPend9() } catch (eZ1: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eZ1) } } }
public override fun onPlayerError(error: PlaybackException) {
if (!novaSession191.novaOn9 && handleLiveError136()) return
 try { novaPendFail9(error) } catch (eZ2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eZ2) } }
public override fun onIsPlayingChanged(p: Boolean) { try { if (screenViews191.ready_btnPP) screenViews191.btnPP.setImageResource((if (p) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play)) } catch (eZ3: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eZ3) } }
public override fun onVideoSizeChanged(vS: androidx.media3.common.VideoSize) { try { applyResizeN() } catch (eZ4: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eZ4) } }
}
}

/** startPlayback حرفياً: stop → setMediaItem → prepare → playWhenReady → ربط السطح الهدف بعد التحضير */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun NovaMedia3Adapter191Scope191.novaStart9(u: String) {
try {
var c: Ch? = novaSession191.novaCh9
if (c == null || playbackResources191.exoPlayer == null) return
// Chromecast LIVE only: the portal has already resolved u. Do not open the
// same provider stream in ExoPlayer merely to immediately stop it for Cast.
val session167 = activeCast167()
if (LiveCastHandoff160.canHandoff(getT(c) == "live", session167 != null, session167 != null, u)) {
    playOnCast(u, c.n, c.l, true, u)
    showLoading(false)
    return
}
novaSession191.novaStarted9 = false
try { sourceRuntime191.failover.quietUntil = System.currentTimeMillis() + 2500L } catch (eQ9: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eQ9) }
// v125: التسلسل الأصلي — الفصل يحفظ آخر إطار مجمّداً (بلا سواد، بلا مشغّل ثاني)
try { if (screenViews191.ready_smallPV) screenViews191.smallPV.setPlayer(null) } catch (eS1: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eS1) }
try { if (screenViews191.ready_fullPV) screenViews191.fullPV.setPlayer(null) } catch (eS2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eS2) }
playbackResources191.exoPlayer!!.stop()
try { prepareSmart(u, 0) } catch (ePS9: Exception) { try { playbackResources191.exoPlayer!!.setMediaItem(novaItem9(u, if (c.n != null) c.n else "")); playbackResources191.exoPlayer!!.prepare(); playbackResources191.exoPlayer!!.setPlayWhenReady(true) } catch (ePS2: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(ePS2) } }
try {
if (playbackResources191.stayFull || (screenViews191.ready_fullCont && screenViews191.fullCont.getVisibility() == View.VISIBLE)) screenViews191.fullPV.setPlayer(playbackResources191.exoPlayer) else screenViews191.smallPV.setPlayer(playbackResources191.exoPlayer)
} catch (eB9: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eB9) }
try { if (activeCast167() != null) castCurrent() } catch (eC9: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eC9) }
novaArmStartWatch9()
novaArmGuard9()
} catch (eNS: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eNS) }
}

/** resolveAndPlay حرفياً: مصدر بمصدر · مهلة 20ث لكل مصدر · تجديد الجلسة عند نهاية القائمة */
