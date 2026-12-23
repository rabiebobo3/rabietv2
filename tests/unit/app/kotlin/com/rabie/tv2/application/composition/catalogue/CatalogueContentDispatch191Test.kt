package com.rabie.tv2.application.composition.catalogue

import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogueContentComposition191Test {
    @Test fun dispatchesEachModeToItsFeatureOwnedPartitionWithoutCopying() {
        val store = CatalogueStore191<ChannelRecord>()
        assertSame(store.live, CatalogueContentComposition191.groups("live", store))
        assertSame(store.movie, CatalogueContentComposition191.groups("movie", store))
        assertSame(store.series, CatalogueContentComposition191.groups("series", store))
        assertSame(store.live, CatalogueContentComposition191.groups("unknown-legacy-mode", store))
    }

    @Test fun onlyKnownContentModesAreReportedAsContentModes() {
        assertTrue(CatalogueContentComposition191.isContentMode("live"))
        assertTrue(CatalogueContentComposition191.isContentMode("movie"))
        assertTrue(CatalogueContentComposition191.isContentMode("series"))
        assertFalse(CatalogueContentComposition191.isContentMode("history"))
    }
}
