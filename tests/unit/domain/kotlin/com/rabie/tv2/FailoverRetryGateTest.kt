package com.rabie.tv2

import com.rabie.tv2.domain.failover.FailoverRetryGate;
import org.junit.Assert.*;
import org.junit.Test;
class FailoverRetryGateTest {
    private class Fake(val refresh:Boolean,val isBusy:Boolean,val rescued:Boolean,val quiet:Long,
                       earliest:Long,val times:List<Long>,val fail:String?) : FailoverRetryGate.Port {
        val trace=arrayListOf<String>(); var clockIndex=0; var failures=0
        var storedEarliest=earliest
        fun event(name:String) { trace.add(name); if (name==fail) throw IllegalStateException(name) }
        override val refreshing:Boolean get() { event("refreshing"); return refresh }
        override fun finishRefresh() = event("finishRefresh")
        override val busy:Boolean get() { event("busy"); return isBusy }
        override fun tryLiveBackup():Boolean { event("backup"); return rescued }
        override fun incrementFailures() { event("increment"); failures++ }
        override fun now():Long { event("now"); return times[minOf(clockIndex++,times.lastIndex)] }
        override val quietUntil:Long get() { event("quiet"); return quiet }
        override var earliestAt:Long
            get() { event("earliest"); return storedEarliest }
            set(value) { event("set:$value"); storedEarliest=value }
        override fun reprepare() = event("reprepare")
    }
    private fun compare(refresh:Boolean=false,busy:Boolean=false,rescued:Boolean=false,quiet:Long=0,
                        earliest:Long=0,times:List<Long> = listOf(1000L),fail:String?=null):Fake {
        val old=Fake(refresh,busy,rescued,quiet,earliest,times,fail)
        val now=Fake(refresh,busy,rescued,quiet,earliest,times,fail)
        val a=runCatching { LegacyFailoverRetryGate(old).next() }
        val b=runCatching { FailoverRetryGate(now).next() }
        assertEquals(a.exceptionOrNull()?.javaClass,b.exceptionOrNull()?.javaClass)
        assertEquals(old.trace,now.trace); assertEquals(old.failures,now.failures)
        assertEquals(old.storedEarliest,now.storedEarliest); assertEquals(old.clockIndex,now.clockIndex)
        return now
    }
    @Test fun refreshTakesPriorityOverBusyBackupAndClock() {
        assertEquals(listOf("refreshing","finishRefresh"),compare(refresh=true,busy=true,rescued=true).trace)
    }
    @Test fun busyReturnsBeforeBackupOrClock() { assertEquals(listOf("refreshing","busy"),compare(busy=true).trace) }
    @Test fun backupSuccessPreventsFailureCountAndClockReads() {
        val p=compare(rescued=true); assertEquals(0,p.failures); assertFalse(p.trace.contains("now"))
    }
    @Test fun backupFailureStillFallsThroughToRetry() { assertTrue(compare(fail="backup").trace.contains("reprepare")) }
    @Test fun failureCounterFailureDoesNotStopRetry() { assertTrue(compare(fail="increment").trace.contains("reprepare")) }
    @Test fun quietWindowSuppressesReprepareButStillCountsFailure() {
        val p=compare(quiet=1001); assertEquals(1,p.failures); assertFalse(p.trace.contains("earliest"))
    }
    @Test fun quietBoundaryEqualityAllowsRetry() { assertTrue(compare(quiet=1000).trace.contains("reprepare")) }
    @Test fun earliestWindowUsesStrictLessThanBoundary() {
        assertFalse(compare(earliest=1001).trace.contains("reprepare"))
        assertTrue(compare(earliest=1000).trace.contains("reprepare"))
    }
    @Test fun nonpositiveEarliestSkipsSecondClockRead() {
        for (time in listOf(0L,-1L)) assertEquals(2,compare(earliest=time).clockIndex)
    }
    @Test fun clockReadsRemainSeparateAndAssignmentUsesLatestTime() {
        val p=compare(earliest=900,times=listOf(1000L,1100L,1200L)); assertEquals(61200L,p.storedEarliest)
        assertEquals(3,p.clockIndex)
    }
    @Test fun reprepareFailureRetainsCooldownAssignment() { assertEquals(61000L,compare(fail="reprepare").storedEarliest) }
    @Test fun refreshFinishFailurePropagatesOutsideBroadCatch() { compare(refresh=true,fail="finishRefresh") }
}
