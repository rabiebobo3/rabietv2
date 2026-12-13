package com.rabie.tv2.features.playback.smart

import com.rabie.tv2.features.playback.binding.MainFreezeGuard191Scope191

import androidx.media3.exoplayer.ExoPlayer;
import com.rabie.tv2.domain.playback.*;
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.core.diagnostics.Diag
import com.rabie.tv2.features.playback.player.MainPlayer.*
import com.rabie.tv2.features.playback.recovery.*
import com.rabie.tv2.core.ui.getT

internal fun MainFreezeGuard191Scope191.createFreezeGuard191(): FreezeGuard191<ExoPlayer> {
 val screen = this
 return FreezeGuard191(object: FreezeGuardPort191<ExoPlayer> {
  override val player get() = screen.playbackResources191.exoPlayer
  override val novaOn9 get() = screen.novaSession191.novaOn9
  override val isInit_currentCh get() = screen.playbackResources191.channelReady
  override val switchQuietUntil get() = screen.sourceRuntime191.failover.quietUntil
  override val noRelinkUntil9 get() = screen.playbackResources191.noRelinkUntil9
  override val videoFrameAt135 get() = screen.recoverySession191.videoFrameAt135
  override var freezePos9: Long
   get() = screen.recoverySession191.freezePos9
   set(value) { screen.recoverySession191.freezePos9 = value }
  override var freezeBad9: Int
   get() = screen.recoverySession191.freezeBad9
   set(value) { screen.recoverySession191.freezeBad9 = value }
  override var freezeFull9: Long
   get() = screen.recoverySession191.freezeFull9
   set(value) { screen.recoverySession191.freezeFull9 = value }
  override fun wallTime() = System.currentTimeMillis()
  override fun elapsedRealtime() = android.os.SystemClock.elapsedRealtime()
  override fun primaryLive151() = screen.primaryLive151()
  override fun currentIsLive() = com.rabie.tv2.core.ui.getT(screen.playbackResources191.currentCh).equals("live")
  override fun isPlaying(player: ExoPlayer) = player.isPlaying
  override fun playbackState(player: ExoPlayer) = player.playbackState
  override fun position(player: ExoPlayer) = player.currentPosition
  override fun bufferedPosition(player: ExoPlayer) = player.bufferedPosition
  override fun videoWidth(player: ExoPlayer) = player.videoSize.width
  override fun seekTo(player: ExoPlayer, value: Long) = player.seekTo(value)
  override fun setPlayWhenReady(player: ExoPlayer, value: Boolean) { player.playWhenReady = value }
  override fun play(player: ExoPlayer) = player.play()
  override fun rebindN(reason: String) = screen.rebindN(reason)
  override fun reprepareCurrent() = screen.reprepareCurrent()
  override fun error(e: Exception) = com.rabie.tv2.core.diagnostics.Diag.swallowed(e)
 })
}
