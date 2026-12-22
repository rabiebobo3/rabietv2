package com.rabie.tv2.domain.sources

import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RescueSourceCompletionOwner191Test {
    @Test fun waitsForBothPanelAndLegacyLookupsAndFinishesOnlyOnce() {
        val owner = RescueSourceCompletionOwner191()
        assertTrue(owner.canAccept(true))
        assertEquals(RescueSourceCompletionOwner191.Completion.WAITING, owner.sourceCompleted(true))
        assertFalse(owner.isCompleted())
        assertEquals(RescueSourceCompletionOwner191.Completion.FINISH, owner.sourceCompleted(true))
        assertTrue(owner.isCompleted())
        assertEquals(RescueSourceCompletionOwner191.Completion.REJECTED, owner.sourceCompleted(true))
    }

    @Test fun failedSourceStillCountsAsItsTerminalCompletion() {
        val owner = RescueSourceCompletionOwner191(expectedSources = 2)
        // A failed Firebase request is represented by the adapter completing with no snapshot.
        assertEquals(RescueSourceCompletionOwner191.Completion.WAITING, owner.sourceCompleted(true))
        assertEquals(RescueSourceCompletionOwner191.Completion.FINISH, owner.sourceCompleted(true))
    }

    @Test fun timeoutClaimsCompletionAndRejectsLateSourceCallbacks() {
        val owner = RescueSourceCompletionOwner191()
        assertEquals(RescueSourceCompletionOwner191.Completion.WAITING, owner.sourceCompleted(true))
        assertTrue(owner.claimTimeout(true))
        assertFalse(owner.claimTimeout(true))
        assertFalse(owner.canAccept(true))
        assertEquals(RescueSourceCompletionOwner191.Completion.REJECTED, owner.sourceCompleted(true))
    }

    @Test fun staleCallbacksDoNotConsumeSourceSlotsOrClaimTimeout() {
        val owner = RescueSourceCompletionOwner191()
        assertFalse(owner.canAccept(false))
        assertEquals(RescueSourceCompletionOwner191.Completion.REJECTED, owner.sourceCompleted(false))
        assertFalse(owner.claimTimeout(false))
        assertEquals(RescueSourceCompletionOwner191.Completion.WAITING, owner.sourceCompleted(true))
        assertEquals(RescueSourceCompletionOwner191.Completion.FINISH, owner.sourceCompleted(true))
    }

    @Test fun concurrentCompletionsProduceOneTerminalFinish() {
        val owner = RescueSourceCompletionOwner191(expectedSources = 64)
        val pool = Executors.newFixedThreadPool(8)
        val ready = CountDownLatch(64)
        val start = CountDownLatch(1)
        val finishes = AtomicInteger()
        repeat(64) {
            pool.execute {
                ready.countDown()
                start.await()
                if (owner.sourceCompleted(true) == RescueSourceCompletionOwner191.Completion.FINISH) finishes.incrementAndGet()
            }
        }
        assertTrue(ready.await(2, TimeUnit.SECONDS))
        start.countDown()
        pool.shutdown()
        assertTrue(pool.awaitTermination(2, TimeUnit.SECONDS))
        assertEquals(1, finishes.get())
        assertTrue(owner.isCompleted())
    }
}
