package com.rabie.tv2.features.catalogue

import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogueContentDispatch191Test {
    @Test fun dispatchesEachModeToItsFeatureOwnedPartitionWithoutCopying() {
        val store = CatalogueStore191<ChannelRecord>()
        assertSame(store.live, CatalogueContentDispatch191.groups("live", store))
        assertSame(store.movie, CatalogueContentDispatch191.groups("movie", store))
        assertSame(store.series, CatalogueContentDispatch191.groups("series", store))
        assertSame(store.live, CatalogueContentDispatch191.groups("unknown-legacy-mode", store))
    }

    @Test fun onlyKnownContentModesAreReportedAsContentModes() {
        assertTrue(CatalogueContentDispatch191.isContentMode("live"))
        assertTrue(CatalogueContentDispatch191.isContentMode("movie"))
        assertTrue(CatalogueContentDispatch191.isContentMode("series"))
        assertFalse(CatalogueContentDispatch191.isContentMode("history"))
    }
}
