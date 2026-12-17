package com.rabie.tv2.domain.sources

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class StalkerRequestCallbackOwner191Test {
    @Test fun onlyFirstTerminalCallbackCanClaimDelivery() {
        val owner = StalkerRequestCallbackOwner191()
        assertFalse(owner.isClaimed())
        assertTrue(owner.claim())
        assertTrue(owner.isClaimed())
        repeat(20) { assertFalse(owner.claim()) }
    }

    @Test fun concurrentSuccessAndErrorRaceHasExactlyOneWinner() {
        val owner = StalkerRequestCallbackOwner191()
        val winners = AtomicInteger()
        val ready = CountDownLatch(2)
        val start = CountDownLatch(1)
        val pool = Executors.newFixedThreadPool(2)
        try {
            repeat(2) {
                pool.execute {
                    ready.countDown()
                    start.await()
                    if (owner.claim()) winners.incrementAndGet()
                }
            }
            assertTrue(ready.await(2, TimeUnit.SECONDS))
            start.countDown()
            pool.shutdown()
            assertTrue(pool.awaitTermination(2, TimeUnit.SECONDS))
            assertEquals(1, winners.get())
        } finally {
            pool.shutdownNow()
        }
    }

    @Test fun eachRequestGetsIndependentOwnership() {
        val first = StalkerRequestCallbackOwner191()
        val second = StalkerRequestCallbackOwner191()
        assertTrue(first.claim())
        assertTrue(second.claim())
        assertFalse(first.claim())
        assertFalse(second.claim())
    }
}
