package com.rabie.tv2.domain.screen
interface LifecyclePlayer191 {
    fun isPlaying(): Boolean
    fun playbackState(): Int
    fun pause()
    fun stop()
    fun clearMediaItems()
    fun release()
}
interface ScreenLifecyclePort191 {
    var foreground: Boolean
    var liveRetry: Boolean
    var wasPlaying: Boolean
    val casting: Boolean
    val castProxyActive: Boolean
    val channelReady: Boolean
    var player: LifecyclePlayer191?
    var pendingPlayer: LifecyclePlayer191?
    val castReady: Boolean
    val castListenerReady: Boolean
    fun error(e: Exception)
    fun removeLiveWatch()
    fun playbackPaused() {}
    fun playbackStopped() {}
    fun playbackForeground() {}
    fun resetLiveGate()
    fun savePlayback()
    fun releaseLocks()
    fun postDelayed(delay: Long, action: () -> Unit)
    fun reprepare()
    fun hideSystemUi()
    fun postLiveWatch()
    fun pipHint()
    fun cancelUltimate()
    fun invalidateActivation()
    fun unregisterNetwork()
    fun clearNetworkReference()
    fun traceDestroy()
    fun advanceCatalogueGeneration()
    fun freezeStop()
    fun stopGuard()
    fun cancelPendingStart()
    fun stopHeartbeat()
    fun stopFloating()
    fun cancelSources()
    fun stopCatalogueQueue()
    fun stopPortalQueue()
    fun stopPageQueue()
    fun clearMainCallbacks()
    fun clearHeartbeatCallbacks()
    fun destroyImages()
    fun removeCastListener()
}

/** No Android lifecycle observer: super callbacks are explicitly invoked at their legacy positions.
 * No new catch/finally, idempotency, timer cancellation or foreground check is introduced here.
 */
class ScreenLifecycle191(private val host: ScreenLifecyclePort191) {
    fun pause(superCall: () -> Unit) {
        host.foreground = false
        host.removeLiveWatch()
        host.resetLiveGate()
        host.liveRetry = false
        superCall()
        host.savePlayback()
        host.playbackPaused()
        try { if (host.player != null) host.player!!.pause() } catch (e: Exception) { host.error(e) }
    }
    fun stop(superCall: () -> Unit) {
        superCall()
        try {
            host.wasPlaying = (host.player != null && (host.player!!.isPlaying() || host.player!!.playbackState() == 2))
            if (host.wasPlaying && host.player != null) { host.player!!.stop(); host.player!!.clearMediaItems() }
        } catch (e: Exception) { host.error(e) }
        host.releaseLocks()
        host.savePlayback()
        host.playbackStopped()
        try { if (host.player != null) host.player!!.stop() } catch (e: Exception) { host.error(e) }
    }
    fun start(superCall: () -> Unit) {
        superCall()
        try {
            if (host.wasPlaying && !host.casting && !host.castProxyActive) {
                host.wasPlaying = false
                host.postDelayed(600) { try { if (host.channelReady) host.reprepare() } catch (e: Exception) { host.error(e) } }
            }
        } catch (e: Exception) { host.error(e) }
    }
    fun resume(superCall: () -> Unit) {
        superCall(); host.hideSystemUi(); host.foreground = true; host.playbackForeground(); host.removeLiveWatch(); host.postLiveWatch()
    }
    fun userLeaveHint(superCall: () -> Unit) { superCall(); host.pipHint() }
    fun destroy(superCall: () -> Unit) {
        host.cancelUltimate()
        host.invalidateActivation()
        try { host.unregisterNetwork() } catch (e: Exception) { host.error(e) }
        host.clearNetworkReference()
        host.traceDestroy(); host.advanceCatalogueGeneration(); superCall()
        host.freezeStop(); host.stopGuard()
        try { host.cancelPendingStart() } catch (e: Exception) { host.error(e) }
        host.releaseLocks(); host.savePlayback(); host.stopHeartbeat(); host.stopFloating(); host.cancelSources()
        host.stopCatalogueQueue(); host.stopPortalQueue(); host.stopPageQueue()
        host.clearMainCallbacks(); host.clearHeartbeatCallbacks()
        try { if (host.player != null) { host.player!!.stop(); host.player!!.release(); host.player = null } } catch (e: Exception) { host.error(e) }
        try { if (host.pendingPlayer != null) { host.pendingPlayer!!.stop(); host.pendingPlayer!!.release(); host.pendingPlayer = null } } catch (e: Exception) { host.error(e) }
        try { host.destroyImages() } catch (e: Exception) { host.error(e) }
        if (host.castReady && host.castListenerReady) { try { host.removeCastListener() } catch (e: Exception) { host.error(e) } }
    }
}
