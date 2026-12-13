package com.rabie.tv2.domain.catalogue

import org.junit.Assert.*;
import org.junit.Test;

class CataloguePageLease191Test {
    @Test fun resetRevokesOldPageBeforeNewCategoryRequests() {
        val state = CataloguePageState(); state.reset191(); val old = state.lease()
        assertTrue(old()); state.reset191(); assertFalse(old()); assertTrue(state.lease()())
    }
    @Test fun completionWithinSameCategoryDoesNotRevokeRemainingWindow() {
        val state = CataloguePageState(); state.reset191(); state.inFlight = 2
        val first = state.lease(); val second = state.lease(); state.complete191(false)
        assertTrue(first()); assertTrue(second()); assertEquals(1, state.inFlight)
    }
    @Test fun oldLeaseCannotDecrementNewCategoryCounters() {
        val state = CataloguePageState(); state.reset191(); state.inFlight = 3
        val old = state.lease(); state.reset191(); state.inFlight = 2
        if (old()) state.complete191(true)
        assertEquals(2, state.inFlight); assertFalse(state.done)
    }
    @Test fun lanesHaveIndependentRequestIdentity() {
        val movies = CataloguePageState(); val series = CataloguePageState()
        val movieLease = movies.lease(); val seriesLease = series.lease()
        movies.reset191(); assertFalse(movieLease()); assertTrue(seriesLease())
    }
}
