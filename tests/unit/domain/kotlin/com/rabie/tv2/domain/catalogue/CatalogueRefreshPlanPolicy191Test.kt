package com.rabie.tv2.domain.catalogue

import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogueRefreshPlanPolicy191Test {
    @Test
    fun parsesAssignedIdsUsingLegacyTrimWithoutFilteringEmptySlots() {
        assertEquals(listOf("one", "", "two", ""), CatalogueRefreshPlanPolicy191.parseAssignedIds(" one, ,two, "))
    }

    @Test
    fun onlySyntheticOrAssignedIdsResolveThroughThePanel() {
        assertEquals(
            CatalogueRefreshPlanPolicy191.Route.RESOLVE_ASSIGNED_PANEL,
            CatalogueRefreshPlanPolicy191.route("fb_cached", emptyList())
        )
        assertEquals(
            CatalogueRefreshPlanPolicy191.Route.RESOLVE_ASSIGNED_PANEL,
            CatalogueRefreshPlanPolicy191.route("regular", listOf("regular"))
        )
        assertEquals(
            CatalogueRefreshPlanPolicy191.Route.LOAD_DIRECTLY,
            CatalogueRefreshPlanPolicy191.route("regular", listOf("other"))
        )
    }

    @Test
    fun macAndXtreamRefreshThreeLanesWhileOtherTypesUsePlaylist() {
        val expected = listOf("live", "movie", "series")
        assertEquals(expected, CatalogueRefreshPlanPolicy191.expectedParts("MAC", "MAC", "XTREAM"))
        assertEquals(expected, CatalogueRefreshPlanPolicy191.expectedParts("XTREAM", "MAC", "XTREAM"))
        assertEquals(listOf("playlist"), CatalogueRefreshPlanPolicy191.expectedParts("M3U", "MAC", "XTREAM"))
        assertEquals(listOf("playlist"), CatalogueRefreshPlanPolicy191.expectedParts(null, "MAC", "XTREAM"))
    }
}
