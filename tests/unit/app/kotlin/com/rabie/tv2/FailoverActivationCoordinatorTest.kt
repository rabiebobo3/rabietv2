package com.rabie.tv2

import com.rabie.tv2.domain.model.ServerRecord;
import com.rabie.tv2.domain.failover.FailoverActivationCoordinator.Playback;
import com.rabie.tv2.domain.failover.FailoverActivationCoordinator;
import org.junit.Assert.*;
import org.junit.Test;
class FailoverActivationCoordinatorTest {
    private class Fake(val fail:Set<String>,val captureStage:Int) : FailoverActivationCoordinator.Port<ServerRecord> {
        val trace=arrayListOf<String>()
        var snapshot: List<Any>?=null
        var assignedIndex=-1
        var activated:ServerRecord?=null
        override var busy=false
            set(value) { event("busy:$value"); field=value }
        fun event(name:String) { trace.add(name); if (name in fail) throw IllegalStateException(name) }
        override fun resetStall() = event("stall")
        override fun capture(playback:Playback) {
            event("capture")
            if (captureStage==0) return
            playback.name="Channel"
            if (captureStage==1) throw IllegalStateException("type")
            playback.type="live"
            if (captureStage==2) throw IllegalStateException("position")
            playback.position=12345L
        }
        override fun stopPlayer() = event("stop")
        override fun clearLinks() = event("links")
        override fun cancelRequests() = event("cancel")
        override fun clearSession() = event("session")
        override fun freshLoad() = event("fresh")
        override fun restoreTargetUrl(target:ServerRecord) { event("restore"); target.url="restored" }
        override fun activate(target:ServerRecord) { event("activate"); activated=target }
        override fun setIndex(index:Int) { event("index:$index"); this.assignedIndex=index }
        override fun awaitReady(playback:Playback) {
            event("await"); snapshot=listOf(playback.name,playback.type,playback.position)
        }
    }
    private fun compare(fail:Set<String> = emptySet(),captureStage:Int=3):Fake {
        val old=Fake(fail,captureStage); val now=Fake(fail,captureStage)
        val a=ServerRecord().also { it.id="target" }; val b=ServerRecord().also { it.id="target" }
        // Match the existing caller's outer catch, not an invented new coordinator recovery policy.
        val x=runCatching { try { LegacyFailoverActivation(old).activate(a,2) } catch (_:Exception) { old.busy=false } }
        val y=runCatching { try { FailoverActivationCoordinator(now).activate(b,2) } catch (_:Exception) { now.busy=false } }
        assertEquals(x.exceptionOrNull()?.javaClass,y.exceptionOrNull()?.javaClass)
        assertEquals(old.trace,now.trace); assertEquals(old.busy,now.busy)
        assertEquals(old.assignedIndex,now.assignedIndex); assertEquals(old.snapshot,now.snapshot)
        assertEquals(a.url,b.url); assertEquals(old.activated?.id,now.activated?.id)
        if (now.activated!=null) assertSame(b,now.activated)
        return now
    }
    @Test fun activationOrderAndPlaybackArePreserved() {
        val p=compare()
        assertEquals(listOf("busy:true","stall","capture","stop","links","cancel","session","fresh","restore","activate","index:2","await"),p.trace)
        assertEquals(listOf("Channel","live",12345L),p.snapshot); assertTrue(p.busy)
    }
    @Test fun noCurrentPlaybackRetainsEmptyDefaults() { assertEquals(listOf("","",0L),compare(captureStage=0).snapshot) }
    @Test fun nameSurvivesFailureWhileReadingType() { assertEquals(listOf("Channel","",0L),compare(captureStage=1).snapshot) }
    @Test fun nameAndTypeSurviveFailureWhileReadingPosition() { assertEquals(listOf("Channel","live",0L),compare(captureStage=2).snapshot) }
    @Test fun independentCleanupFailuresDoNotAbortActivation() {
        val p=compare(setOf("stop","links","cancel","session")); assertTrue(p.trace.contains("await"))
    }
    @Test fun captureFailureKeepsDefaultsAndContinues() { assertEquals(listOf("","",0L),compare(setOf("capture")).snapshot) }
    @Test fun restoreFailureStillActivatesOriginalTarget() { assertTrue(compare(setOf("restore")).trace.contains("await")) }
    @Test fun activationFailureSkipsIndexAndPollingThenClearsBusy() {
        val p=compare(setOf("activate")); assertEquals(-1,p.assignedIndex); assertFalse(p.trace.contains("await")); assertFalse(p.busy)
    }
    @Test fun freshLoadFailureAbortsBeforeRestore() { assertFalse(compare(setOf("fresh")).trace.contains("restore")) }
    @Test fun stallResetFailureAbortsBeforeCapture() { assertFalse(compare(setOf("stall")).trace.contains("capture")) }
    @Test fun indexFailurePreventsPolling() { assertFalse(compare(setOf("index:2")).trace.contains("await")) }
    @Test fun pollScheduleFailureRetainsAssignedIndexButClearsBusy() {
        val p=compare(setOf("await")); assertEquals(2,p.assignedIndex); assertFalse(p.busy)
    }
}
