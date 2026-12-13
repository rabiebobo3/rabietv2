package com.rabie.tv2.domain.playback

import org.junit.Assert.*
import org.junit.Test

class HeartbeatTaskOwner191Test {
    private class Queue : HeartbeatTaskScheduler191 {
        val heartbeat = mutableListOf<Runnable>()
        val main = mutableListOf<Runnable>()
        override fun postHeartbeat(task: Runnable, delayMillis: Long) { heartbeat.add(task) }
        override fun postMain(task: Runnable, delayMillis: Long) { main.add(task) }
        override fun removeHeartbeat(task: Runnable) { heartbeat.removeAll { it === task } }
        override fun removeMain(task: Runnable) { main.removeAll { it === task } }
        fun takeHeartbeat(): Runnable = heartbeat.removeAt(0)
        fun takeMain(): Runnable = main.removeAt(0)
    }

    @Test fun repeatedStartKeepsOnlyTheNewestHeartbeat() {
        val queue = Queue(); val owner = HeartbeatTaskOwner191(queue)
        var first = 0; var second = 0
        owner.start { Runnable { first++ } }
        val stale = queue.takeHeartbeat()
        owner.start { Runnable { second++ } }
        stale.run()
        queue.takeHeartbeat().run()
        assertEquals(0, first); assertEquals(1, second)
        assertEquals(0, queue.heartbeat.size)
    }

    @Test fun stopThenStartRejectsOldHeartbeatAndAcceptsNewOne() {
        val queue = Queue(); val owner = HeartbeatTaskOwner191(queue)
        var oldRuns = 0; var newRuns = 0
        owner.start { Runnable { oldRuns++ } }
        val stale = queue.takeHeartbeat()
        owner.stop()
        owner.start { Runnable { newRuns++ } }
        stale.run()
        queue.takeHeartbeat().run()
        assertEquals(0, oldRuns); assertEquals(1, newRuns)
    }

    @Test fun stopCancelsDelayedMainWorkAndRejectsAlreadyDequeuedCallback() {
        val queue = Queue(); val owner = HeartbeatTaskOwner191(queue)
        var ran = 0
        val tick = Runnable { ran++ }
        owner.start { tick }
        owner.postMain(tick, 2000L)
        val stale = queue.takeMain()
        owner.stop()
        stale.run()
        assertEquals(0, ran); assertTrue(queue.main.isEmpty())
    }

    @Test fun closeIsIdempotentAndPreventsRestart() {
        val queue = Queue(); val owner = HeartbeatTaskOwner191(queue)
        var ran = 0
        owner.start { Runnable { ran++ } }
        val stale = queue.takeHeartbeat()
        owner.close(); owner.close()
        assertFalse(owner.start { Runnable { ran++ } })
        stale.run()
        assertEquals(0, ran); assertFalse(owner.isRunning())
    }
    @Test fun staleTickCannotScheduleIntoNewGeneration() {
        val queue = Queue(); val owner = HeartbeatTaskOwner191(queue)
        val oldTick = Runnable { }
        val newTick = Runnable { }
        owner.start { oldTick }
        owner.stop()
        owner.start { newTick }
        owner.postMain(oldTick, 2000L)
        assertTrue(queue.main.isEmpty())
        owner.postMain(newTick, 2000L)
        assertEquals(1, queue.main.size)
    }


    @Test fun ownedActionIsCancelledAndRejectedAfterStopEvenIfDequeued() {
        val queue = Queue(); val owner = HeartbeatTaskOwner191(queue)
        var ran = 0
        val tick = Runnable { }
        owner.start { tick }
        owner.postOwned(tick, { ran++ })
        val pending = queue.takeMain()
        owner.stop()
        pending.run()
        assertEquals(0, ran)
        assertTrue(queue.main.isEmpty())
    }

    @Test fun oldGenerationCannotPostOwnedActionAfterRestart() {
        val queue = Queue(); val owner = HeartbeatTaskOwner191(queue)
        var oldRuns = 0; var newRuns = 0
        val oldTick = Runnable { }; val newTick = Runnable { }
        owner.start { oldTick }
        owner.stop()
        owner.start { newTick }
        owner.postOwned(oldTick, { oldRuns++ })
        owner.postOwned(newTick, { newRuns++ })
        queue.takeMain().run()
        assertEquals(0, oldRuns); assertEquals(1, newRuns)
    }

    @Test fun channelOrSourceLeaseCapturedAtSchedulingRejectsStaleRecovery() {
        val queue = Queue(); val owner = HeartbeatTaskOwner191(queue)
        var channel = "channel-A"; var source = "source-A"; var generation = 1
        var ran = 0
        val tick = Runnable { }
        owner.start { tick }
        val capturedChannel = channel; val capturedSource = source; val capturedGeneration = generation
        val lease = { channel == capturedChannel && source == capturedSource && generation == capturedGeneration }
        owner.postOwned(tick, { ran++ }, lease)
        val pending = queue.takeMain()
        channel = "channel-B"
        pending.run()
        assertEquals(0, ran)
        channel = "channel-A"; source = "source-B"; generation++
        owner.postOwned(tick, { ran++ }, lease)
        assertTrue(queue.main.isEmpty())
    }

    @Test fun destroyCancelsPendingOwnedActionAndCloseTwiceIsSafe() {
        val queue = Queue(); val owner = HeartbeatTaskOwner191(queue)
        var ran = 0; val tick = Runnable { }
        owner.start { tick }; owner.postOwned(tick, { ran++ })
        val pending = queue.takeMain()
        owner.close(); owner.close(); pending.run()
        assertEquals(0, ran); assertFalse(owner.start { Runnable { } })
    }

    @Test fun repeatedOwnedSchedulingDoesNotCreateDuplicateHeartbeatTicks() {
        val queue = Queue(); val owner = HeartbeatTaskOwner191(queue)
        val tick = Runnable { }; owner.start { tick }
        // The initial Tick is pending; duplicate requests cannot enqueue another copy.
        repeat(8) { owner.postHeartbeat(tick, 1000L) }
        assertEquals(1, queue.heartbeat.size)
        queue.takeHeartbeat().run()
        repeat(8) { owner.postHeartbeat(tick, 1000L) }
        assertEquals(1, queue.heartbeat.size)
    }

}
