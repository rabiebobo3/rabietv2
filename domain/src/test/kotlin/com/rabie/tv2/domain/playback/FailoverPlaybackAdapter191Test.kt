package com.rabie.tv2.domain.playback

import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class FailoverPlaybackAdapter191Test {
    @Test fun failoverLeaseOwnsStopAndRejectsLateReadinessAfterNewPlay() {
        val commands = PlaybackCommandOwner191()
        val adapter = FailoverPlaybackAdapter191(commands)
        val stopped = AtomicInteger()
        val replayed = AtomicInteger()
        val lease = adapter.begin("failover:server-2") { stopped.incrementAndGet() }
        assertEquals(1, stopped.get())
        assertTrue(adapter.isCurrent(lease))

        commands.beginSwitch("user-selected-channel")
        assertFalse(adapter.isCurrent(lease))
        assertFalse(adapter.deliverIfCurrent(lease) { replayed.incrementAndGet() })
        assertEquals(0, replayed.get())
    }

    @Test fun newerFailoverInvalidatesOlderLeaseAndRunsOnlyItsStop() {
        val commands = PlaybackCommandOwner191()
        val adapter = FailoverPlaybackAdapter191(commands)
        val firstStop = AtomicInteger()
        val secondStop = AtomicInteger()
        val first = adapter.begin("server-1") { firstStop.incrementAndGet() }
        val second = adapter.begin("server-2") { secondStop.incrementAndGet() }
        assertFalse(adapter.isCurrent(first))
        assertTrue(adapter.isCurrent(second))
        assertEquals(1, firstStop.get())
        assertEquals(1, secondStop.get())
    }

    @Test fun concurrentFailoverAndSelectionLeavesExactlyOneCurrentLease() {
        val commands = PlaybackCommandOwner191()
        val adapter = FailoverPlaybackAdapter191(commands)
        val pool = Executors.newFixedThreadPool(32)
        val ready = CountDownLatch(32)
        val start = CountDownLatch(1)
        val leases = java.util.Collections.synchronizedList(mutableListOf<FailoverPlaybackAdapter191.Lease>())
        repeat(32) { index -> pool.submit {
            ready.countDown()
            start.await()
            leases += adapter.begin("server-$index") {}
        } }
        assertTrue(ready.await(5, TimeUnit.SECONDS))
        start.countDown()
        pool.shutdown()
        assertTrue(pool.awaitTermination(5, TimeUnit.SECONDS))
        assertEquals(32, leases.size)
        assertEquals(1, leases.count(adapter::isCurrent))
    }
}
