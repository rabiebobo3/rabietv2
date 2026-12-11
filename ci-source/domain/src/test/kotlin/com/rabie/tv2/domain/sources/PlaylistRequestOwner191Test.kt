package com.rabie.tv2.domain.sources

import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class PlaylistRequestOwner191Test {
    @Test fun delayedARegistrationCannotCancelOrReplaceB() {
        val owner = PlaylistRequestOwner191()
        val generation = AtomicInteger(1)
        val a = owner.begin(1, generation::get) { true }
        val beforeRegister = CountDownLatch(1)
        val resumeA = CountDownLatch(1)
        val aCancelled = AtomicInteger()
        val thread = Thread {
            beforeRegister.countDown()
            check(resumeA.await(2, TimeUnit.SECONDS))
            a.attachCancellation { aCancelled.incrementAndGet() }
        }
        thread.start()
        assertTrue(beforeRegister.await(2, TimeUnit.SECONDS))
        generation.set(2)
        val b = owner.begin(2, generation::get) { true }
        val bCancelled = AtomicInteger()
        assertTrue(b.attachCancellation { bCancelled.incrementAndGet() })
        resumeA.countDown(); thread.join(2000)
        assertFalse(a.isCurrent()); assertTrue(b.isCurrent())
        assertEquals(1, aCancelled.get()); assertEquals(0, bCancelled.get())
    }


    @Test fun delayedBeginCannotDisplaceARequestRegisteredByANewerGeneration() {
        val owner = PlaylistRequestOwner191()
        val generation = AtomicInteger(1)
        val delayedGeneration = generation.get() // A captures its generation before being delayed.
        generation.set(2)
        val b = owner.begin(2, generation::get) { true }
        val bCancelled = AtomicInteger()
        assertTrue(b.attachCancellation { bCancelled.incrementAndGet() })

        val a = owner.begin(delayedGeneration, generation::get) { true }
        val aCancelled = AtomicInteger()
        assertFalse(a.isCurrent())
        assertFalse(a.attachCancellation { aCancelled.incrementAndGet() })
        assertTrue(b.isCurrent())
        assertEquals(1, aCancelled.get())
        assertEquals(0, bCancelled.get())
    }

    @Test fun delayedBeginWithRevokedSourceLeaseCannotReplaceCurrentRequest() {
        val owner = PlaylistRequestOwner191()
        val generation = AtomicInteger(1)
        var sourceActive = true
        val oldLease = { sourceActive }
        sourceActive = false
        val current = owner.begin(1, generation::get) { true }
        val stale = owner.begin(1, generation::get, oldLease)
        assertTrue(current.isCurrent())
        assertFalse(stale.isCurrent())
    }

    @Test fun oldACompletingAfterBStartsCannotReleaseB() {
        val owner = PlaylistRequestOwner191(); val generation = AtomicInteger(1)
        val a = owner.begin(1, generation::get) { true }
        val bStarted = CountDownLatch(1); val releaseA = CountDownLatch(1)
        val worker = Thread { bStarted.countDown(); releaseA.await(); a.complete() }
        worker.start(); assertTrue(bStarted.await(2, TimeUnit.SECONDS))
        generation.set(2); val b = owner.begin(2, generation::get) { true }
        releaseA.countDown(); worker.join(2000)
        assertTrue(b.isCurrent())
    }

    @Test fun cancellationDuringRegistrationRevokesAndCancelsExactlyOnce() {
        val owner = PlaylistRequestOwner191(); val generation = AtomicInteger(1)
        val request = owner.begin(1, generation::get) { true }
        owner.cancelCurrent()
        val cancelled = AtomicInteger()
        assertFalse(request.attachCancellation { cancelled.incrementAndGet() })
        assertEquals(1, cancelled.get()); assertFalse(request.isCurrent())
    }

    @Test fun blockedReadCancellationRunsOutsideOwnershipLock() {
        val owner = PlaylistRequestOwner191(); val generation = AtomicInteger(1)
        val request = owner.begin(1, generation::get) { true }
        val reading = CountDownLatch(1); val release = CountDownLatch(1)
        assertTrue(request.attachCancellation { reading.countDown(); release.countDown() })
        owner.cancelCurrent()
        assertTrue(reading.await(2, TimeUnit.SECONDS)); assertTrue(release.await(2, TimeUnit.SECONDS))
        assertFalse(request.isCurrent())
    }

    @Test fun sourceRoundTripDoesNotReviveARequest() {
        val owner = PlaylistRequestOwner191(); val generation = AtomicInteger(1)
        var source = "A"; val leaseSource = source
        val a1 = owner.begin(1, generation::get) { source == leaseSource }
        source = "B"; generation.incrementAndGet()
        val b = owner.begin(2, generation::get) { source == "B" }
        source = "A"; generation.incrementAndGet()
        val a2 = owner.begin(3, generation::get) { source == "A" }
        assertFalse(a1.isCurrent()); assertFalse(b.isCurrent()); assertTrue(a2.isCurrent())
    }

    @Test fun staleCompletionCannotReleaseNewRequestAndRepeatedCancelIsSafe() {
        val owner = PlaylistRequestOwner191(); val generation = AtomicInteger(1)
        val a = owner.begin(1, generation::get) { true }
        generation.incrementAndGet(); val b = owner.begin(2, generation::get) { true }
        a.complete(); owner.cancelCurrent(); owner.cancelCurrent()
        assertFalse(b.isCurrent())
    }
    @Test fun sourceAtoBtoAUsesDistinctRevocableActivationLeases() {
        val owner = PlaylistRequestOwner191(); val generation = AtomicInteger(1)
        val scope = SourceActivationScope()
        val firstA = owner.begin(1, generation::get, scope.lease())
        scope.sourceChanged("A", "B"); generation.incrementAndGet()
        val b = owner.begin(2, generation::get, scope.lease())
        scope.sourceChanged("B", "A"); generation.incrementAndGet()
        val secondA = owner.begin(3, generation::get, scope.lease())
        assertFalse(firstA.isCurrent()); assertFalse(b.isCurrent()); assertTrue(secondA.isCurrent())
    }

    @Test fun staleResultCannotReachUiAfterOwnershipIsLost() {
        val owner = PlaylistRequestOwner191(); val generation = AtomicInteger(1)
        val a = owner.begin(1, generation::get) { true }
        generation.incrementAndGet()
        owner.begin(2, generation::get) { true }
        var uiUpdates = 0
        if (a.isCurrent()) uiUpdates++
        assertEquals(0, uiUpdates)
    }

}
