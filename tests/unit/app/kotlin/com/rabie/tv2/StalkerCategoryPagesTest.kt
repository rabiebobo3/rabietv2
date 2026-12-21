package com.rabie.tv2

import com.rabie.tv2.domain.catalogue.CataloguePageCoordinator;
import com.rabie.tv2.domain.catalogue.CataloguePagePort;
import com.rabie.tv2.domain.sources.SourceActivationScope;
import com.rabie.tv2.features.catalogue.presentation.StalkerCategoryPages;
import org.junit.Assert.*;
import org.junit.Test;

class StalkerCategoryPagesTest {
    private val scope=SourceActivationScope()
    private val pages=StalkerCategoryPages()
    private fun state(kind:String="movie",id:String="a",retry:Boolean=false)=pages.state(kind,id,retry) {scope.lease()}
    @Test fun firstCategoryStartsAtPageOne() {val s=state();assertEquals(1,s.nextPage);assertEquals(0,s.inFlight);assertFalse(s.finished)}
    @Test fun reentryWhileFetchingKeepsExactStateAndNextPage() {
        val s=state();s.inFlight=3;s.nextPage=4;assertSame(s,state(retry=true));assertEquals(3,s.inFlight);assertEquals(4,s.nextPage)
    }
    @Test fun completedCategoryIncludingEmptyOneIsNotRestarted() {
        val s=state();s.done=true;s.finished=true;assertSame(s,state(retry=true));assertTrue(state().finished)
    }
    @Test fun categorySwitchDoesNotResetPriorCategory() {
        val a=state();a.nextPage=8;a.inFlight=2;val b=state(id="b");b.inFlight=1
        assertSame(a,state());assertEquals(8,state().nextPage);assertEquals(2,a.inFlight);assertEquals(1,b.inFlight)
    }
    @Test fun movieAndSeriesWithSameIdAreIndependent() {assertNotSame(state(),state(kind="series"))}
    @Test fun sourceReactivationReplacesOldState() {
        val a=state();a.finished=true;scope.invalidate();val b=state();assertNotSame(a,b);assertFalse(b.finished);assertEquals(1,b.nextPage)
    }
    @Test fun failedStateDoesNotAutoRestartFromCompletionPump() {
        val a=state();a.failed=true;a.done=true;assertSame(a,state());assertEquals(1,state().nextPage)
    }
    @Test fun explicitReentryCanRetryFailedCategoryAfterRequestsEnd() {
        val a=state();a.failed=true;a.done=true;a.finished=true;a.nextPage=8
        val b=state(retry=true);assertNotSame(a,b);assertFalse(b.failed);assertFalse(b.done);assertEquals(1,b.nextPage)
    }
    @Test fun failedCategoryWithOutstandingRequestsCannotResetCounters() {
        val a=state();a.failed=true;a.inFlight=1;assertSame(a,state(retry=true));assertEquals(1,a.inFlight)
    }
    @Test fun explicitRefreshClearsPagingState() {val a=state();pages.clear();assertNotSame(a,state())}
    @Test fun realCoordinatorReentryDoesNotDuplicateFirstPages() {
        val a=state();val dispatched=mutableListOf<Int>();var completions=0
        fun coordinator(s:StalkerCategoryPages.State)=CataloguePageCoordinator(object:CataloguePagePort {
            override var done:Boolean get()=s.done
                set(v){s.done=v}
            override var inFlight:Int get()=s.inFlight
                set(v){s.inFlight=v}
            override var nextPage:Int get()=s.nextPage
                set(v){s.nextPage=v}
            override var finished:Boolean get()=s.finished
                set(v){s.finished=v}
        },3,100, { page -> dispatched.add(page) }, { completions++ })
        coordinator(a).pump();assertEquals(listOf(1,2,3),dispatched)
        // Entry adapter must not pump/reset while in-flight. Returning keeps this state.
        assertSame(a,state(retry=true));assertEquals(3,a.inFlight)
        a.done=true;a.inFlight=0;coordinator(a).finishIfReady();coordinator(state()).pump()
        assertEquals(listOf(1,2,3),dispatched);assertEquals(1,completions)
    }
}
