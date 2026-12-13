package com.rabie.tv2.features.main.runtime
import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.domain.screen.*;
import com.rabie.tv2.features.main.binding.MainLiveWatch191Scope191
import com.rabie.tv2.features.main.ui.MainUi.showLoading
import com.rabie.tv2.features.main.util.addDebug
import com.rabie.tv2.features.playback.player.MainPlayer.reprepareCurrent
import com.rabie.tv2.features.playback.recovery.liveKey136
import com.rabie.tv2.features.playback.recovery.primaryLive151
import com.rabie.tv2.features.playback.recovery.signalLive151
import com.rabie.tv2.features.sources.servers.MainFailover.tryBackupForCurrent
import java.io.*;
import java.util.*;

internal fun MainLiveWatch191Scope191.createLiveWatch191(): LiveWatch191 {
 val screen = this
 val gate = object : RecoveryGate191 {
  override val key get() = screen.recoverySession191.liveGate151.key
  override val since get() = screen.recoverySession191.liveGate151.since
  override val sent get() = screen.recoverySession191.liveGate151.sent
  override fun reset() = screen.recoverySession191.liveGate151.reset()
  override fun select(value: String) = screen.recoverySession191.liveGate151.select(value)
  override fun recovered() = screen.recoverySession191.liveGate151.recovered()
  override fun waiting() = screen.recoverySession191.liveGate151.waiting()
  override fun due(now: Long) = screen.recoverySession191.liveGate151.due(now)
  override fun dispatch() = screen.recoverySession191.liveGate151.dispatch()
  override fun fail(value: String, now: Long, started: Long) = screen.recoverySession191.liveGate151.fail(value, now, started)
 }
 return LiveWatch191(object : LiveWatchPort191 {
  override val liveGate151 get() = gate
  override val player: RecoveryPlayer191? get() = screen.playbackResources191.exoPlayer?.let { value -> object : RecoveryPlayer191 {
   override val currentPosition get() = value.currentPosition
   override val playWhenReady get() = value.playWhenReady
   override val error get() = value.playerError
   override val videoWidth get() = value.videoSize.width
   override val playbackState get() = value.playbackState
  } }
  override var liveForeground151: Boolean
   get() = screen.recoverySession191.liveForeground151
   set(value) { screen.recoverySession191.liveForeground151 = value }
  override var liveSelectedAt151: Long
   get() = screen.recoverySession191.liveSelectedAt151
   set(value) { screen.recoverySession191.liveSelectedAt151 = value }
  override var liveLastPos151: Long
   get() = screen.recoverySession191.liveLastPos151
   set(value) { screen.recoverySession191.liveLastPos151 = value }
  override var liveProgressAt151: Long
   get() = screen.recoverySession191.liveProgressAt151
   set(value) { screen.recoverySession191.liveProgressAt151 = value }
  override var liveRetry151: Boolean
   get() = screen.recoverySession191.liveRetry151
   set(value) { screen.recoverySession191.liveRetry151 = value }
  override var liveUserPaused151: Boolean
   get() = screen.recoverySession191.liveUserPaused151
   set(value) { screen.recoverySession191.liveUserPaused151 = value }
  override var backupRequestGeneration136: Int
   get() = screen.recoverySession191.backupRequestGeneration136
   set(value) { screen.recoverySession191.backupRequestGeneration136 = value }
  override var backupBusy116: Boolean
   get() = screen.recoverySession191.backupBusy116
   set(value) { screen.recoverySession191.backupBusy116 = value }
  override val videoFrameAt135 get() = screen.recoverySession191.videoFrameAt135
  override val novaOn9 get() = screen.novaSession191.novaOn9
  override fun elapsedRealtime() = android.os.SystemClock.elapsedRealtime()
  override fun primaryLive151() = screen.primaryLive151()
  override fun liveKey136() = screen.liveKey136()
  override fun showLoading(value: Boolean) = screen.showLoading(value)
  override fun signalLive151(started: Long) = screen.signalLive151(started)
  override fun tryBackupForCurrent() = screen.tryBackupForCurrent()
  override fun reprepareCurrent() = screen.reprepareCurrent()
  override fun addDebug(text: String) = screen.addDebug(text)
  override fun noRescue() { Toast.makeText(screen,"لم يتوفر رابط منقذ مطابق؛ إعادة محاولة الرئيسي",Toast.LENGTH_SHORT).show() }
  override fun postWatch(delay: Long) { screen.uiTasks191.handler.postDelayed(screen.uiTasks191.liveWatch151, delay) }
  override fun postRetry(action: () -> Unit) { screen.uiTasks191.handler.post { action() } }
 })
}
