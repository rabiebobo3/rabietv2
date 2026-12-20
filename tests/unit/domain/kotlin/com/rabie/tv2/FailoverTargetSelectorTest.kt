package com.rabie.tv2

import com.rabie.tv2.domain.model.ServerRecord;
import com.rabie.tv2.domain.failover.FailoverTargetSelector;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.domain.account.*

class FailoverTargetSelectorTest {
    private class Fake(val values: List<ServerRecord>, val initiallyBusy: Boolean,
                       val current: String, val failure: String?) : FailoverTargetSelector.Port<ServerRecord> {
        val trace=arrayListOf<String>()
        val accepted=arrayListOf<String>()
        var retryAction: (Int,String)->Unit = {_,_->}
        fun event(name:String) { trace.add(name); if (name==failure) throw IllegalStateException(name) }
        override val busy: Boolean get() { event("busy"); return initiallyBusy }
        override val servers: List<ServerRecord> get() { event("servers"); return values }
        override val activeId: String get() { event("active"); return current }
        override var silent=false
            set(value) { event("silent:$value"); field=value }
        override fun exhausted() = event("exhausted")
        override fun retry(index:Int,label:String) { event("retry:$index:$label"); retryAction(index,label) }
    }
    private fun entry(id:String="target",url:String="",mac:String="",file:String="") = ServerRecord().also {
        it.id=id; it.url=url; it.mac=mac; it.filePath=file
    }
    private fun compare(values:List<ServerRecord>,index:Int=0,busy:Boolean=false,current:String="active",failure:String?=null):Fake {
        val old=Fake(values,busy,current,failure); val now=Fake(values,busy,current,failure)
        val legacy=LegacyFailoverTargetSelector(old); val selector=FailoverTargetSelector(now)
        old.retryAction={i,l->legacy.select(i,l)?.let { old.accepted.add(it.id) }}
        now.retryAction={i,l->selector.select(i,l)?.let { now.accepted.add(it.id) }}
        val a=runCatching { legacy.select(index,"label") }; val b=runCatching { selector.select(index,"label") }
        assertEquals(a.exceptionOrNull()?.javaClass,b.exceptionOrNull()?.javaClass)
        assertSame(a.getOrNull(),b.getOrNull())
        assertEquals(old.trace,now.trace); assertEquals(old.silent,now.silent); assertEquals(old.accepted,now.accepted)
        if (b.getOrNull()!=null) now.accepted.add(b.getOrNull()!!.id)
        return now
    }
    @Test fun validUrlReturnsOriginalObjectWithoutMutation() {
        val record=entry(url=" http://portal ")
        val p=compare(listOf(record)); assertEquals(listOf("target"),p.accepted)
        assertEquals(" http://portal ",record.url); assertTrue(p.silent)
    }
    @Test fun macOnlyIsStillEligible() { assertEquals(listOf("target"),compare(listOf(entry(mac=" 00:11 "))).accepted) }
    @Test fun fileOnlyIsStillEligible() { assertEquals(listOf("target"),compare(listOf(entry(file=" /saved/list "))).accepted) }
    @Test fun negativeIndexShortCircuitsBeforeListRead() { assertEquals(listOf("busy"),compare(listOf(entry()),index=-1).trace) }
    @Test fun outOfRangeOrEmptyListDoesNotSetSilent() {
        assertFalse(compare(emptyList()).silent); assertFalse(compare(listOf(entry()),index=1).silent)
    }
    @Test fun busyShortCircuitsEvenForValidTarget() {
        assertEquals(listOf("busy"),compare(listOf(entry(url="u")),busy=true).trace)
    }
    @Test fun emptyTargetRetriesNextWithSameLabel() {
        val p=compare(listOf(entry("empty"),entry("next",url="u")))
        assertEquals(listOf("next"),p.accepted); assertTrue(p.trace.contains("retry:1:label"))
    }
    @Test fun whitespaceOnlyAddressesAreSkippedInOrder() {
        val p=compare(listOf(entry("a",url=" ",mac="\t",file="\n"),entry("b"),entry("c",url="u")))
        assertEquals(listOf("c"),p.accepted); assertTrue(p.trace.contains("retry:2:label"))
    }
    @Test fun allEmptyTargetsKeepSilentAndNotifyAtEnd() {
        val p=compare(listOf(entry("a"),entry("b")))
        assertTrue(p.silent); assertEquals(1,p.trace.count { it=="exhausted" }); assertTrue(p.accepted.isEmpty())
    }
    @Test fun activeTargetStopsRatherThanTryingNext() {
        val p=compare(listOf(entry("active",url="u"),entry("next",url="u")))
        assertTrue(p.silent); assertTrue(p.accepted.isEmpty()); assertFalse(p.trace.any { it.startsWith("retry:") })
    }
    @Test fun exhaustedUiFailurePropagatesToOriginalCallerCatch() { compare(listOf(entry()),failure="exhausted") }
    @Test fun retryFailurePropagatesWithoutResettingSilent() {
        assertTrue(compare(listOf(entry(),entry("next",url="u")),failure="retry:1:label").silent)
    }
}
