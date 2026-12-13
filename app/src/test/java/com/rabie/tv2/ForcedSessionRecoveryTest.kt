package com.rabie.tv2

import com.rabie.tv2.domain.catalogue.CatalogueSessionCoordinator;
import com.rabie.tv2.domain.catalogue.CatalogueSessionPort;
import org.junit.Assert.*;
import org.junit.Test;

/** Exercises wait/renew/new-link ordering with the adapter's forced-readiness contract. */
class ForcedSessionRecoveryTest {
    private class Recovery : CatalogueSessionPort {
        var validFlag = true
        var requested = false
        var token = "expired-but-not-empty"
        var busy = false
        var now = 0L
        var renewals = 0
        var freshLinks = 0
        var timeouts = 0
        val work = mutableListOf<Runnable>()
        override fun valid() = validFlag
        override fun ready() = requested && token.isNotEmpty()
        override fun reconnecting(): Boolean {
            if (busy) requested = true
            return busy
        }
        override fun renew() { requested = true; renewals++; token = ""; busy = true }
        override fun resumeCatalogue() { freshLinks++ }
        override fun showWaiting() {}
        override fun showTimeout() { timeouts++ }
        override fun post(work: Runnable, delayMillis: Long) { this.work.add(work) }
        override fun nowMillis() = now
        fun start() = CatalogueSessionCoordinator(this).start()
        fun tick() = work.removeAt(0).run()
    }
    @Test fun nonemptyExpiredTokenDoesNotBypassForcedRenewal() {
        val r = Recovery(); r.start()
        assertEquals(1,r.renewals); assertEquals(0,r.freshLinks)
    }
    @Test fun tokenArrivalAloneDoesNotResumeUntilHandshakeCompletes() {
        val r = Recovery(); r.start(); r.token="fresh"; r.tick()
        assertEquals(0,r.freshLinks)
        r.busy=false; r.tick(); assertEquals(1,r.freshLinks); assertTrue(r.work.isEmpty())
    }
    @Test fun existingRenewalIsJoinedNotDuplicated() {
        val r = Recovery(); r.busy=true; r.token=""; r.start()
        assertEquals(0,r.renewals)
        r.token="fresh"; r.busy=false; r.tick(); assertEquals(1,r.freshLinks)
    }
    @Test fun changedSelectionOrSourceSuppressesFreshLink() {
        val r = Recovery(); r.start(); r.validFlag=false; r.token="fresh"; r.busy=false; r.tick()
        assertEquals(0,r.freshLinks); assertTrue(r.work.isEmpty())
    }
    @Test fun failedRenewalTimesOutWithoutReplayingOldLink() {
        val r = Recovery(); r.start(); r.now=25000L; r.tick()
        assertEquals(1,r.timeouts); assertEquals(0,r.freshLinks); assertTrue(r.work.isEmpty())
    }
}
