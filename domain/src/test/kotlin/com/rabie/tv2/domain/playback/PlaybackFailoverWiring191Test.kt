package com.rabie.tv2.domain.playback

import com.rabie.tv2.domain.sources.FailoverReadinessPoller
import org.junit.Assert.*
import org.junit.Test

/** Exercises the same owner + source lease combination used by the Android adapter. */
class PlaybackFailoverWiring191Test {
    private class Rig {
        val owner = PlaybackCommandOwner191()
        val failover = FailoverPlaybackAdapter191(owner)
        var sourceValid = true
        var busy = true
        var silent = true
        var replays = 0
        var next = 0
        val tasks = ArrayList<Runnable>()
        val lease = failover.begin("old-channel") { }
        init { owner.registerCancellation(lease.ticket) { if (sourceValid) { busy = false; silent = false } } }
        fun schedule() {
            FailoverReadinessPoller(object : FailoverReadinessPoller.Port {
                override var busy: Boolean get() = this@Rig.busy; set(v) { this@Rig.busy = v }
                override var silent: Boolean get() = this@Rig.silent; set(v) { this@Rig.silent = v }
                override fun catalogueSize() = 5
                override fun later(task: Runnable, delayMillis: Long) { tasks.add(task) }
                override fun replay(name: String, type: String, position: Long) { replays++ }
                override fun next(reason: String) { next++ }
            }, { sourceValid && failover.isCurrent(lease) }).start("old-channel", "live", 0)
        }
    }
    @Test fun newerSelectionCancelsPendingFailoverAndClearsItsBusyState() {
        val r = Rig(); r.schedule(); r.owner.beginSwitch("new-channel"); r.tasks.single().run()
        assertEquals(0, r.replays); assertFalse(r.busy); assertFalse(r.silent)
    }
    @Test fun backgroundCancelsPendingFailover() {
        val r = Rig(); r.schedule(); r.owner.onBackground(); r.tasks.single().run()
        assertEquals(0, r.replays); assertFalse(r.busy)
    }
    @Test fun changedSourceBlocksReplayWithoutMutatingNewSourceState() {
        val r = Rig(); r.schedule(); r.sourceValid = false; r.owner.beginSwitch("other-source"); r.tasks.single().run()
        assertEquals(0, r.replays); assertTrue(r.busy); assertTrue(r.silent)
    }
    @Test fun validFailoverStillReplays() {
        val r = Rig(); r.schedule(); r.tasks.single().run()
        assertEquals(1, r.replays); assertFalse(r.busy); assertFalse(r.silent)
    }
    @Test fun delayedLifecycleReprepareRejectsLaterSelections() {
        val owner = PlaybackCommandOwner191(); owner.beginSwitch("old"); val generation = owner.generation()
        owner.beginSwitch("new"); var invoked = false
        assertFalse(owner.deliverIfGeneration(generation) { invoked = true }); assertFalse(invoked)
    }
}
