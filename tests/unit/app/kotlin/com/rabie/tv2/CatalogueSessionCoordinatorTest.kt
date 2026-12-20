package com.rabie.tv2

import com.rabie.tv2.domain.catalogue.CatalogueSessionCoordinator;
import com.rabie.tv2.domain.catalogue.CatalogueSessionPort;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.features.main.runtime.*
class CatalogueSessionCoordinatorTest {
    private class Port : CatalogueSessionPort {
        var isValid = true
        var isReady = false
        var isReconnecting = false
        var time = 1000L
        val events = arrayListOf<String>()
        val queue = arrayListOf<Pair<Runnable, Long>>()
        override fun valid() = isValid
        override fun ready() = isReady
        override fun reconnecting() = isReconnecting
        override fun nowMillis() = time
        override fun renew() { events.add("renew") }
        override fun resumeCatalogue() { events.add("resume") }
        override fun showWaiting() { events.add("waiting") }
        override fun showTimeout() { events.add("timeout") }
        override fun post(work: Runnable, delayMillis: Long) { queue.add(work to delayMillis) }
        fun tick() { val (work, delay) = queue.removeAt(0); time += delay; work.run() }
    }
    @Test fun readySessionResumesImmediatelyWithoutScheduling() {
        val p = Port().apply { isReady = true }; CatalogueSessionCoordinator(p).start()
        assertEquals(listOf("resume"), p.events); assertTrue(p.queue.isEmpty())
    }
    @Test fun missingSessionRenewsOnceThenShowsWait() {
        val p = Port(); CatalogueSessionCoordinator(p).start()
        assertEquals(listOf("renew", "waiting"), p.events)
        assertEquals(0L, p.queue.single().second)
        p.tick(); assertEquals(400L, p.queue.single().second)
        assertEquals(1, p.events.count { it == "renew" })
    }
    @Test fun alreadyReconnectingDoesNotRenewAgainEvenWithToken() {
        val p = Port().apply { isReady = true; isReconnecting = true }
        CatalogueSessionCoordinator(p).start()
        assertEquals(listOf("waiting"), p.events); p.tick()
        assertEquals(400L, p.queue.single().second)
    }
    @Test fun completedRenewalResumesAndStopsPolling() {
        val p = Port(); CatalogueSessionCoordinator(p).start(); p.tick()
        p.isReady = true; p.tick()
        assertEquals(listOf("renew", "waiting", "resume"), p.events); assertTrue(p.queue.isEmpty())
    }
    @Test fun staleRequestStopsWithoutResumingOrTimeout() {
        val p = Port(); CatalogueSessionCoordinator(p).start()
        p.isValid = false; p.isReady = true; p.time += 30000; p.tick()
        assertEquals(listOf("renew", "waiting"), p.events); assertTrue(p.queue.isEmpty())
    }
    @Test fun missingSessionTimesOutAtDeadline() {
        val p = Port(); CatalogueSessionCoordinator(p).start(); p.time = 26000; p.tick()
        assertEquals(listOf("renew", "waiting", "timeout"), p.events); assertTrue(p.queue.isEmpty())
    }
    @Test fun beforeDeadlineContinuesPolling() {
        val p = Port(); CatalogueSessionCoordinator(p).start(); p.time = 25999; p.tick()
        assertFalse(p.events.contains("timeout")); assertEquals(400L, p.queue.single().second)
    }
    @Test fun readinessAtDeadlineWinsOverTimeoutAsBefore() {
        val p = Port(); CatalogueSessionCoordinator(p).start(); p.time = 26000; p.isReady = true; p.tick()
        assertTrue(p.events.contains("resume")); assertFalse(p.events.contains("timeout"))
    }
    @Test fun invalidReadyRequestDoesNotResume() {
        val p = Port().apply { isReady = true; isValid = false }; CatalogueSessionCoordinator(p).start()
        assertTrue(p.events.isEmpty()); assertTrue(p.queue.isEmpty())
    }
    @Test fun overlappingRequestsRemainIndependent() {
        val old = Port(); val latest = Port()
        CatalogueSessionCoordinator(old).start(); CatalogueSessionCoordinator(latest).start()
        old.isValid = false; latest.isReady = true; old.tick(); latest.tick()
        assertFalse(old.events.contains("resume")); assertTrue(latest.events.contains("resume"))
    }
}
