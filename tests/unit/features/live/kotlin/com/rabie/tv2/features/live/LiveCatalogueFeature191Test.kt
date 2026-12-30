package com.rabie.tv2.features.live

import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveCatalogueFeature191Test {
    @Test fun ownsLivePartitionAndPreservesItsReference() {
        val store = CatalogueStore191<ChannelRecord>()
        val live = ChannelRecord().apply { g = "Sports"; pid = "root" }
        store.live["Sport"] = mutableListOf(live)

        assertSame(store.live, LiveCatalogueFeature191.groups(store))
        assertSame(live, LiveCatalogueFeature191.groups(store)["Sport"]!!.single())
    }

    @Test fun acceptsLiveKindAndRejectsMovieAndSeriesKinds() {
        val live = ChannelRecord().apply { g = "News"; pid = "root" }
        val movie = ChannelRecord().apply { g = "Movies" }
        val series = ChannelRecord().apply { isF = "1" }

        assertEquals("live", LiveCatalogueFeature191.MODE)
        assertTrue(LiveCatalogueFeature191.accepts(live))
        assertTrue(!LiveCatalogueFeature191.accepts(movie))
        assertTrue(!LiveCatalogueFeature191.accepts(series))
    }
}
