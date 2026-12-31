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
        assertNotSame(first.refreshView, second.refreshView)
        assertSame(channel, first.store.live["News"]!!.single())
        assertTrue(second.screen.items.isEmpty())
    }

}
