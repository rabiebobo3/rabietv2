package com.rabie.tv2

import com.rabie.tv2.domain.sources.StalkerReconnectTopUp;
import org.junit.Assert.*;
import org.junit.Test;

class StalkerReconnectTopUpTest {
    private class Fake(val inline: Boolean, val queued: Boolean, val fail: String?) : StalkerReconnectTopUp.Port {
        val trace= arrayListOf<String>()
        val callbacks=linkedMapOf<String,()->Unit>()
        val tasks=arrayListOf<()->Unit>()
        fun event(name:String) { trace.add(name); if (fail==name) throw IllegalStateException(name) }
        override fun clearLinks() = event("clear")
        override fun movies(done:()->Unit) { event("movies"); if (inline) done() else callbacks["movies"]=done }
        override fun series(done:()->Unit) { event("series"); if (inline) done() else callbacks["series"]=done }
        override fun ui(action:()->Unit) { event("ui"); if (queued) tasks.add(action) else action() }
        override fun refreshGroupsIfEmpty() = event("refresh")
        override fun save() = event("save")
    }
    private fun compare(inline:Boolean=false,queued:Boolean=false,fail:String?=null,reverse:Boolean=false):Fake {
        val old=Fake(inline,queued,fail); val current=Fake(inline,queued,fail)
        fun same() {
            assertEquals(old.trace,current.trace)
            assertEquals(old.callbacks.keys,current.callbacks.keys)
            assertEquals(old.tasks.size,current.tasks.size)
        }
        val a=runCatching { LegacyStalkerReconnectTopUp(old).finish() }
        val b=runCatching { StalkerReconnectTopUp(current).finish() }
        assertEquals(a.exceptionOrNull()?.javaClass,b.exceptionOrNull()?.javaClass); same()
        for (name in (if (reverse) old.callbacks.keys.reversed() else old.callbacks.keys.toList())) {
            val x=runCatching { old.callbacks[name]!!() }; val y=runCatching { current.callbacks[name]!!() }
            assertEquals(x.exceptionOrNull()?.javaClass,y.exceptionOrNull()?.javaClass); same()
        }
        while (old.tasks.isNotEmpty()) {
            old.tasks.removeAt(0)(); current.tasks.removeAt(0)(); same()
        }
        return current
    }
    @Test fun requestOrderIsMoviesThenSeriesWithoutWaiting() {
        val p=compare(); assertEquals(listOf("clear","movies","series"),p.trace.take(3))
        assertEquals(2,p.trace.count { it=="save" })
    }
    @Test fun reverseCallbackOrderStillRefreshesBoth() { assertEquals(2,compare(reverse=true).trace.count { it=="refresh" }) }
    @Test fun queuedUiRetainsIndependentCallbacks() { compare(queued=true) }
    @Test fun inlineCallbacksRetainSynchronousOrder() { compare(inline=true) }
    @Test fun inlineWithQueuedUiPreservesDispatch() { compare(inline=true,queued=true) }
    @Test fun clearFailureStopsAllRequests() { assertEquals(listOf("clear"),compare(fail="clear").trace) }
    @Test fun moviesLaunchFailurePreventsSeriesLaunch() { assertEquals(listOf("clear","movies"),compare(fail="movies").trace) }
    @Test fun seriesLaunchFailureLeavesMovieCallbackEligible() { assertTrue(compare(fail="series").trace.contains("save")) }
    @Test fun refreshFailureSkipsSaveInsideSameCatch() { assertFalse(compare(fail="refresh").trace.contains("save")) }
    @Test fun saveFailureDoesNotDisableOtherCallback() { assertEquals(2,compare(fail="save").trace.count { it=="save" }) }
    @Test fun asyncDispatchFailurePropagatesOutsideLaunchCatch() { compare(fail="ui") }
    @Test fun inlineDispatchFailureStopsSecondLaunchAsBefore() { assertFalse(compare(inline=true,fail="ui").trace.contains("series")) }
}
