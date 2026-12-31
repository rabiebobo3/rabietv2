package com.rabie.tv2.domain.failover

import com.rabie.tv2.domain.model.ServerRecord;

/** Sequences existing platform operations; no player, account or storage implementation here. */
class FailoverActivationCoordinator<T : ServerRecord>(private val port: Port<T>) {
    class Playback {
        var name: String = ""
        var type: String = ""
        var position: Long = 0
    }
    interface Port<T : ServerRecord> {
        var busy: Boolean
        fun resetStall()
        fun capture(playback: Playback)
        fun stopPlayer()
        fun clearLinks()
        fun cancelRequests()
        fun clearSession()
        fun freshLoad()
        fun restoreTargetUrl(target: T)
        fun activate(target: T)
        fun setIndex(index: Int)
        fun awaitReady(playback: Playback)
    }
    // The original caller still owns the outer catch resetting busy on fatal failures.
    fun activate(target: T, index: Int) {
        port.busy = true
        port.resetStall()
        val playback = Playback()
        try { port.capture(playback) } catch (_: Exception) {}
        try { port.stopPlayer() } catch (_: Exception) {}
        try { port.clearLinks() } catch (_: Exception) {}
        try { port.cancelRequests() } catch (_: Exception) {}
        try { port.clearSession() } catch (_: Exception) {}
        port.freshLoad()
        try { port.restoreTargetUrl(target) } catch (_: Exception) {}
        port.activate(target)
        port.setIndex(index)
        port.awaitReady(playback)
    }
}
