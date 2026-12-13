package com.rabie.tv2.features.playback.smart
import android.view.View;
import com.rabie.tv2.core.ui.getT
import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import com.rabie.tv2.domain.playback.*;
import com.rabie.tv2.features.main.runtime.sourceActivationLease
import com.rabie.tv2.features.main.ui.MainUi.showLoading
import com.rabie.tv2.features.main.util.addDebug
import com.rabie.tv2.features.playback.binding.MainHeartbeat191Scope191
import com.rabie.tv2.features.playback.player.MainPlayer.applySmartQ
import com.rabie.tv2.features.playback.player.MainPlayer.pictureFrozen135
import com.rabie.tv2.features.playback.player.MainPlayer.reprepareCurrent
import com.rabie.tv2.features.playback.player.MainPlayer.swapStreamFmt
import com.rabie.tv2.features.playback.player.MainPlayer.updateSmartHud
import com.rabie.tv2.features.playback.recovery.primaryLive151
import com.rabie.tv2.features.playback.recovery.recoverLive135
import com.rabie.tv2.features.playback.recovery.startMirrorRace
import com.rabie.tv2.features.playback.recovery.tryReturnToPrimary
import com.rabie.tv2.features.sources.servers.MainFailover.failoverNext
import com.rabie.tv2.features.sources.stalker.isStalkerServer
import com.rabie.tv2.features.sources.stalker.playStalkerEpisode
import com.rabie.tv2.features.sources.stalker.playStalkerMovie


/** Android scheduling adapter. The heartbeat Handler is private to this owner and is closed
 * through HeartbeatTaskOwner191; only the screen's main Handler is borrowed for UI callbacks. */
internal class AndroidHeartbeatTaskScheduler191(mainHandler: android.os.Handler) : HeartbeatTaskScheduler191 {
 private val heartbeatHandler = android.os.Handler(mainHandler.looper)
 private val mainHandler = mainHandler
 override fun postHeartbeat(task: Runnable, delayMillis: Long) { heartbeatHandler.postDelayed(task, delayMillis) }
 override fun postMain(task: Runnable, delayMillis: Long) { mainHandler.postDelayed(task, delayMillis) }
 override fun removeHeartbeat(task: Runnable) { heartbeatHandler.removeCallbacks(task) }
 override fun removeMain(task: Runnable) { mainHandler.removeCallbacks(task) }
}

@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainHeartbeat191Scope191.createHeartbeat191(): Heartbeat191<Ch> {
 val screen = this
 return Heartbeat191(object : HeartbeatPort191<Ch> {
  override val player: HeartbeatPlayer191? get() = screen.playbackResources191.exoPlayer?.let { value -> object : HeartbeatPlayer191 {
   override fun getPlaybackState() = value.playbackState
   override fun getPlayWhenReady() = value.playWhenReady
   override fun getCurrentPosition() = value.currentPosition
   override fun getTotalBufferedDuration() = value.totalBufferedDuration
   override fun stop() = value.stop()
  } }
  override val currentCh get() = screen.playbackResources191.currentCh
  override var linkCacheOriginCh: Ch?
   get() = screen.playbackLinkCache191.linkCacheOriginCh
   set(value) { screen.playbackLinkCache191.linkCacheOriginCh = value }
  override val linkCacheUrl get() = screen.playbackLinkCache191.linkCacheUrl
  override val linkCacheTime get() = screen.playbackLinkCache191.linkCacheTime
  override val database get() = screen.catalogueStore191.database
  override val failoverServerCount get() = screen.sourceRuntime191.failover.servers.size
  override val hudPresent get() = screen.playbackResources191.smartHudTv != null
  override var bufferingStartTime: Long
   get() = screen.recoverySession191.bufferingStartTime
   set(value) { screen.recoverySession191.bufferingStartTime = value }
  override var stallStage: Int
   get() = screen.recoverySession191.stallStage
   set(value) { screen.recoverySession191.stallStage = value }
  override var stallCount: Int
   get() = screen.recoverySession191.stallCount
   set(value) { screen.recoverySession191.stallCount = value }
  override val isInit_currentCh: Boolean
   get() = screen.playbackResources191.channelReady
  override val novaOn9: Boolean
   get() = screen.novaSession191.novaOn9
  override var smartPosMs: Long
   get() = screen.smartPlayback191.smartPosMs
   set(value) { screen.smartPlayback191.smartPosMs = value }
  override var smartStallTicks: Int
   get() = screen.smartPlayback191.smartStallTicks
   set(value) { screen.smartPlayback191.smartStallTicks = value }
  override var smartStallReloads: Int
   get() = screen.smartPlayback191.smartStallReloads
   set(value) { screen.smartPlayback191.smartStallReloads = value }
  override var smartBandwidthBps: Long
   get() = screen.smartPlayback191.smartBandwidthBps
   set(value) { screen.smartPlayback191.smartBandwidthBps = value }
  override var smartRadar: Boolean
   get() = screen.smartPlayback191.smartRadar
   set(value) { screen.smartPlayback191.smartRadar = value }
  override var smartLowStreak: Int
   get() = screen.smartPlayback191.smartLowStreak
   set(value) { screen.smartPlayback191.smartLowStreak = value }
  override var smartGoodTicks: Int
   get() = screen.smartPlayback191.smartGoodTicks
   set(value) { screen.smartPlayback191.smartGoodTicks = value }
  override var smartQLevel: Int
   get() = screen.smartPlayback191.smartQLevel
   set(value) { screen.smartPlayback191.smartQLevel = value }
  override var dataSaver: Boolean
   get() = screen.smartPlayback191.dataSaver
   set(value) { screen.smartPlayback191.dataSaver = value }
  override var switchQuietUntil: Long
   get() = screen.sourceRuntime191.failover.quietUntil
   set(value) { screen.sourceRuntime191.failover.quietUntil = value }
  override var linkCacheUsed: Boolean
   get() = screen.playbackLinkCache191.linkCacheUsed
   set(value) { screen.playbackLinkCache191.linkCacheUsed = value }
  override var linkCacheLastKey: String?
   get() = screen.playbackLinkCache191.linkCacheLastKey
   set(value) { screen.playbackLinkCache191.linkCacheLastKey = value }
  override var errRetryCount: Int
   get() = screen.smartPlayback191.errRetryCount
   set(value) { screen.smartPlayback191.errRetryCount = value }
  override var hbTicks: Int
   get() = screen.smartPlayback191.hbTicks
   set(value) { screen.smartPlayback191.hbTicks = value }
  override val failoverBusy: Boolean
   get() = screen.sourceRuntime191.failover.busy
  override var refillN9: Int
   get() = screen.smartPlayback191.refillN9
   set(value) { screen.smartPlayback191.refillN9 = value }
  override var refillLast9: Long
   get() = screen.smartPlayback191.refillLast9
   set(value) { screen.smartPlayback191.refillLast9 = value }
  override var smartRadarLastSwitch: Long
   get() = screen.smartPlayback191.smartRadarLastSwitch
   set(value) { screen.smartPlayback191.smartRadarLastSwitch = value }
  override var userQ: Int
   get() = screen.smartPlayback191.userQ
   set(value) { screen.smartPlayback191.userQ = value }
  override val refreshActive151: Boolean
   get() = screen.catalogueRefreshState191.active
  override var watchdogArmed: Boolean
   get() = screen.smartPlayback191.watchdogArmed
   set(value) { screen.smartPlayback191.watchdogArmed = value }
  override val loadedThisSession: Boolean
   get() = screen.navigationState191.loadedThisSession
  override var watchdogT: Long
   get() = screen.smartPlayback191.watchdogT
   set(value) { screen.smartPlayback191.watchdogT = value }
  override fun showLoading(value: Boolean) = screen.showLoading(value)
  override fun wallTime() = System.currentTimeMillis()
  override fun getT(channel: Ch) = com.rabie.tv2.core.ui.getT(channel)
  override fun channelUrl(channel: Ch) = channel.u
  override fun setChannelUrl(channel: Ch, url: String) { channel.u = url }
  override fun streamType(channel: Ch) = channel.streamType
  override fun primaryLive151() = screen.primaryLive151()
  override fun pictureFrozen135() = screen.pictureFrozen135()
  override fun recoverLive135() = screen.recoverLive135()
  override fun reprepareCurrent() = screen.reprepareCurrent()
  override fun applySmartQ() = screen.applySmartQ()
  override fun failoverNext(reason: String) = screen.failoverNext(reason)
  override fun swapStreamFmt(url: String) = screen.swapStreamFmt(url)
  override fun playStalkerEpisode(channel: Ch) = screen.playStalkerEpisode(channel)
  override fun playStalkerMovie(channel: Ch, position: Int, force: Boolean) = screen.playStalkerMovie(channel, position, force)
  override fun isStalkerServer() = screen.isStalkerServer()
  override fun tryReturnToPrimary() = screen.tryReturnToPrimary()
  override fun startMirrorRace() = screen.startMirrorRace()
  override fun checkPrayer() = com.rabie.tv2.features.guide.PrayerManager.checkAndTrigger(screen)
  override fun updateSmartHud() = screen.updateSmartHud()
  override fun updateSpeedChip() { with(screen) {
try { var mS: androidx.media3.exoplayer.upstream.DefaultBandwidthMeter? = playbackResources191.smartMeter; var spT: android.widget.TextView? = playbackResources191.speedChip; if (mS != null && spT != null && spT.getVisibility() == View.VISIBLE) { var bps: Long = mS.getBitrateEstimate(); var txtS: String = if (bps >= 1000000) String.format(java.util.Locale.US, "📶 %.1f Mbps", bps / 1000000.0) else if (bps >= 1000) "📶 " + (bps / 1000) + " Kbps" else "📶 --"; spT.setText(txtS) } } catch (eSp: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eSp) }
  } }
  override fun post(ownerTask: Runnable, action: () -> Unit) {
   // Capture identity and source lease at scheduling time. A later source/channel must not
   // inherit an already-created recovery action.
   val channel = screen.playbackResources191.currentCh
   val channelId = channel.id
   val channelName = channel.n
   val sourceId = screen.sourceRuntime191.activeServerId
   val sourceLease = screen.sourceActivationLease(sourceId)
   val currentContext = {
    !screen.isFinishing && !screen.isDestroyed && sourceLease() &&
     screen.sourceRuntime191.activeServerId == sourceId && screen.playbackResources191.currentCh === channel &&
     screen.playbackResources191.currentCh.id == channelId && screen.playbackResources191.currentCh.n == channelName
   }
   screen.heartbeatTaskOwner191.postOwned(ownerTask, action, currentContext)
  }
  override fun addDebug(text: String) = screen.addDebug(text)
  override fun error(e: Exception) = com.rabie.tv2.core.diagnostics.Diag.swallowed(e)
 }, object: HeartbeatScheduler191 {
  override fun postHeartbeat(runnable: Runnable, delay: Long) { screen.heartbeatTaskOwner191.postHeartbeat(runnable, delay) }
  override fun postMain(runnable: Runnable, delay: Long) { screen.heartbeatTaskOwner191.postMain(runnable, delay) }
 })
}
