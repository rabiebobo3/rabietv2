package com.rabie.tv2

import com.rabie.tv2.domain.model.ServerRecord;
import com.rabie.tv2.domain.failover.FailoverActivationCoordinator.Playback;
import com.rabie.tv2.domain.failover.FailoverActivationCoordinator.Port;
import com.rabie.tv2.domain.failover.FailoverActivationCoordinator

/** Frozen original activation sequence; platform statement boundaries supplied by test port. */
class LegacyFailoverActivation(private val port:Port<ServerRecord>) {
 fun activate(target:ServerRecord,idx:Int) {
port.busy = true;
port.resetStall();
val playback = Playback()
try { port.capture(playback) } catch (e: Exception) {}
try { port.stopPlayer(); } catch (e: Exception) {}
try { port.clearLinks(); } catch (e: Exception) {}
try { port.cancelRequests(); } catch (e: Exception) {}
try { port.clearSession(); } catch (e: Exception) {}
// صامت: لا أي كتابة على الشاشة أثناء التبديل التلقائي
port.freshLoad(); // جلب حقيقي من السيرفر الجديد — بلا تخزين ذكي عند التبديل
try { port.restoreTargetUrl(target) } catch (e: Exception) {}
port.activate(target);
port.setIndex(idx);
port.awaitReady(playback)
 }
}
