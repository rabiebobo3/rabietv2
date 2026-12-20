package com.rabie.tv2.domain.failover

/** Legacy retry priority and wall-clock cooldown, not a server/account verification policy. */
class FailoverRetryGate(private val port: Port) {
    interface Port {
        val refreshing: Boolean
        fun finishRefresh()
        val busy: Boolean
        fun tryLiveBackup(): Boolean
        fun incrementFailures()
        fun now(): Long
        val quietUntil: Long
        var earliestAt: Long
        fun reprepare()
    }
    fun next() {
        // Intentionally outside the legacy broad catch.
        if (port.refreshing) { port.finishRefresh(); return }
        try {
            if (port.busy) return
            try { if (port.tryLiveBackup()) return } catch (_: Exception) {}
            try { port.incrementFailures() } catch (_: Exception) {}
            if (port.now() < port.quietUntil) return
            if (port.earliestAt > 0 && port.now() < port.earliestAt) return
            port.earliestAt = port.now() + 60000L
            port.reprepare()
        } catch (_: Exception) {}
    }
}
