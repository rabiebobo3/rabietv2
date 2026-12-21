package com.rabie.tv2

import com.rabie.tv2.domain.catalogue.CataloguePageCoordinator;
import com.rabie.tv2.domain.catalogue.CataloguePagePort;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.data.sources.*
import com.rabie.tv2.domain.catalogue.CataloguePageState
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.sources.stalker.StalkerPagingPolicy191.MAX_PAGES as ST_MAX_PAGES
import com.rabie.tv2.features.sources.stalker.StalkerPagingPolicy191.WINDOW as ST_WINDOW
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.presentation.home.*
import com.rabie.tv2.features.sources.stalker.loadStalkerMoviesPage
import com.rabie.tv2.features.sources.stalker.loadStalkerSeriesPage
import com.rabie.tv2.data.sources.stalker.*
import com.rabie.tv2.data.repositories.*

class CataloguePageCoordinatorTest {
    @Test fun actualActivityPageAccessorsPreserveDefaultsAndIndependentStorage() {
        val old=FrozenPageFields191();val now=GroupedPageFields191()
        assertEquals(old.snapshot(),now.snapshot())
        now.stPageNextM=4;now.stInFlightM=3;now.stDoneM=true;now.stFinM=true
        old.stPageNextM=4;old.stInFlightM=3;old.stDoneM=true;old.stFinM=true
        assertEquals(old.snapshot(),now.snapshot())
        assertEquals(listOf(4,3,true,true),listOf(now.stalkerMoviePageState.nextPage,
            now.stalkerMoviePageState.inFlight,now.stalkerMoviePageState.done,now.stalkerMoviePageState.finished))
        assertEquals(listOf(0,0,false,false),listOf(now.stalkerSeriesPageState.nextPage,
            now.stalkerSeriesPageState.inFlight,now.stalkerSeriesPageState.done,now.stalkerSeriesPageState.finished))
        now.stalkerSeriesPageState.nextPage=9;now.stalkerSeriesPageState.inFlight=-1
        now.stalkerSeriesPageState.done=true;now.stalkerSeriesPageState.finished=true
        old.stPageNextS=9;old.stInFlightS=-1;old.stDoneS=true;old.stFinS=true
        assertEquals(old.snapshot(),now.snapshot())
    }
    @Test fun stablePageHoldersObserveRefreshWhileCallbacksArePending() {
        val old=FrozenPageFields191();val now=GroupedPageFields191()
        val movies=now.stalkerMoviePageState;val series=now.stalkerSeriesPageState
        val beforeCallback={old.stDoneM=true;old.stInFlightM--;old.stDoneS=true;old.stInFlightS--}
        val callback={now.stDoneM=true;now.stInFlightM--;now.stDoneS=true;now.stInFlightS--}
        // Preserve191 reset assignment order and do not replace state instances on refresh.
        old.stPageNextM=1;old.stInFlightM=7;old.stDoneM=false;old.stFinM=false
        old.stPageNextS=1;old.stInFlightS=8;old.stDoneS=false;old.stFinS=false
        now.stPageNextM=1;now.stInFlightM=7;now.stDoneM=false;now.stFinM=false
        now.stPageNextS=1;now.stInFlightS=8;now.stDoneS=false;now.stFinS=false
        beforeCallback();callback()
        assertEquals(old.snapshot(),now.snapshot())
        assertSame(movies,now.stalkerMoviePageState);assertSame(series,now.stalkerSeriesPageState)
        assertEquals(6,movies.inFlight);assertEquals(7,series.inFlight)
        val other=GroupedPageFields191()
        assertNotSame(movies,other.stalkerMoviePageState)
        assertEquals(listOf(0,0,false,false,0,0,false,false),other.snapshot())
    }

    @Test fun directPageStateReadsCurrentFieldsWithoutCompatibilityAccessors() {
        val old=FrozenPageFields191();val now=DirectPageState191()
        assertEquals(listOf(0,0,false,false),listOf(now.stalkerMoviePageState.nextPage,
            now.stalkerMoviePageState.inFlight,now.stalkerMoviePageState.done,now.stalkerMoviePageState.finished))
        val movie=now.stalkerMoviePageState;val series=now.stalkerSeriesPageState
        val callback={now.stalkerMoviePageState.done=true;now.stalkerMoviePageState.inFlight--}
        old.stPageNextM=1;old.stInFlightM=4;old.stDoneM=false;old.stFinM=false
        now.stalkerMoviePageState.nextPage=1;now.stalkerMoviePageState.inFlight=4
        now.stalkerMoviePageState.done=false;now.stalkerMoviePageState.finished=false
        old.stPageNextS=1;old.stInFlightS=2;old.stDoneS=false;old.stFinS=false
        now.stalkerSeriesPageState.nextPage=1;now.stalkerSeriesPageState.inFlight=2
        now.stalkerSeriesPageState.done=false;now.stalkerSeriesPageState.finished=false
        old.stDoneM=true;old.stInFlightM--;callback()
        assertEquals(old.snapshot(),listOf(movie.nextPage,movie.inFlight,movie.done,movie.finished,
            series.nextPage,series.inFlight,series.done,series.finished))
        assertSame(movie,now.stalkerMoviePageState);assertSame(series,now.stalkerSeriesPageState)
        assertNotSame(movie,DirectPageState191().stalkerMoviePageState)
    }

    @Test fun pageStateTransitionsMatchFrozen191AssignmentsAcrossCounterValues() {
        for(next in listOf(-1,0,1,40,41)) for(flight in listOf(-2,-1,0,1,3,7))
            for(done in listOf(false,true)) for(finished in listOf(false,true)) for(stop in listOf(false,true)) {
                val old=FrozenPageFields191().apply {stPageNextM=next;stInFlightM=flight;stDoneM=done;stFinM=finished}
                val now=com.rabie.tv2.domain.catalogue.CataloguePageState().apply {
                    nextPage=next;inFlight=flight;this.done=done;this.finished=finished
                }
                if(stop) old.stDoneM=true
                old.stInFlightM--
                now.complete191(stop)
                assertEquals(listOf(old.stPageNextM,old.stInFlightM,old.stDoneM,old.stFinM),
                    listOf(now.nextPage,now.inFlight,now.done,now.finished))
                old.stPageNextM=1;old.stInFlightM=0;old.stDoneM=false;old.stFinM=false
                now.reset191()
                assertEquals(listOf(old.stPageNextM,old.stInFlightM,old.stDoneM,old.stFinM),
                    listOf(now.nextPage,now.inFlight,now.done,now.finished))
            }
    }
    @Test fun pageStateTransitionKeepsSameHolderAndPendingResponseAfterReset() {
        val screen=DirectPageState191();val movies=screen.stalkerMoviePageState;val series=screen.stalkerSeriesPageState
        movies.nextPage=8;movies.inFlight=3;movies.done=true;movies.finished=true
        series.nextPage=12;series.inFlight=2;series.done=true;series.finished=true
        val response={screen.stalkerMoviePageState.complete191(false)}
        movies.reset191();response()
        assertSame(movies,screen.stalkerMoviePageState)
        assertEquals(listOf(1,-1,false,false),listOf(movies.nextPage,movies.inFlight,movies.done,movies.finished))
        assertEquals(listOf(12,2,true,true),listOf(series.nextPage,series.inFlight,series.done,series.finished))
        movies.complete191(true);movies.complete191(false)
        assertEquals(-3,movies.inFlight);assertTrue(movies.done)
    }

    @Test fun coordinatorUsesDirectStateAcrossLegacyPolicyMatrix() {
        for(done in listOf(false,true)) for(finished in listOf(false,true))
            for(flight in -1..4) for(next in listOf(0,1,39,40,41)) {
                val old=Port().apply {this.done=done;this.finished=finished;inFlight=flight;nextPage=next}
                val now=com.rabie.tv2.domain.catalogue.CataloguePageState().apply {
                    this.done=done;this.finished=finished;inFlight=flight;nextPage=next
                }
                val pages=mutableListOf<Int>();var completions=0
                legacy(old,3,40)
                CataloguePageCoordinator(now,3,40,{pages.add(it)},{completions++}).pump()
                assertEquals(old.snapshot(),listOf(now.done,now.inFlight,now.nextPage,now.finished,pages.toList(),completions))
            }
    }
    @Test fun directStateCoordinatorPreservesMutationBeforeDispatchAndNotifyExceptions() {
        val state=com.rabie.tv2.domain.catalogue.CataloguePageState().apply {reset191()}
        val events=mutableListOf<String>()
        val coordinator=CataloguePageCoordinator(state,3,40,
            { page -> events.add("$page:${state.inFlight}:${state.nextPage}");throw IllegalStateException("dispatch") },
            {events.add("finished:${state.finished}");throw IllegalStateException("notify")})
        assertTrue(runCatching {coordinator.pump()}.exceptionOrNull() is IllegalStateException)
        assertEquals(listOf("1:1:2"),events)
        state.done=true;state.inFlight=0
        assertTrue(runCatching {coordinator.finishIfReady()}.exceptionOrNull() is IllegalStateException)
        coordinator.finishIfReady()
        assertEquals(listOf("1:1:2","finished:true"),events)
        assertTrue(state.finished)
    }

    private class Port : CataloguePagePort {
        override var done = false
        override var inFlight = 0
        override var nextPage = 1
        override var finished = false
        val pages = arrayListOf<Int>()
        var completions = 0
        fun load(page: Int) { pages.add(page) }
        fun onFinished() { completions++ }
        fun snapshot() = listOf(done, inFlight, nextPage, finished, pages.toList(), completions)
    }
    private fun testCoordinator(port: Port, window: Int, maxPages: Int) =
        CataloguePageCoordinator(port, window, maxPages, port::load, port::onFinished)
    /** Exact old pump/finish policy, with only field access names adapted. */
    private fun legacy(port: Port, window: Int, maxPages: Int) {
        fun finish() {
            if (!port.done || port.inFlight != 0 || port.finished) return
            port.finished = true; port.onFinished()
        }
        if (port.done) { finish(); return }
        var launched = false
        while (port.inFlight < window && port.nextPage <= maxPages) {
            port.inFlight++; port.load(port.nextPage++); launched = true
        }
        if (!launched) port.done = true
        finish()
    }
    @Test fun policyMatchesLegacyAcrossStateCombinations() {
        for (done in listOf(false, true)) for (finished in listOf(false, true))
            for (inFlight in 0..4) for (next in 1..5) for (window in 1..3) for (max in 1..4) {
                fun state() = Port().also { it.done = done; it.finished = finished; it.inFlight = inFlight; it.nextPage = next }
                val before = state(); val after = state()
                legacy(before, window, max); testCoordinator(after, window, max).pump()
                assertEquals(before.snapshot(), after.snapshot())
            }
    }
    @Test fun dispatchesOnlyAvailableWindow() {
        val p = Port(); testCoordinator(p, 3, 100).pump()
        assertEquals(listOf(1, 2, 3), p.pages); assertEquals(3, p.inFlight); assertEquals(4, p.nextPage)
    }
    @Test fun completionWaitsForOutstandingRequests() {
        val p = Port().apply { done = true; inFlight = 2 }
        val coordinator = testCoordinator(p, 3, 100)
        coordinator.finishIfReady(); assertEquals(0, p.completions)
        p.inFlight = 0; coordinator.finishIfReady(); assertEquals(1, p.completions)
    }
    @Test fun repeatedFinalizationDoesNotNotifyTwice() {
        val p = Port().apply { done = true }; val coordinator = testCoordinator(p, 2, 10)
        repeat(20) { coordinator.finishIfReady() }; assertEquals(1, p.completions)
    }
    @Test fun noPagesLeftFinishesEmptyRequest() {
        val p = Port().apply { nextPage = 11 }; testCoordinator(p, 2, 10).pump()
        assertTrue(p.done); assertTrue(p.finished); assertTrue(p.pages.isEmpty())
    }
    @Test fun doneStateNeverDispatchesMorePages() {
        val p = Port().apply { done = true }; testCoordinator(p, 2, 10).pump()
        assertTrue(p.pages.isEmpty()); assertEquals(1, p.completions)
    }
    @Test fun movieAndSeriesStateRemainIndependent() {
        val movies = Port(); val series = Port()
        testCoordinator(movies, 2, 10).pump()
        assertEquals(1, series.nextPage); assertEquals(0, series.inFlight)
    }

    @Test fun actual191AdapterMatchesFrozenPumpsForBothKinds() {
        for (movies in listOf(true, false)) for (done in listOf(false, true))
            for (finished in listOf(false, true)) for (flight in -1..4)
                for (next in listOf(0, 1, 39, 40, 41, 42)) {
                    fun screen() = PageScreen191().apply {
                        if (movies) { stDoneM=done; stFinM=finished; stInFlightM=flight; stPageNextM=next }
                        else { stDoneS=done; stFinS=finished; stInFlightS=flight; stPageNextS=next }
                    }
                    val before=screen(); val after=screen()
                    repeat(2) {
                        if (movies) { before.frozenPumpMovies191("id", "اسم"); after.pumpStalkerMovies("id", "اسم") }
                        else { before.frozenPumpSeries191("id", "اسم"); after.pumpStalkerSeries("id", "اسم") }
                        assertEquals(before.snapshot(), after.snapshot())
                    }
                    before.flushUi(); after.flushUi()
                    assertEquals(before.snapshot(), after.snapshot())
                }
    }
    @Test fun actual191AdapterSharesOutstandingCountersAndFinishesOnce() {
        val before=PageScreen191();val after=PageScreen191()
        before.frozenPumpMovies191("m", "Movie"); after.pumpStalkerMovies("m", "Movie")
        before.frozenPumpSeries191("s", "Series"); after.pumpStalkerSeries("s", "Series")
        assertEquals(before.snapshot(),after.snapshot())
        // Simulate callbacks updating the same counters, not a detached coordinator copy.
        repeat(3) {
            before.stDoneM=true;after.stDoneM=true
            before.stInFlightM--;after.stInFlightM--
            before.frozenPumpMovies191("m", "Movie");after.pumpStalkerMovies("m", "Movie")
            assertEquals(before.snapshot(),after.snapshot())
        }
        assertFalse(after.stFinS)
        repeat(3) {
            before.stDoneS=true;after.stDoneS=true
            before.stInFlightS--;after.stInFlightS--
            before.frozenPumpSeries191("s", "Series");after.pumpStalkerSeries("s", "Series")
            assertEquals(before.snapshot(),after.snapshot())
        }
        repeat(3) {
            before.frozenFinishMovies191("m", "Movie");after.maybeFinishStalkerMovies("m", "Movie")
            before.frozenFinishSeries191("s", "Series");after.maybeFinishStalkerSeries("s", "Series")
        }
        before.flushUi();after.flushUi()
        assertEquals(before.snapshot(),after.snapshot())
        assertEquals(2, after.events.count { it=="render:root" })
    }
}

/** Test-only screen ports. The adapter and old191 functions below are copied mechanically;
 * source-scope verification checks that the tested adapter equals the production adapter. */
internal class PageScreen191 {
// Stable per-Activity holders: pending191 callbacks must observe resets on the SAME objects.
internal val stalkerMoviePageState = com.rabie.tv2.domain.catalogue.CataloguePageState()
internal val stalkerSeriesPageState = com.rabie.tv2.domain.catalogue.CataloguePageState()
internal var stPageNextM: Int
    get() = stalkerMoviePageState.nextPage
    set(value) { stalkerMoviePageState.nextPage = value }
internal var stInFlightM: Int
    get() = stalkerMoviePageState.inFlight
    set(value) { stalkerMoviePageState.inFlight = value }
internal var stDoneM: Boolean
    get() = stalkerMoviePageState.done
    set(value) { stalkerMoviePageState.done = value }
internal var stFinM: Boolean
    get() = stalkerMoviePageState.finished
    set(value) { stalkerMoviePageState.finished = value }
internal var stPageNextS: Int
    get() = stalkerSeriesPageState.nextPage
    set(value) { stalkerSeriesPageState.nextPage = value }
internal var stInFlightS: Int
    get() = stalkerSeriesPageState.inFlight
    set(value) { stalkerSeriesPageState.inFlight = value }
internal var stDoneS: Boolean
    get() = stalkerSeriesPageState.done
    set(value) { stalkerSeriesPageState.done = value }
internal var stFinS: Boolean
    get() = stalkerSeriesPageState.finished
    set(value) { stalkerSeriesPageState.finished = value }
    init { stPageNextM=1;stPageNextS=1 } // Existing test fixture start values, not production defaults.
    val events=mutableListOf<String>()
    private val ui=mutableListOf<Runnable>()
    fun runOnUiThread(work:Runnable) { ui.add(work) }
    fun showLoading(visible:Boolean) { events.add("loading:$visible") }
    fun renderGallery(parent:String) { events.add("render:$parent") }
    fun loadStalkerMoviesPage(id:String,name:String,page:Int) { events.add("movie:$id:$name:$page:$stInFlightM:$stPageNextM") }
    fun loadStalkerSeriesPage(id:String,name:String,page:Int) { events.add("series:$id:$name:$page:$stInFlightS:$stPageNextS") }
    fun snapshot()=listOf(stDoneM,stDoneS,stFinM,stFinS,stInFlightM,stInFlightS,stPageNextM,stPageNextS,events.toList(),ui.size)
    fun flushUi() {val work=ui.toList();ui.clear();work.forEach { it.run() }}
}
internal fun PageScreen191.pumpStalkerMovies(categoryId: String, categoryName: String) =
    legacyCategoryPages191(true, categoryId, categoryName).pump()

internal fun PageScreen191.maybeFinishStalkerMovies(categoryId: String, categoryName: String) =
    legacyCategoryPages191(true, categoryId, categoryName).finishIfReady()

internal fun PageScreen191.pumpStalkerSeries(categoryId: String, categoryName: String) =
    legacyCategoryPages191(false, categoryId, categoryName).pump()

internal fun PageScreen191.maybeFinishStalkerSeries(categoryId: String, categoryName: String) =
    legacyCategoryPages191(false, categoryId, categoryName).finishIfReady()

private fun PageScreen191.legacyCategoryPages191(
    movies: Boolean, categoryId: String, categoryName: String
): com.rabie.tv2.domain.catalogue.CataloguePageCoordinator {
    val state = if (movies) stalkerMoviePageState else stalkerSeriesPageState
    return com.rabie.tv2.domain.catalogue.CataloguePageCoordinator(
        state, ST_WINDOW, ST_MAX_PAGES,
        load = { page ->
            if (movies) loadStalkerMoviesPage(categoryId, categoryName, page)
            else loadStalkerSeriesPage(categoryId, categoryName, page)
        },
        onFinished = {
            runOnUiThread { showLoading(false); renderGallery("root") }
        }
    )
}

internal fun PageScreen191.frozenPumpMovies191(categoryId: String, categoryName: String) { if (stDoneM) { frozenFinishMovies191(categoryId, categoryName); return; }; var launched: Boolean = false; while (stInFlightM < ST_WINDOW && stPageNextM <= ST_MAX_PAGES) { stInFlightM++; loadStalkerMoviesPage(categoryId, categoryName, stPageNextM++); launched = true; }; if (!launched) stDoneM = true; frozenFinishMovies191(categoryId, categoryName); }

internal fun PageScreen191.frozenFinishMovies191(categoryId: String, categoryName: String) { if (!stDoneM || stInFlightM != 0 || stFinM) return; stFinM = true; runOnUiThread({ ->  showLoading(false); renderGallery(      "root"      ); }); }

internal fun PageScreen191.frozenPumpSeries191(categoryId: String, categoryName: String) { if (stDoneS) { frozenFinishSeries191(categoryId, categoryName); return; }; var launched: Boolean = false; while (stInFlightS < ST_WINDOW && stPageNextS <= ST_MAX_PAGES) { stInFlightS++; loadStalkerSeriesPage(categoryId, categoryName, stPageNextS++); launched = true; }; if (!launched) stDoneS = true; frozenFinishSeries191(categoryId, categoryName); }

internal fun PageScreen191.frozenFinishSeries191(categoryId: String, categoryName: String) { if (!stDoneS || stInFlightS != 0 || stFinS) return; stFinS = true; runOnUiThread({ ->  showLoading(false); renderGallery(      "root"      ); }); }

internal class FrozenPageFields191 {
internal var stPageNextM = 0
 internal var stInFlightM = 0
 internal var stDoneM = false
 internal var stFinM = false
internal var stPageNextS = 0
 internal var stInFlightS = 0
 internal var stDoneS = false
 internal var stFinS = false

    fun snapshot():List<Any> = listOf(stPageNextM,stInFlightM,stDoneM,stFinM,stPageNextS,stInFlightS,stDoneS,stFinS)
}

internal class GroupedPageFields191 {
// Stable per-Activity holders: pending191 callbacks must observe resets on the SAME objects.
internal val stalkerMoviePageState = com.rabie.tv2.domain.catalogue.CataloguePageState()
internal val stalkerSeriesPageState = com.rabie.tv2.domain.catalogue.CataloguePageState()
internal var stPageNextM: Int
    get() = stalkerMoviePageState.nextPage
    set(value) { stalkerMoviePageState.nextPage = value }
internal var stInFlightM: Int
    get() = stalkerMoviePageState.inFlight
    set(value) { stalkerMoviePageState.inFlight = value }
internal var stDoneM: Boolean
    get() = stalkerMoviePageState.done
    set(value) { stalkerMoviePageState.done = value }
internal var stFinM: Boolean
    get() = stalkerMoviePageState.finished
    set(value) { stalkerMoviePageState.finished = value }
internal var stPageNextS: Int
    get() = stalkerSeriesPageState.nextPage
    set(value) { stalkerSeriesPageState.nextPage = value }
internal var stInFlightS: Int
    get() = stalkerSeriesPageState.inFlight
    set(value) { stalkerSeriesPageState.inFlight = value }
internal var stDoneS: Boolean
    get() = stalkerSeriesPageState.done
    set(value) { stalkerSeriesPageState.done = value }
internal var stFinS: Boolean
    get() = stalkerSeriesPageState.finished
    set(value) { stalkerSeriesPageState.finished = value }

    fun snapshot():List<Any> = listOf(stPageNextM,stInFlightM,stDoneM,stFinM,stPageNextS,stInFlightS,stDoneS,stFinS)
}

internal class DirectPageState191 {
// Stable per-Activity holders: pending191 callbacks must observe resets on the SAME objects.
internal val stalkerMoviePageState = com.rabie.tv2.domain.catalogue.CataloguePageState()
internal val stalkerSeriesPageState = com.rabie.tv2.domain.catalogue.CataloguePageState()
}
