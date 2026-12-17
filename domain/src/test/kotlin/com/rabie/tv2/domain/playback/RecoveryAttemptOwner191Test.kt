package com.rabie.tv2.domain.playback

import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class RecoveryAttemptOwner191Test {
    @Test fun staleAttemptCannotFinishOrUnlockNewerAttempt() {
        val owner = RecoveryAttemptOwner191()
        val old = owner.begin()
        val current = owner.begin()
        val unlocks = AtomicInteger()
        assertFalse(owner.finishIfCurrent(old) { unlocks.incrementAndGet() })
        assertTrue(owner.isCurrent(current))
        assertEquals(0, unlocks.get())
        assertTrue(owner.finishIfCurrent(current) { unlocks.incrementAndGet() })
        assertEquals(1, unlocks.get())
    }

    @Test fun stoppedAndRearmedWatchdogRejectsPreviouslyDispatchedCallback() {
        val owner = RecoveryAttemptOwner191()
        val firstGuard = owner.begin()
        // stop invalidates the first guard even if its Runnable was already dispatched
        owner.begin()
        val secondGuard = owner.begin()
        assertFalse(owner.isCurrent(firstGuard))
        assertTrue(owner.isCurrent(secondGuard))
    }

    @Test fun selectionInvalidationRejectsAlreadyDispatchedRecoveryCallback() {
        val owner = RecoveryAttemptOwner191()
        val old = owner.begin()
        var delivered = false
        owner.invalidate()
        assertFalse(owner.finishIfCurrent(old) { delivered = true })
        assertFalse(owner.isCurrent(old))
        assertFalse(delivered)
    }

    @Test fun invalidationDoesNotAllowOldAttemptToFinishNewAttempt() {
        val owner = RecoveryAttemptOwner191()
        val old = owner.begin()
        owner.invalidate()
        val current = owner.begin()
        var oldFinish = 0
        var currentFinish = 0
        assertFalse(owner.finishIfCurrent(old) { oldFinish++ })
        assertTrue(owner.finishIfCurrent(current) { currentFinish++ })
        assertEquals(0, oldFinish)
        assertEquals(1, currentFinish)
    }

    @Test fun concurrentAttemptsHaveUniqueMonotonicOwnership() {
        val owner = RecoveryAttemptOwner191()
        val pool = Executors.newFixedThreadPool(32)
        val ready = CountDownLatch(32)
        val start = CountDownLatch(1)
        val attempts = java.util.Collections.synchronizedList(mutableListOf<Long>())
        repeat(32) {
            pool.submit { ready.countDown(); start.await(); attempts.add(owner.begin()) }
        }
        assertTrue(ready.await(5, TimeUnit.SECONDS))
        start.countDown()
        pool.shutdown()
        assertTrue(pool.awaitTermination(5, TimeUnit.SECONDS))
        assertEquals((1L..32L).toList(), attempts.sorted())
        assertTrue(owner.isCurrent(32L))
    }
}
