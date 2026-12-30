package com.rabie.tv2

import com.rabie.tv2.domain.failover.FailoverReadinessPoller.Port;
import com.rabie.tv2.domain.failover.FailoverReadinessPoller
/** Frozen original poll segment, only catalogue/handler/replay/state seam substitutions. */
class LegacyFailoverReadinessPoller(private val port:Port) {
 fun start(sName:String,sType:String,sPos:Long) {
var waited: Int = 0
var poll = object : Runnable {
 public override fun run() {
var size: Int = 0
try { size = port.catalogueSize() } catch (e: Exception) {}
if (size > 3) { port.busy = false; if (!sName.isEmpty()) port.replay(sName, sType, sPos); port.silent = false; }
else if (waited >= 40) { port.busy = false; if (!sName.isEmpty()) { if (port.silent) { port.next("البديل لا يعطي محتوى"); } else { port.replay(sName, sType, sPos); } }; if (!port.busy) { port.silent = false; }; }
else { waited++; port.later(this, 1000); }
}
};
port.later(poll, 2500);
 }
}
