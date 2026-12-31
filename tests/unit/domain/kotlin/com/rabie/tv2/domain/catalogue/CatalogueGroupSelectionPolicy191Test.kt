package com.rabie.tv2.domain.catalogue

import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogueGroupSelectionPolicy191Test {
    @Test
    fun stalkerMovieAndSeriesPreferLoadedCacheThenLoadWhenResolvable() {
        assertEquals(CatalogueGroupSelectionPolicy191.Action.SHOW_CACHED_ROOT,
            CatalogueGroupSelectionPolicy191.decide(true, "movie", 1, false))
        assertEquals(CatalogueGroupSelectionPolicy191.Action.LOAD_STALKER_MOVIES,
            CatalogueGroupSelectionPolicy191.decide(true, "movie", 0, true))
        assertEquals(CatalogueGroupSelectionPolicy191.Action.SHOW_CACHED_ROOT,
            CatalogueGroupSelectionPolicy191.decide(true, "series", 4, false))
        assertEquals(CatalogueGroupSelectionPolicy191.Action.LOAD_STALKER_SERIES,
            CatalogueGroupSelectionPolicy191.decide(true, "series", 0, true))
    }

    @Test
    fun missingStalkerCategoryIdIsNoOpAndOtherRoutesRenderRoot() {
        assertEquals(CatalogueGroupSelectionPolicy191.Action.NO_OP,
            CatalogueGroupSelectionPolicy191.decide(true, "movie", 0, false))
        assertEquals(CatalogueGroupSelectionPolicy191.Action.NO_OP,
            CatalogueGroupSelectionPolicy191.decide(true, "series", 0, false))
        assertEquals(CatalogueGroupSelectionPolicy191.Action.RENDER_ROOT,
            CatalogueGroupSelectionPolicy191.decide(false, "movie", 0, false))
        assertEquals(CatalogueGroupSelectionPolicy191.Action.RENDER_ROOT,
            CatalogueGroupSelectionPolicy191.decide(true, "movie", 0, false, renderRootWhenCategoryMissing = true))
        assertEquals(CatalogueGroupSelectionPolicy191.Action.RENDER_ROOT,
            CatalogueGroupSelectionPolicy191.decide(true, "live", 0, false))
        assertEquals(CatalogueGroupSelectionPolicy191.Action.OPEN_STALKER_LIVE,
            CatalogueGroupSelectionPolicy191.decide(true, "live", 0, false, openStalkerLiveGroup = true))
    }
}
