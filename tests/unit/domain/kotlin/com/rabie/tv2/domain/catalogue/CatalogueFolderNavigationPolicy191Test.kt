package com.rabie.tv2.domain.catalogue

import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogueFolderNavigationPolicy191Test {
    @Test
    fun personalModesSelectMovieOnlyForExactMovieType() {
        assertEquals("movie", CatalogueFolderNavigationPolicy191.enter("fav", { "movie" }, "Films", "parent").modeAfterEnter)
        assertEquals("series", CatalogueFolderNavigationPolicy191.enter("history", { "series" }, "Shows", "parent").modeAfterEnter)
        assertEquals("series", CatalogueFolderNavigationPolicy191.enter("fav", { "Movie" }, "Shows", "parent").modeAfterEnter)
        assertEquals("series", CatalogueFolderNavigationPolicy191.enter("history", { "live" }, null, null).modeAfterEnter)
    }

    @Test
    fun ordinaryModesKeepTheirModeAndLegacyFolderNavigationValues() {
        val entry = CatalogueFolderNavigationPolicy191.enter("movie", { "movie" }, "Films", null)
        assertEquals(null, entry.modeAfterEnter)
        assertEquals("Films", entry.categoryToSelect)
        assertEquals("root", entry.parentIdToPush)
        assertEquals("parent", CatalogueFolderNavigationPolicy191.enter("series", { "series" }, null, "parent").parentIdToPush)
        assertEquals(null, CatalogueFolderNavigationPolicy191.enter("live", { "live" }, null, null).categoryToSelect)
    }
}
