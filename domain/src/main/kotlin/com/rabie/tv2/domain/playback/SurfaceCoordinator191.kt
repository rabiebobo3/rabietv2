package com.rabie.tv2.domain.playback
import com.rabie.tv2.domain.account.*
interface SurfaceElement191 {
 fun getVisibility(): Int
 fun setVisibility(value: Int)
 fun requestFocus(): Boolean
}
interface SurfaceView191<P:Any>: SurfaceElement191 {
 fun getPlayer(): Any?
 fun setPlayer(player: P?)
 fun requestLayout()
 fun invalidate()
 fun setResizeMode(mode: Int)
}
interface SurfacePort191<P:Any> {
 val exoPlayer: P?
 val smallPV: SurfaceView191<P>
 val fullPV: SurfaceView191<P>
 val toolsBtn: SurfaceElement191?
 val speedChip: SurfaceElement191?
 val mainUI: SurfaceElement191
 val fullCont: SurfaceElement191
 val sidePanelFull: SurfaceElement191
 val isInit_smallPV: Boolean
 val isInit_fullPV: Boolean
 val isInit_mainUI: Boolean
 val isInit_fullCont: Boolean
 val isInit_sidePanelFull: Boolean
 var stayFull: Boolean
 var savedPosition: Long
 var savedIsPlaying: Boolean
 var swapN9: Int
 var noRelinkUntil9: Long
 var switchQuietUntil: Long
 var stallCount: Int
 var stallStage: Int
 var bufferingStartTime: Long
 var smartLowStreak: Int
 fun wallTime(): Long
 fun switchTargetView(player: P, from: SurfaceView191<P>, to: SurfaceView191<P>)
 fun clearSurface(player: P)
 fun bindTexture(player: P, view: SurfaceView191<P>): Boolean
 fun position(player: P): Long
 fun isPlaying(player: P): Boolean
 fun playbackState(player: P): Int
 fun play(player: P)
 fun aspectMode(): Int
 fun applyBoxN(view: SurfaceView191<P>, mode: Int, ratio: Float)
 fun postDelayed(action: () -> Unit, delay: Long)
 fun reprepareCurrent()
 fun bridge9(full: Boolean, why: String)
 fun startFloatingTextTimer()
 fun stopFloatingTextTimer()
 fun startHeartbeat()
 fun enterImmersive()
 fun restoreListFocus()
 fun showOverlay()
 fun refreshFullSideList()
 fun error(e: Exception)
}
/** Owns transition ordering and retry guards. Android views remain in the adapter. */
class SurfaceCoordinator191<P:Any>(private val host: SurfacePort191<P>) {
 /** Detaches the active player in the legacy small-then-full order before a source/player swap. */
 fun detachBothViews() { with(host) {
  try { if (isInit_smallPV) smallPV.setPlayer(null) } catch (e: Exception) { error(e) }
  try { if (isInit_fullPV) fullPV.setPlayer(null) } catch (e: Exception) { error(e) }
 } }

 /** Binds a newly active player to the currently selected surface without starting playback. */
 fun bindCurrentView(player: P?) { with(host) {
  if (player == null) return
  val target = if (stayFull || (isInit_fullCont && fullCont.getVisibility() == 0)) fullPV else smallPV
  try { target.setPlayer(player) } catch (e: Exception) { error(e) }
 } }

 /** Explicit destination for the playback-start policy, which also considers a double-click. */
 fun bindSpecificView(player: P?, toFull: Boolean) { with(host) {
  if (player == null) return
  val target = if (toFull) fullPV else smallPV
  try { target.setPlayer(player) } catch (e: Exception) { error(e) }
 } }

 fun moveSurfaceN(toFull: Boolean) { with(host) {

try {
if (exoPlayer == null || !isInit_smallPV || !isInit_fullPV) return
var pp: P? = exoPlayer
var from: SurfaceView191<P> = (if (toFull) smallPV else fullPV)
var to: SurfaceView191<P> = (if (toFull) fullPV else smallPV)
try {
var bound: Boolean = false
try { bound = (to.getPlayer() === pp) } catch (eB0: Exception) { error(eB0) }
if (bound) { try { to.requestLayout() } catch (eR0: Exception) { error(eR0) }; return }
try { switchTargetView(pp!!, from, to) } catch (eSW: Exception) { try { to.setPlayer(pp) } catch (eT1: Exception) { error(eT1) }; try { from.setPlayer(null) } catch (eT2: Exception) { error(eT2) } }
} catch (eM: Exception) {
try { to.setPlayer(pp) } catch (eT3: Exception) { error(eT3) }
try { from.setPlayer(null) } catch (eT4: Exception) { error(eT4) }
}
try { to.requestLayout() } catch (eR1: Exception) { error(eR1) }
try { to.invalidate() } catch (eR2: Exception) { error(eR2) }
try { applyBoxN(to, aspectMode(), 0f) } catch (eR3: Exception) { error(eR3) }
} catch (eO: Exception) { error(eO) }

 } }
 fun moveWhenReadyN(toFull: Boolean, tries: Int) { with(host) {

try {
moveSurfaceN(toFull)
try { ((if (toFull) fullPV else smallPV)).invalidate() } catch (eI0: Exception) { error(eI0) }
if (tries < 3) postDelayed({ -> try { moveWhenReadyN(toFull, tries + 1) } catch (eM1: Exception) { error(eM1) } }, 150)
} catch (eM2: Exception) { error(eM2) }

 } }
 fun rebindN(why: String): Boolean { with(host) {

return try {
if (exoPlayer == null) return false
var pp: P? = exoPlayer
var v: SurfaceView191<P> = (if (stayFull || (isInit_fullPV && fullPV.getVisibility() == 0)) fullPV else smallPV)
try { clearSurface(pp!!) } catch (eS0: Exception) { error(eS0) }
var bound: Boolean = false
try {
if (bindTexture(pp!!, v)) bound = true
} catch (eS1: Exception) { error(eS1) }
try { v.requestLayout(); v.invalidate() } catch (eS2: Exception) { error(eS2) }
try { applyBoxN(v, aspectMode(), 0f) } catch (eS3: Exception) { error(eS3) }
bound
} catch (eR9: Exception) { false }

 } }
 fun swapWatchN(tag: String) { with(host) {

try {
if (exoPlayer == null) return
var pp: P? = exoPlayer
var my: Int = ++swapN9
postDelayed({ ->
try {
if (my != swapN9 || exoPlayer !== pp) return@postDelayed
if (pp == null || !isPlaying(pp!!) || playbackState(pp!!) != 3) return@postDelayed
var pos1: Long = 0
try { pos1 = position(pp!!) } catch (eP0: Exception) { error(eP0) }
postDelayed({ ->
try {
if (my != swapN9 || exoPlayer !== pp) return@postDelayed
if (pp == null || !isPlaying(pp!!) || playbackState(pp!!) != 3) return@postDelayed
var adv: Long = 0
try { adv = position(pp!!) - pos1 } catch (eP1: Exception) { error(eP1) }
if (adv >= 120L) return@postDelayed
rebindN(tag + " (لا تقدم " + adv + "ms)")
postDelayed({ ->
try {
if (my != swapN9 || exoPlayer !== pp || pp == null) return@postDelayed
if (isPlaying(pp!!) && playbackState(pp!!) == 3) { var adv2: Long = 0; try { adv2 = position(pp!!) - pos1 } catch (eP2: Exception) { error(eP2) }; if (adv2 < 200L) { if (wallTime() < noRelinkUntil9) { try { rebindN(tag + " (تثبيت بعد التبديل)") } catch (eR1: Exception) { error(eR1) } } else { try { reprepareCurrent() } catch (eR1: Exception) { error(eR1) } } } }
} catch (eE2: Exception) { error(eE2) }
}, 2500)
} catch (eE1: Exception) { error(eE1) }
}, 1600)
} catch (eE0: Exception) { error(eE0) }
}, 400)
} catch (eW: Exception) { error(eW) }

 } }
 fun toggleSwapN(toFull: Boolean) { with(host) {

try {
switchQuietUntil = wallTime() + 2600L
noRelinkUntil9 = wallTime() + 12000L
try { stallCount = 0; stallStage = 0; bufferingStartTime = 0; smartLowStreak = 0 } catch (eQ0: Exception) { error(eQ0) }
} catch (eQ9: Exception) { error(eQ9) }
bridge9(toFull, "تبديل")

 } }
 fun toggleFull(full: Boolean) { with(host) {

if (full) {
stayFull = true; try { if (toolsBtn != null) toolsBtn!!.setVisibility(0); if (speedChip != null) speedChip!!.setVisibility(0) } catch (eT1: Exception) { error(eT1) }
startFloatingTextTimer(); startHeartbeat();
if (exoPlayer != null) { savedPosition = position(exoPlayer!!); savedIsPlaying = isPlaying(exoPlayer!!); }
if (isInit_mainUI) mainUI.setVisibility(8);

enterImmersive()
if (isInit_fullCont) fullCont.setVisibility(0);
try { if (isInit_fullPV) fullPV.setVisibility(0) } catch (eFV: Exception) { error(eFV) }
toggleSwapN(true)
try { if (isInit_fullPV) fullPV.setResizeMode(aspectMode()) } catch (e: Exception) { error(e) }
if (exoPlayer != null) { play(exoPlayer!!) }
showOverlay(); refreshFullSideList(); if (isInit_fullCont) fullCont.requestFocus();
} else {
stayFull = false; try { if (toolsBtn != null) toolsBtn!!.setVisibility(8); if (speedChip != null) speedChip!!.setVisibility(8) } catch (eT2: Exception) { error(eT2) }
stopFloatingTextTimer();
if (exoPlayer != null) { savedPosition = position(exoPlayer!!); savedIsPlaying = isPlaying(exoPlayer!!); }
if (isInit_fullCont) fullCont.setVisibility(8);
if (isInit_mainUI) mainUI.setVisibility(0);
if (isInit_sidePanelFull) sidePanelFull.setVisibility(8);
toggleSwapN(false)
if (exoPlayer != null) { if (savedIsPlaying) play(exoPlayer!!); }
restoreListFocus()
}

 } }
}
