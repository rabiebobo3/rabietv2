package com.rabie.tv2.features.main.ui
import android.view.TextureView;
import android.view.View;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import com.rabie.tv2.domain.playback.*;
import com.rabie.tv2.features.main.binding.MainSurfaceCoordinator191Scope191
import com.rabie.tv2.features.main.ui.MainUi.refreshFullSideList
import com.rabie.tv2.features.main.ui.MainUi.startFloatingTextTimer
import com.rabie.tv2.features.main.ui.MainUi.stopFloatingTextTimer
import com.rabie.tv2.features.playback.player.bridge9
import com.rabie.tv2.features.playback.player.MainPlayer.aspectMode
import com.rabie.tv2.features.playback.player.MainPlayer.reprepareCurrent
import com.rabie.tv2.features.playback.player.MainPlayer.showOverlay
import com.rabie.tv2.features.playback.recovery.startHeartbeat

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
private open class AndroidSurfaceElement191(val view: View): SurfaceElement191 {
 override fun getVisibility() = view.visibility
 override fun setVisibility(value: Int) { view.visibility = value }
 override fun requestFocus() = view.requestFocus()
}
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
private class AndroidSurfaceView191(val playerView: PlayerView): AndroidSurfaceElement191(playerView), SurfaceView191<ExoPlayer> {
 override fun getPlayer() = playerView.player
 override fun setPlayer(player: ExoPlayer?) { playerView.player = player }
 override fun requestLayout() = playerView.requestLayout()
 override fun invalidate() = playerView.invalidate()
 override fun setResizeMode(mode: Int) { playerView.resizeMode = mode }
}
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainSurfaceCoordinator191Scope191.createSurface191(): SurfaceCoordinator191<ExoPlayer> {
 val screen = this
 return SurfaceCoordinator191(object: SurfacePort191<ExoPlayer> {
  override val exoPlayer get() = screen.playbackResources191.exoPlayer
  override val smallPV get() = AndroidSurfaceView191(screen.screenViews191.smallPV)
  override val fullPV get() = AndroidSurfaceView191(screen.screenViews191.fullPV)
  override val toolsBtn get() = screen.playbackResources191.toolsBtn?.let { AndroidSurfaceElement191(it) }
  override val speedChip get() = screen.playbackResources191.speedChip?.let { AndroidSurfaceElement191(it) }
  override val mainUI get() = AndroidSurfaceElement191(screen.screenViews191.mainUI)
  override val fullCont get() = AndroidSurfaceElement191(screen.screenViews191.fullCont)
  override val sidePanelFull get() = AndroidSurfaceElement191(screen.screenViews191.sidePanelFull)
  override val isInit_smallPV get() = screen.screenViews191.ready_smallPV
  override val isInit_fullPV get() = screen.screenViews191.ready_fullPV
  override val isInit_mainUI get() = screen.screenViews191.ready_mainUI
  override val isInit_fullCont get() = screen.screenViews191.ready_fullCont
  override val isInit_sidePanelFull get() = screen.screenViews191.ready_sidePanelFull
  override var stayFull: Boolean
   get() = screen.playbackResources191.stayFull
   set(value) { screen.playbackResources191.stayFull = value }
  override var savedPosition: Long
   get() = screen.playbackResources191.savedPosition
   set(value) { screen.playbackResources191.savedPosition = value }
  override var savedIsPlaying: Boolean
   get() = screen.playbackResources191.savedIsPlaying
   set(value) { screen.playbackResources191.savedIsPlaying = value }
  override var swapN9: Int
   get() = screen.playbackResources191.swapN9
   set(value) { screen.playbackResources191.swapN9 = value }
  override var noRelinkUntil9: Long
   get() = screen.playbackResources191.noRelinkUntil9
   set(value) { screen.playbackResources191.noRelinkUntil9 = value }
  override var switchQuietUntil: Long
   get() = screen.sourceRuntime191.failover.quietUntil
   set(value) { screen.sourceRuntime191.failover.quietUntil = value }
  override var stallCount: Int
   get() = screen.recoverySession191.stallCount
   set(value) { screen.recoverySession191.stallCount = value }
  override var stallStage: Int
   get() = screen.recoverySession191.stallStage
   set(value) { screen.recoverySession191.stallStage = value }
  override var bufferingStartTime: Long
   get() = screen.recoverySession191.bufferingStartTime
   set(value) { screen.recoverySession191.bufferingStartTime = value }
  override var smartLowStreak: Int
   get() = screen.smartPlayback191.smartLowStreak
   set(value) { screen.smartPlayback191.smartLowStreak = value }
  override fun wallTime() = System.currentTimeMillis()
  override fun switchTargetView(player: ExoPlayer, from: SurfaceView191<ExoPlayer>, to: SurfaceView191<ExoPlayer>) { PlayerView.switchTargetView(player,(from as AndroidSurfaceView191).playerView,(to as AndroidSurfaceView191).playerView) }
  override fun clearSurface(player: ExoPlayer) = player.setVideoSurface(null)
  override fun bindTexture(player: ExoPlayer, view: SurfaceView191<ExoPlayer>): Boolean {
   val texture = (view as AndroidSurfaceView191).playerView.videoSurfaceView as? TextureView
   if (texture != null) { player.setVideoTextureView(texture); return true }
   return false
  }
  override fun position(player: ExoPlayer) = player.currentPosition
  override fun isPlaying(player: ExoPlayer) = player.isPlaying
  override fun playbackState(player: ExoPlayer) = player.playbackState
  override fun play(player: ExoPlayer) = player.play()
  override fun aspectMode() = screen.aspectMode()
  override fun applyBoxN(view: SurfaceView191<ExoPlayer>, mode: Int, ratio: Float) = screen.applyBoxN((view as AndroidSurfaceView191).playerView, mode, ratio)
  override fun postDelayed(action: () -> Unit, delay: Long) { screen.uiTasks191.handler.postDelayed({ action() },delay) }
  override fun reprepareCurrent() = screen.reprepareCurrent()
  override fun bridge9(full: Boolean, why: String) = screen.bridge9(full,why)
  override fun startFloatingTextTimer() = screen.startFloatingTextTimer()
  override fun stopFloatingTextTimer() = screen.stopFloatingTextTimer()
  override fun startHeartbeat() = screen.startHeartbeat()
  override fun enterImmersive() { with(screen) {
try { if (android.os.Build.VERSION.SDK_INT >= 30) { getWindow().setDecorFitsSystemWindows(false); var icW: android.view.WindowInsetsController? = getWindow().getInsetsController(); if (icW != null) { icW.hide(android.view.WindowInsets.Type.systemBars()); icW.setSystemBarsBehavior(android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE) } } else { var dv: View = getWindow().getDecorView(); dv.setSystemUiVisibility(android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION) } } catch (eIm: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eIm) }
  } }
  override fun restoreListFocus() { with(screen) {
if (screenViews191.ready_rvI) uiTasks191.handler.postDelayed({ ->
try {
if (playbackResources191.lastPlayedChannelId != null && !playbackResources191.lastPlayedChannelId.isEmpty()) {
for (idx in 0 until catalogueScreenState.items.size) if (playbackResources191.lastPlayedChannelId.equals(catalogueScreenState.items.get(idx).id)) { screenViews191.rvI.scrollToPosition(idx); var v: View? = screenViews191.rvI.getLayoutManager()!!.findViewByPosition(idx); if (v != null) v.requestFocus(); break; }
} else screenViews191.rvI.requestFocus();
} catch (e: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e) }
}, 200);
  } }
  override fun showOverlay() = screen.showOverlay()
  override fun refreshFullSideList() = screen.refreshFullSideList()
  override fun error(e: Exception) = com.rabie.tv2.core.diagnostics.Diag.swallowed(e)
 })
}
