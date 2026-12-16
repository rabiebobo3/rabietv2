package com.rabie.tv2.domain.playback

import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class PlaybackCommandOwner191Test {
    @Test fun ticketsCannotCrossSessionOwnersEvenWithMatchingGenerations() {
        val a = PlaybackCommandOwner191()
        val b = PlaybackCommandOwner191()
        val ticketA = a.beginSwitch("a")
        val ticketB = b.beginSwitch("b")
        assertEquals(ticketA.generation, ticketB.generation)
        assertFalse(b.isCurrent(ticketA))
        assertFalse(b.registerCancellation(ticketA) { fail("foreign cancellation") })
        assertFalse(b.deliverIfCurrent(ticketA) { fail("foreign mutation") })
        assertNull(b.beginPlayIfCurrent(ticketA))
        assertTrue(b.isCurrent(ticketB))
    }

    @Test fun onlySwitchTicketsMayPromoteToPlayback() {
        val owner = PlaybackCommandOwner191()
        owner.beginSwitch("live")
        assertNull(owner.beginPlayIfCurrent(owner.beginPause()))
        assertNull(owner.beginPlayIfCurrent(owner.beginStop()))
        assertNull(owner.beginPlayIfCurrent(owner.beginPlay()))
        val selected = owner.beginSwitch("new")
        assertNotNull(owner.beginPlayIfCurrent(selected))
    }

    @Test fun localIntentSurvivesBackgroundButNotNewCommandsOrDestroy() {
        val owner = PlaybackCommandOwner191(); owner.beginSwitch("live")
        val lease = owner.localIntentLease(); val other = PlaybackCommandOwner191()
        assertFalse(other.isLocalIntentCurrent(lease))
        owner.onBackground(); owner.onBackground(); assertTrue(owner.isLocalIntentCurrent(lease))
        owner.onForeground(); assertTrue(owner.isLocalIntentCurrent(lease))
        owner.beginPause(); assertFalse(owner.isLocalIntentCurrent(lease))
        val next = owner.localIntentLease(); owner.beginStop(); assertFalse(owner.isLocalIntentCurrent(next))
        val last = owner.localIntentLease(); owner.close(); assertFalse(owner.isLocalIntentCurrent(last))
    }
    @Test fun localIntentIsRevokedBySwitchEvenToSameTarget() {
        val owner = PlaybackCommandOwner191(); owner.beginSwitch("live")
        val lease = owner.localIntentLease(); owner.beginSwitch("live")
        assertFalse(owner.isLocalIntentCurrent(lease))
    }

    @Test fun switchInvalidatesOldTicketAndRunsCancellationOutsideOwner() {
        val owner = PlaybackCommandOwner191()
        val cancelled = AtomicInteger()
        val old = owner.beginSwitch("channel-a")
        assertTrue(owner.registerCancellation(old) { cancelled.incrementAndGet() })
        val current = owner.beginSwitch("channel-b")
        assertEquals(1, cancelled.get())
        assertFalse(owner.isCurrent(old))
        assertTrue(owner.isCurrent(current))
        assertEquals("channel-b", owner.currentTarget())
    }


    @Test fun oneGenerationOwnsAndCancelsMultipleRequests() {
        val owner = PlaybackCommandOwner191()
        val ticket = owner.beginSwitch("live-multi")
        val cancelled = AtomicInteger()
        assertTrue(owner.registerCancellation(ticket) { cancelled.incrementAndGet() })
        assertTrue(owner.registerCancellation(ticket) { cancelled.incrementAndGet() })
        owner.beginPause()
        assertEquals(2, cancelled.get())
    }

    @Test fun staleCallbackCannotMutateCurrentSession() {
        val owner = PlaybackCommandOwner191()
        val old = owner.beginSwitch("a")
        val fresh = owner.beginSwitch("b")
        val mutations = AtomicInteger()
        assertFalse(owner.deliverIfCurrent(old) { mutations.incrementAndGet() })
        assertTrue(owner.deliverIfCurrent(fresh) { mutations.incrementAndGet() })
        assertEquals(1, mutations.get())
    }

    @Test fun backgroundInvalidatesRequestsButPreservesTarget() {
        val owner = PlaybackCommandOwner191()
        val ticket = owner.beginSwitch("vod-7")
        val cancelled = AtomicInteger()
        owner.registerCancellation(ticket) { cancelled.incrementAndGet() }
        owner.onBackground()
        assertFalse(owner.isCurrent(ticket))
        assertEquals(1, cancelled.get())
        assertEquals("vod-7", owner.currentTarget())
        assertEquals(PlaybackCommandOwner191.State.PAUSED, owner.state())
    }

    @Test fun closeCancelsAndRejectsFurtherCommands() {
        val owner = PlaybackCommandOwner191()
        val ticket = owner.beginSwitch("live-1")
        val cancelled = AtomicInteger()
        owner.registerCancellation(ticket) { cancelled.incrementAndGet() }
        owner.close()
        assertEquals(1, cancelled.get())
        assertFalse(owner.isCurrent(ticket))
        assertEquals(PlaybackCommandOwner191.State.DESTROYED, owner.state())
        try { owner.beginPlay(); fail("destroyed owner accepted a command") }
        catch (_: IllegalStateException) { }
    }


    @Test fun stopAndForegroundKeepTheSelectedTargetForLifecycleResume() {
        val owner = PlaybackCommandOwner191()
        owner.beginSwitch("vod-resume")
        owner.beginPause()
        owner.beginStop()
        assertEquals("vod-resume", owner.currentTarget())
        assertEquals(PlaybackCommandOwner191.State.STOPPED, owner.state())
        owner.onForeground()
        assertEquals(PlaybackCommandOwner191.State.ACTIVE, owner.state())
    }

    @Test fun concurrentSwitchesLeaveOnlyLatestGenerationCurrent() {
        val owner = PlaybackCommandOwner191()
        val pool = Executors.newFixedThreadPool(8)
        val start = CountDownLatch(1)
        val done = CountDownLatch(64)
        val tickets = java.util.Collections.synchronizedList(mutableListOf<PlaybackCommandOwner191.Ticket>())
        repeat(64) { i -> pool.execute { start.await(); tickets += owner.beginSwitch("$i"); done.countDown() } }
        start.countDown()
        assertTrue(done.await(5, TimeUnit.SECONDS))
        pool.shutdownNow()
        val current = tickets.maxBy { it.generation }
        assertTrue(owner.isCurrent(current))
        assertEquals(64L, owner.generation())
        assertEquals(current.target, owner.currentTarget())
        assertEquals(1, tickets.count { owner.isCurrent(it) })
    }

    @Test fun cancellationCallbacksRunOutsideMonitorAndCanWaitForNewCommand() {
        val owner = PlaybackCommandOwner191()
        val ticket = owner.beginSwitch("channel-before-cancel")
        val callbackCompleted = java.util.concurrent.CountDownLatch(1)
        val competingCommandCompleted = java.util.concurrent.CountDownLatch(1)
        assertTrue(owner.registerCancellation(ticket) {
            val worker = Thread {
                owner.beginSwitch("channel-from-cancellation")
                competingCommandCompleted.countDown()
            }
            worker.start()
            try {
                check(competingCommandCompleted.await(2, TimeUnit.SECONDS)) {
                    "cancellation callback was invoked while owner monitor was held"
                }
            } finally {
                callbackCompleted.countDown()
            }
        })
        owner.beginPause()
        assertTrue(callbackCompleted.await(2, TimeUnit.SECONDS))
        assertTrue(competingCommandCompleted.await(2, TimeUnit.SECONDS))
        assertEquals("channel-from-cancellation", owner.currentTarget())
    }

    @Test fun oneThrowingCancellationDoesNotPreventOtherOwnedRequestsFromCancelling() {
        val owner = PlaybackCommandOwner191()
        val ticket = owner.beginSwitch("channel-with-two-requests")
        val cancelled = AtomicInteger()
        assertTrue(owner.registerCancellation(ticket) { throw IllegalStateException("transport already closed") })
        assertTrue(owner.registerCancellation(ticket) { cancelled.incrementAndGet() })
        owner.beginStop()
        assertEquals(1, cancelled.get())
        assertEquals(PlaybackCommandOwner191.State.STOPPED, owner.state())
    }

    @Test fun cancellationRegistrationAfterSupersessionIsRejected() {
        val owner = PlaybackCommandOwner191()
        val stale = owner.beginSwitch("old")
        owner.beginSwitch("new")
        val cancelled = AtomicInteger()
        assertFalse(owner.registerCancellation(stale) { cancelled.incrementAndGet() })
        owner.beginPause()
        assertEquals(0, cancelled.get())
    }
}
