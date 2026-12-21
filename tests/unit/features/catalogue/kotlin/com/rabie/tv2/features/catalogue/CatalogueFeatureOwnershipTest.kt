package com.rabie.tv2.features.catalogue

import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.features.catalogue.session.CatalogueFeatureSession191
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogueFeatureOwnershipTest {
    @Test fun sessionStateIsPerScreenAndKeepsStoreReferences() {
        val first = CatalogueFeatureSession191({}, {}, {})
        val second = CatalogueFeatureSession191({}, {}, {})
        val channel = ChannelRecord()
        first.store.live["News"] = mutableListOf(channel)
        first.screen.items.add(channel)

        assertNotSame(first.store, second.store)
        assertNotSame(first.screen, second.screen)
        assertSame(first.store.live, CatalogueContentDispatch191.groups("live", first.store))
        assertSame(channel, CatalogueContentDispatch191.groups("live", first.store)["News"]!!.single())
        assertTrue(second.screen.items.isEmpty())
    }

    @Test fun contentDispatcherSelectsFeatureOwnedPartitions() {
        val store = CatalogueFeatureSession191({}, {}, {}).store
        val movie = ChannelRecord()
        val series = ChannelRecord()
        store.movie["Films"] = mutableListOf(movie)
        store.series["Drama"] = mutableListOf(series)

        assertTrue(CatalogueContentDispatch191.isContentMode("live"))
        assertTrue(CatalogueContentDispatch191.isContentMode("movie"))
        assertTrue(CatalogueContentDispatch191.isContentMode("series"))
        assertEquals("Films", CatalogueContentDispatch191.groups("movie", store).keys.single())
        assertEquals("Drama", CatalogueContentDispatch191.groups("series", store).keys.single())
        assertTrue(!CatalogueContentDispatch191.isContentMode("settings"))
    }
}
