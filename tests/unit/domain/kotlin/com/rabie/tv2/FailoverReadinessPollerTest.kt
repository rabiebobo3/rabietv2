package com.rabie.tv2

import com.rabie.tv2.domain.failover.FailoverReadinessPoller;
import org.junit.Assert.*;
import org.junit.Test;
class FailoverReadinessPollerTest {
    private class Fake(val readyAt:Int, val sizeWhenReady:Int, val readFails:Boolean,
                       val failure:String?, val nextBusy:Boolean) : FailoverReadinessPoller.Port {
        val trace=arrayListOf<String>(); val tasks=arrayListOf<Pair<Runnable,Long>>()
        val cancelled=arrayListOf<Runnable>()
        var reads=0
        override var busy=true
            set(value) { event("busy:$value"); field=value }
        override var silent=true
            set(value) { event("silent:$value"); field=value }
        fun event(name:String) { trace.add(name); if (name==failure) throw IllegalStateException(name) }
        override fun catalogueSize():Int {
            event("size"); reads++; if (readFails) throw IllegalStateException("read")
            return if (reads>=readyAt) sizeWhenReady else 0
        }
        override fun later(task:Runnable,delayMillis:Long) { event("later:$delayMillis"); tasks.add(task to delayMillis) }
        override fun cancel(task:Runnable) { cancelled.add(task); tasks.removeAll { it.first === task } }
        override fun replay(name:String,type:String,position:Long) = event("replay:$name:$type:$position")
        override fun next(reason:String) { event("next:$reason"); if (nextBusy) busy=true }
    }
    private fun compare(readyAt:Int=1,size:Int=4,name:String="Channel",silent:Boolean=true,
                        readFails:Boolean=false,failure:String?=null,nextBusy:Boolean=false,
                        changeSilentAt:Int?=null):Fake {
        val old=Fake(readyAt,size,readFails,failure,nextBusy)
        val current=Fake(readyAt,size,readFails,failure,nextBusy)
        old.silent=silent; current.silent=silent
        fun same() {
            assertEquals(old.trace,current.trace); assertEquals(old.busy,current.busy)
            assertEquals(old.silent,current.silent); assertEquals(old.reads,current.reads)
            assertEquals(old.tasks.map { it.second },current.tasks.map { it.second })
        }
        val a=runCatching { LegacyFailoverReadinessPoller(old).start(name,"live",1234L) }
        val b=runCatching { FailoverReadinessPoller(current).start(name,"live",1234L) }
        assertEquals(a.exceptionOrNull()?.javaClass,b.exceptionOrNull()?.javaClass); same()
        repeat(45) { step ->
            if (old.tasks.isNotEmpty()) {
                if (step==changeSilentAt) { old.silent=false; current.silent=false }
                val x=runCatching { old.tasks.removeAt(0).first.run() }
                val y=runCatching { current.tasks.removeAt(0).first.run() }
                assertEquals(x.exceptionOrNull()?.javaClass,y.exceptionOrNull()?.javaClass); same()
            }
        }
        assertTrue(current.tasks.isEmpty())
        return current
    }

    @Test fun explicitCancellationRemovesQueuedCallbackAndPreventsFutureWork() {
        val p=Fake(1,4,false,null,false)
        var finished=0
        val poller=FailoverReadinessPoller(p, onFinished={ finished++ })
        poller.start("Channel","live",1234L)
        assertEquals(1,p.tasks.size)
        val queued=p.tasks.single().first
        poller.cancel()
        assertTrue(p.tasks.isEmpty())
        assertEquals(listOf(queued),p.cancelled)
        assertEquals(1,finished)
        queued.run()
        assertEquals(0,p.reads)
        assertEquals(1,finished)
    }


    @Test fun successfulReadinessReleasesCancellationRegistrationOnce() {
        val p=Fake(1,4,false,null,false)
        var finished=0
        val poller=FailoverReadinessPoller(p, onFinished={ finished++ })
        poller.start("Channel","live",1234L)
        p.tasks.removeAt(0).first.run()
        assertEquals(1,finished)
        poller.cancel()
        assertEquals(1,finished)
    }

    @Test fun cancellationBeforeStartPreventsScheduling() {
        val p=Fake(1,4,false,null,false)
        var finished=0
        val poller=FailoverReadinessPoller(p, onFinished={ finished++ })
        poller.cancel()
        poller.start("Channel","live",1234L)
        assertTrue(p.tasks.isEmpty())
        assertEquals(1,finished)
    }

    @Test fun invalidLeaseCancelsPendingHandlerCallbackImmediatelyWhenItWakes() {
        val p=Fake(1,4,false,null,false)
        var valid=true
        val poller=FailoverReadinessPoller(p, valid={ valid })
        poller.start("Channel","live",1234L)
        valid=false
        p.tasks.removeAt(0).first.run()
        assertTrue(p.tasks.isEmpty())
        assertTrue(p.cancelled.isEmpty()) // callback was already dequeued by the Handler
        assertEquals(0,p.reads)
    }

    @Test fun readinessEffectsAreRejectedWhenAtomicPlaybackDeliveryLosesOwnership() {
        val p=Fake(1,4,false,null,false)
        var finished=0
        val poller=FailoverReadinessPoller(
            p,
            valid={ true },
            onFinished={ finished++ },
            deliverIfCurrent={ false }
        )
        poller.start("Channel","live",1234L)
        p.tasks.removeAt(0).first.run()
        assertTrue(p.busy)
        assertTrue(p.silent)
        assertFalse(p.trace.any { it.startsWith("replay:") || it.startsWith("next:") })
        assertEquals(1,finished)
    }

    @Test fun readyCatalogueCompletesAfterInitialDelay() {
        val p=compare(); assertEquals("later:2500",p.trace[1]); assertEquals(1,p.reads)
        assertTrue(p.trace.contains("replay:Channel:live:1234")); assertFalse(p.busy); assertFalse(p.silent)
    }
    @Test fun thresholdIsStrictlyGreaterThanThree() {
        val p=compare(size=3); assertEquals(41,p.reads); assertTrue(p.trace.any { it.startsWith("next:") })
    }
    @Test fun repeatedPollsUseOneSecondDelay() {
        val p=compare(readyAt=4); assertEquals(3,p.trace.count { it=="later:1000" })
    }
    @Test fun readinessWinsOnFinalAllowedCheck() {
        val p=compare(readyAt=41); assertTrue(p.trace.contains("replay:Channel:live:1234")); assertFalse(p.trace.any { it.startsWith("next:") })
    }
    @Test fun silentTimeoutRequestsNextAndRechecksBusy() {
        val p=compare(readyAt=99,nextBusy=true); assertTrue(p.busy); assertTrue(p.silent)
    }
    @Test fun nonsilentTimeoutReplaysInsteadOfRequestingNext() {
        val p=compare(readyAt=99,silent=false); assertTrue(p.trace.contains("replay:Channel:live:1234")); assertFalse(p.trace.any { it.startsWith("next:") })
    }
    @Test fun emptyNameSkipsReplayAndNext() {
        for (ready in listOf(1,99)) {
            val p=compare(readyAt=ready,name=""); assertFalse(p.trace.any { it.startsWith("replay:") || it.startsWith("next:") })
        }
    }
    @Test fun catalogueReadFailureIsTreatedAsNotReady() { assertEquals(41,compare(readFails=true).reads) }
    @Test fun replayFailureLeavesSilentStateAsOriginal() { assertTrue(compare(failure="replay:Channel:live:1234").silent) }
    @Test fun nextFailurePropagatesWithoutFinalSilentReset() { assertTrue(compare(readyAt=99,failure="next:البديل لا يعطي محتوى").silent) }
    @Test fun scheduleFailurePropagatesToExistingCallerBoundary() { compare(failure="later:2500") }
    @Test fun silentStateIsReadAtTimeoutNotCapturedAtStart() {
        val p=compare(readyAt=99,changeSilentAt=20); assertTrue(p.trace.contains("replay:Channel:live:1234"))
    }
}
