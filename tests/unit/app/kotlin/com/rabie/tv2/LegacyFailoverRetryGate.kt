package com.rabie.tv2

import com.rabie.tv2.domain.failover.FailoverRetryGate.Port;
import com.rabie.tv2.domain.failover.FailoverRetryGate

/** Frozen original full retry function with exact state/time/platform seams. */
class LegacyFailoverRetryGate(private val port:Port) {
fun next() {
if(port.refreshing){port.finishRefresh();return}
try {
if (port.busy) return;
try { if (port.tryLiveBackup()) return } catch (eB22: Exception) {}
try { port.incrementFailures() } catch (eOF9: Exception) {}
if (port.now() < port.quietUntil) return;
if (port.earliestAt > 0 && port.now() < port.earliestAt) return;
port.earliestAt = port.now() + 60000L

port.reprepare()
} catch (e: Exception) {}
}

}
