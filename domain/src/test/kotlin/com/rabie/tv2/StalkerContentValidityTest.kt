package com.rabie.tv2

import com.rabie.tv2.domain.sources.StalkerContentCoordinator;
import org.junit.Assert.*;
import org.junit.Test;

class StalkerContentValidityTest {
    private class Fake(override var silent: Boolean, val items: Int, val groups: Int,
                       val fail: String?, val queuedUi: Boolean) : StalkerContentCoordinator.Port {
        var valid = true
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
    private fun fixture(silent: Boolean=false, queued: Boolean=false): Fake =
        Fake(silent,2,3,null,queued)
    private fun start(p: Fake) { StalkerContentCoordinator(p) { p.valid }.load("base") }
    private fun finish(p: Fake, name: String) { p.requests.remove(name)!!() }
    private fun assertIgnored(p: Fake, action: () -> Unit) {
        val before=p.trace.toList(); val count=p.pendingCount; val loaded=p.loaded
        p.valid=false; action()
        assertEquals(before,p.trace); assertEquals(count,p.pendingCount); assertEquals(loaded,p.loaded)
    }
    @Test fun invalidStartHasNoEffects() {
        val p=fixture(); p.valid=false; start(p); assertTrue(p.trace.isEmpty())
    }
    @Test fun staleGenresCannotLaunchForegroundLive() {
        val p=fixture(); start(p); assertIgnored(p) { finish(p,"genres") }
        assertFalse(p.requests.containsKey("live"))
    }
    @Test fun staleLiveCannotSaveDecrementOrLaunchMovies() {
        val p=fixture(); start(p); finish(p,"genres"); assertIgnored(p) { finish(p,"live") }
        assertFalse(p.requests.containsKey("movies"))
    }
    @Test fun staleMovieCannotSaveDecrementOrLaunchSeries() {
        val p=fixture(); start(p); finish(p,"genres"); finish(p,"live")
        assertIgnored(p) { finish(p,"movies") }; assertFalse(p.requests.containsKey("series"))
    }
    @Test fun staleSeriesCannotMarkLoadedOrChangeMode() {
        val p=fixture(); start(p); finish(p,"genres"); finish(p,"live"); finish(p,"movies")
        assertIgnored(p) { finish(p,"series") }
    }
    @Test fun queuedForegroundUiChecksValidityAtExecution() {
        val p=fixture(queued=true); start(p); finish(p,"genres"); finish(p,"live")
        assertTrue(p.tasks.isNotEmpty()); assertIgnored(p) { while(p.tasks.isNotEmpty()) p.tasks.removeAt(0)() }
    }
    @Test fun staleSilentLiveCannotQueueUiOrDelayedTopUp() {
        val p=fixture(silent=true); start(p); finish(p,"genres")
        assertIgnored(p) { finish(p,"live") }; assertTrue(p.tasks.isEmpty())
    }
    @Test fun delayedSilentTopUpCannotStartMoviesAfterRevocation() {
        val p=fixture(silent=true); start(p); finish(p,"genres"); finish(p,"live")
        assertEquals(1,p.tasks.size); assertIgnored(p) { p.tasks.removeAt(0)() }
        assertFalse(p.requests.containsKey("movies"))
    }
    @Test fun postedSilentMovieCompletionCannotSaveOrStartSeries() {
        val p=fixture(silent=true); start(p); finish(p,"genres"); finish(p,"live")
        p.tasks.removeAt(0)(); finish(p,"movies")
        assertEquals(1,p.tasks.size); assertIgnored(p) { p.tasks.removeAt(0)() }
        assertFalse(p.requests.containsKey("series"))
    }
    @Test fun currentExplicitValidityPreservesForegroundCompletion() {
        val p=fixture(); start(p); finish(p,"genres"); finish(p,"live"); finish(p,"movies"); finish(p,"series")
        assertEquals(0,p.pendingCount); assertTrue(p.loaded)
        assertEquals(listOf("stage:0","stage:1","stage:2"),p.trace.filter {it.startsWith("stage:")})
    }
}
