package com.rabie.tv2

import com.rabie.tv2.domain.sources.StalkerContentCoordinator;
import org.junit.Assert.*;
import org.junit.Test;
class StalkerContentCoordinatorTest {
    private class Fake(override var silent: Boolean, val items: Int, val groups: Int,
                       val fail: String?, val queuedUi: Boolean) : StalkerContentCoordinator.Port {
        val trace = arrayListOf<String>()
        val requests = linkedMapOf<String, () -> Unit>()
        val tasks = arrayListOf<() -> Unit>()
        override var loaded = false
            set(value) { trace.add("loaded:$value"); field=value }
        var pendingCount = 0
        fun event(name: String) { trace.add(name); if (name==fail) throw IllegalStateException(name) }
        override fun setPending(count: Int) { pendingCount=count; event("pendingCount:$count") }
        override fun decrementPending(): Int { pendingCount--; event("decrement:$pendingCount"); return pendingCount }
        private fun request(name: String, base: String, done: () -> Unit) { event("$name:$base"); requests[name]=done }
        override fun genres(base: String, done: () -> Unit) = request("genres",base,done)
        override fun live(base: String, done: () -> Unit) = request("live",base,done)
        override fun movies(base: String, done: () -> Unit) = request("movies",base,done)
        override fun series(base: String, done: () -> Unit) = request("series",base,done)
        override fun ui(action: () -> Unit) { event("ui"); if (queuedUi) tasks.add(action) else action() }
        override fun post(action: () -> Unit) { event("post"); tasks.add(action) }
        override fun later(delay: Long, action: () -> Unit) { event("later:$delay"); tasks.add(action) }
        override fun hideLoading() = event("hide")
        override fun save() = event("save")
        override fun setMode() = event("mode")
        override fun cleanNames() = event("clean")
        override fun totalGroups(): Int { event("groups"); return groups }
        override fun liveItems(): Int { event("items"); return items }
        override fun stage(index: Int) = event("stage:$index")
        override fun emptyNotice() = event("empty")
        override fun failover() = event("failover")
    }
    private fun compare(silent: Boolean=false, items: Int=2, groups: Int=3, fail: String?=null,
                        queued: Boolean=false, initiallyLoaded: Boolean=false): Fake {
        val old=Fake(silent,items,groups,fail,queued); val current=Fake(silent,items,groups,fail,queued)
        if (initiallyLoaded) { old.loaded=true; current.loaded=true }
        fun same() {
            assertEquals(old.trace,current.trace); assertEquals(old.pendingCount,current.pendingCount)
            assertEquals(old.loaded,current.loaded); assertEquals(old.requests.keys,current.requests.keys)
            assertEquals(old.tasks.size,current.tasks.size)
        }
        LegacyStalkerContentFlow(old).load("base")
        StalkerContentCoordinator(current).load("base"); same()
        // Compare state after every request callback and dispatch step, not only final result.
        repeat(30) {
            if (old.requests.isNotEmpty()) {
                val key=old.requests.keys.first()
                val a=old.requests.remove(key)!!; val b=current.requests.remove(key)!!
                a(); b(); same()
            } else if (old.tasks.isNotEmpty()) {
                old.tasks.removeAt(0)(); current.tasks.removeAt(0)(); same()
            }
        }
        assertTrue(current.requests.isEmpty()); assertTrue(current.tasks.isEmpty())
        return current
    }
    @Test fun foregroundStageCallbacksAreOneShotAcrossTheWholePipeline() {
        val p = Fake(false, 2, 3, null, false)
        StalkerContentCoordinator(p).load("base")
        val genres = p.requests.remove("genres")!!
        genres(); genres()
        assertEquals(setOf("live"), p.requests.keys)
        val live = p.requests.remove("live")!!
        live(); live()
        assertEquals(setOf("movies"), p.requests.keys)
        assertEquals(2, p.pendingCount)
        val movies = p.requests.remove("movies")!!
        movies(); movies()
        assertEquals(setOf("series"), p.requests.keys)
        assertEquals(1, p.pendingCount)
        val series = p.requests.remove("series")!!
        series(); series()
        assertEquals(0, p.pendingCount)
        assertEquals(3, p.trace.count { it.startsWith("decrement:") })
        assertEquals(listOf("stage:0", "stage:1", "stage:2"), p.trace.filter { it.startsWith("stage:") })
        assertTrue(p.trace.lastIndexOf("hide") > p.trace.indexOf("stage:2"))
    }

    @Test fun silentStageCallbacksAreOneShotIncludingDelayedTopUp() {
        val p = Fake(true, 2, 3, null, false)
        StalkerContentCoordinator(p).load("base")
        val genres = p.requests.remove("genres")!!
        genres(); genres()
        val live = p.requests.remove("live")!!
        live(); live()
        assertEquals(1, p.trace.count { it.startsWith("decrement:") })
        assertEquals(1, p.tasks.count { true })
        val delayed = p.tasks.removeAt(0)
        delayed()
        val movies = p.requests.remove("movies")!!
        movies(); movies()
        assertEquals(1, p.tasks.size)
        p.tasks.removeAt(0).invoke()
        val series = p.requests.remove("series")!!
        series(); series()
        assertTrue(p.requests.isEmpty())
        assertEquals(4, p.trace.count { it == "save" })
    }

    @Test fun foregroundShowsLiveEarlyAndFinishesAllStages() {
        val p=compare(); assertEquals(0,p.pendingCount); assertTrue(p.loaded)
        assertTrue(p.trace.indexOf("mode")<p.trace.indexOf("movies:base"))
        assertEquals(listOf("stage:0","stage:1","stage:2"),p.trace.filter { it.startsWith("stage:") })
    }
    @Test fun emptyCatalogueTriggersNoticeAndFailover() {
        val p=compare(items=0,groups=0); assertTrue(p.trace.contains("empty")); assertTrue(p.trace.contains("failover")); assertFalse(p.loaded)
    }
    @Test fun categoriesWithoutLiveFinishNormally() { assertTrue(compare(items=0,groups=2).loaded) }
    @Test fun loadedSessionSkipsEarlyModeTransition() {
        val p=compare(initiallyLoaded=true); assertEquals(1,p.trace.count { it=="mode" })
    }
    @Test fun silentFlowRetainsDelayedTopUpAndPost() {
        val p=compare(silent=true); assertTrue(p.trace.contains("later:1500")); assertTrue(p.trace.contains("post"))
        assertFalse(p.trace.contains("clean")); assertEquals(0,p.pendingCount)
    }
    @Test fun queuedForegroundUiRetainsOrdering() { compare(queued=true) }
    @Test fun queuedSilentUiRetainsOrdering() { compare(silent=true,queued=true) }
    @Test fun cacheFailureKeepsOriginalPartialCompletionSemantics() {
        val p=compare(fail="save"); assertFalse(p.trace.contains("failover"))
    }
    @Test fun silentCacheFailureDoesNotBlockLoadedState() { assertTrue(compare(silent=true,fail="save").loaded) }
    @Test fun stageFailureDoesNotBlockCounterProgress() { assertEquals(0,compare(fail="stage:1").pendingCount) }
    @Test fun liveCountFailureStillLoadsOtherCategories() { assertTrue(compare(fail="items").trace.contains("series:base")) }
    @Test fun cleanFailureRetainsLegacyLoadedStateAtEarlyLiveSuccess() {
        val p=compare(fail="clean"); assertTrue(p.loaded); assertEquals(1,p.trace.count { it=="mode" })
    }
}
