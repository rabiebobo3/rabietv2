package com.rabie.tv2.domain.playback

import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class PlaybackCommandOwner191Test {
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


    @Test fun completedTransportCanUnregisterCancellationBeforeNextCommand() {
        val owner = PlaybackCommandOwner191()
        val ticket = owner.beginSwitch("stalker-episode")
        val cancelled = AtomicInteger()
        val registration = owner.registerCancellationHandle(ticket) { cancelled.incrementAndGet() }
        assertNotNull(registration)
        registration!!.close()
        registration.close()
        owner.beginSwitch("next-episode")
        assertEquals(0, cancelled.get())
    }

    @Test fun activeTransportIsCancelledIfGenerationChangesBeforeCompletion() {
        val owner = PlaybackCommandOwner191()
        val ticket = owner.beginSwitch("stalker-episode")
        val cancelled = AtomicInteger()
        val registration = owner.registerCancellationHandle(ticket) { cancelled.incrementAndGet() }
        assertNotNull(registration)
        owner.beginPause()
        assertEquals(1, cancelled.get())
        registration!!.close()
        assertEquals(1, cancelled.get())
    }

    @Test fun staleTicketCannotAcquireCancellableTransportRegistration() {
        val owner = PlaybackCommandOwner191()
        val stale = owner.beginSwitch("old")
        owner.beginSwitch("new")
        val cancelled = AtomicInteger()
        assertNull(owner.registerCancellationHandle(stale) { cancelled.incrementAndGet() })
        owner.beginStop()
        assertEquals(0, cancelled.get())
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
    @Test fun pauseTicketCannotBePromotedIntoPlayback() {
        val owner = PlaybackCommandOwner191()
        owner.beginSwitch("channel-a")
        val pause = owner.beginPause()
        assertNull(owner.beginPlayIfCurrent(pause))
        assertEquals(PlaybackCommandOwner191.State.PAUSED, owner.state())
    }

    @Test fun stopTicketCannotBePromotedIntoPlayback() {
        val owner = PlaybackCommandOwner191()
        owner.beginSwitch("channel-a")
        val stop = owner.beginStop()
        assertNull(owner.beginPlayIfCurrent(stop))
        assertEquals(PlaybackCommandOwner191.State.STOPPED, owner.state())
    }

    @Test fun selectedTargetTicketCanBePromotedExactlyOnce() {
        val owner = PlaybackCommandOwner191()
        val selection = owner.beginSwitch("channel-a")
        val play = owner.beginPlayIfCurrent(selection)
        assertNotNull(play)
        assertEquals(PlaybackCommandOwner191.Command.PLAY, play!!.command)
        assertFalse(owner.isCurrent(selection))
        assertTrue(owner.isCurrent(play))
        assertNull(owner.beginPlayIfCurrent(selection))
    }

    @Test fun delayedCallbackLeaseExpiresOnNewCommandAndDestroy() {
        val owner = PlaybackCommandOwner191()
        val initial = owner.beginSwitch("vod-a")
        assertTrue(owner.isGenerationCurrent(initial.generation))
        owner.beginSwitch("vod-b")
        assertFalse(owner.isGenerationCurrent(initial.generation))
        val latestGeneration = owner.generation()
        assertTrue(owner.isGenerationCurrent(latestGeneration))
        owner.close()
        assertFalse(owner.isGenerationCurrent(latestGeneration))
    }

    @Test fun delayedResumeLeaseSurvivesForegroundTransitionOnly() {
        val owner = PlaybackCommandOwner191()
        owner.beginSwitch("vod-resume")
        owner.beginStop()
        val scheduledGeneration = owner.generation()
        owner.onForeground()
        assertTrue(owner.isGenerationCurrent(scheduledGeneration))
        owner.beginPause()
        assertFalse(owner.isGenerationCurrent(scheduledGeneration))
    }

}
