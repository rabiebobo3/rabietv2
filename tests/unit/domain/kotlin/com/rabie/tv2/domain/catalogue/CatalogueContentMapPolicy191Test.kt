package com.rabie.tv2.domain.catalogue

import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogueContentMapPolicy191Test {
    @Test
    fun restoresOnlyExactMovieAndSeriesTypesToTheirLegacyMaps() {
        assertEquals(CatalogueContentMapPolicy191.Target.MOVIE, CatalogueContentMapPolicy191.targetForType("movie"))
        assertEquals(CatalogueContentMapPolicy191.Target.SERIES, CatalogueContentMapPolicy191.targetForType("series"))
        assertEquals(CatalogueContentMapPolicy191.Target.LIVE, CatalogueContentMapPolicy191.targetForType("live"))
        assertEquals(CatalogueContentMapPolicy191.Target.LIVE, CatalogueContentMapPolicy191.targetForType("Movie"))
        assertEquals(CatalogueContentMapPolicy191.Target.LIVE, CatalogueContentMapPolicy191.targetForType(null))
    }
}
