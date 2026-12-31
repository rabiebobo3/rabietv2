package com.rabie.tv2.features.catalogue.screen

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CatalogueRefreshViewState156Test {
    @Test fun captureCopiesParentsAndClampsNegativePosition() {
        val state = CatalogueRefreshViewState156()
        val parents = mutableListOf("root", "folder")

        val captured = state.capture("series", "Drama", "folder", parents, -3, true)
        parents += "later mutation"

        assertEquals(RefreshView156("series", "Drama", "folder", listOf("root", "folder"), 0, true), captured)
        assertEquals(captured, state.snapshot)
    }

    @Test fun takeClearsBeforeCallerRestoresAndIsOneShot() {
        val state = CatalogueRefreshViewState156()
        val captured = state.capture("live", "News", "root", listOf("root"), 4, false)

        assertEquals(captured, state.take())
        assertNull(state.snapshot)
        assertNull(state.take())
    }

    @Test fun clearRetiresSnapshotWithoutReplacingSessionOwner() {
        val state = CatalogueRefreshViewState156()
        state.capture("movie", "Drama", "root", emptyList(), 0, false)

        state.clear()

        assertNull(state.snapshot)
    }
}
