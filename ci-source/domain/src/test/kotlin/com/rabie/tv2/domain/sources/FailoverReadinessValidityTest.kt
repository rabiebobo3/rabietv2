package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.model.ServerRecord;
import org.junit.Assert.*;
import org.junit.Test;

class FailoverReadinessValidityTest {
    private class Fake : FailoverReadinessPoller.Port {
        val state=FailoverState<ServerRecord>().also { it.busy=true; it.silent=true }
        val tasks=arrayListOf<Runnable>(); val delays=arrayListOf<Long>(); val trace=arrayListOf<String>()
        var count=0; var onRead:()->Unit={}; var onReplay:()->Unit={}; var onNext:()->Unit={}
        override var busy:Boolean get()=state.busy
            set(v) { trace.add("busy:$v"); state.busy=v }
        override var silent:Boolean get()=state.silent
            set(v) { trace.add("silent:$v"); state.silent=v }
        override fun catalogueSize():Int { trace.add("size"); onRead(); return count }
        override fun later(task:Runnable,delayMillis:Long) { trace.add("later"); tasks.add(task); delays.add(delayMillis) }
        override fun replay(name:String,type:String,position:Long) { trace.add("replay"); onReplay() }
        override fun next(reason:String) { trace.add("next"); onNext() }
        fun tick() { tasks.removeAt(0).run() }
        fun start(valid:()->Boolean=state.readinessLease()) { FailoverReadinessPoller(this,valid).start("Channel","live",9L) }
    }
    @Test fun invalidBeforeStartSchedulesNothing() {
        val p=Fake(); p.start { false }; assertTrue(p.trace.isEmpty())
    }
    @Test fun revokedBeforeFirstTickDoesNotReadOrMutate() {
        val p=Fake(); p.count=4; p.start(); p.state.invalidateReadiness(); p.tick()
        assertEquals(listOf("later"),p.trace); assertTrue(p.busy); assertTrue(p.silent)
    }
    @Test fun invalidationDuringCatalogueReadPreventsCompletion() {
        val p=Fake(); p.count=4; p.onRead={p.state.invalidateReadiness()}; p.start(); p.tick()
        assertEquals(listOf("later","size"),p.trace); assertTrue(p.busy); assertTrue(p.silent)
    }
    @Test fun revocationStopsSubsequentRetryWithoutAnotherSchedule() {
        val p=Fake(); p.start(); p.tick(); p.state.invalidateReadiness(); p.tick()
        assertEquals(listOf(2500L,1000L),p.delays); assertEquals(1,p.trace.count { it=="size" })
    }
    @Test fun replayStartingAnotherActivationDoesNotClearItsSilentFlag() {
        val p=Fake(); p.count=4
        p.onReplay={p.state.activationStarted(true); p.state.busy=true; p.state.silent=true}
        p.start(); p.tick(); assertTrue(p.busy); assertTrue(p.silent)
        assertFalse(p.trace.contains("silent:false"))
    }
    @Test fun timeoutStartingAnotherActivationDoesNotClearItsFlags() {
        val p=Fake(); p.onNext={p.state.activationStarted(true); p.state.busy=true; p.state.silent=true}
        p.start(); repeat(41) { p.tick() }
        assertTrue(p.trace.contains("next")); assertTrue(p.busy); assertTrue(p.silent)
        assertFalse(p.trace.contains("silent:false"))
    }
    @Test fun sameServerReactivationStillRevokesOldPoll() {
        val p=Fake(); p.count=4; p.start(); p.state.activationStarted(false)
        p.state.busy=true; p.state.silent=true; p.tick()
        assertFalse(p.trace.contains("size")); assertTrue(p.busy); assertTrue(p.silent)
    }
    @Test fun newPollCanCompleteWhileOlderPollIsIgnored() {
        val p=Fake(); p.count=4; p.start(); p.state.activationStarted(true); p.start()
        p.tick(); assertFalse(p.trace.contains("replay")); p.tick()
        assertEquals(1,p.trace.count { it=="replay" }); assertFalse(p.busy); assertFalse(p.silent)
    }
    @Test fun expectedServerPredicateIsCheckedBeforeRead() {
        val p=Fake(); val lease=p.state.readinessLease(); var server="A"
        p.start { lease() && server=="A" }; server="B"; p.tick()
        assertFalse(p.trace.contains("size"))
    }
    @Test fun destroyedScreenPredicateStopsPendingPoll() {
        val p=Fake(); val lease=p.state.readinessLease(); var destroyed=false
        p.start { lease() && !destroyed }; destroyed=true; p.tick()
        assertFalse(p.trace.contains("size")); assertTrue(p.tasks.isEmpty())
    }
}
