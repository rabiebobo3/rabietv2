package com.rabie.tv2

import com.rabie.tv2.core.common.concurrency.CoalescingTask;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.features.login.*
class CoalescingTaskTest {
    @Test fun disallowedRequestDoesNotScheduleWork() {
        val task = CoalescingTask({ false }, { fail("Must not launch") }, { fail("Must not run") })
        task.request()
    }
    @Test fun requestSchedulesButDoesNotOwnThreadExecution() {
        val queued = arrayListOf<() -> Unit>(); var calls = 0
        val task = CoalescingTask({ true }, { queued.add(it) }, { calls++ })
        task.request(); assertEquals(0, calls); assertEquals(1, queued.size)
        queued.removeAt(0)(); assertEquals(1, calls)
    }
    @Test fun pendingRequestsBeforeStartCoalesce() {
        val queued = arrayListOf<() -> Unit>(); var calls = 0
        val task = CoalescingTask({ true }, { queued.add(it) }, { calls++ })
        repeat(100) { task.request() }; assertEquals(1, queued.size)
        queued.removeAt(0)(); assertEquals(1, calls)
    }
    @Test fun requestDuringSaveCausesOneRerunNotParallelWorker() {
        val queued = arrayListOf<() -> Unit>(); var calls = 0
        lateinit var task: CoalescingTask
        task = CoalescingTask({ true }, { queued.add(it) }, {
            calls++
            if (calls == 1) repeat(10) { task.request() }
        })
        task.request(); queued.removeAt(0)()
        assertEquals(2, calls); assertTrue(queued.isEmpty())
    }
    @Test fun completedWorkerCanBeRequestedAgain() {
        var calls = 0
        val task = CoalescingTask({ true }, { it() }, { calls++ })
        task.request(); task.request(); assertEquals(2, calls)
    }
    @Test fun actionFailureReleasesBusyState() {
        var calls = 0
        val task = CoalescingTask({ true }, { it() }, { calls++; if (calls == 1) throw IllegalStateException("fixture") })
        try { task.request(); fail() } catch (_: IllegalStateException) {}
        task.request(); assertEquals(2, calls)
    }
}
