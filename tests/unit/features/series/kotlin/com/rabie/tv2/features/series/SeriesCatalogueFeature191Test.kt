package com.rabie.tv2.features.series

import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SeriesCatalogueFeature191Test {
    @Test fun ownsSeriesPartitionAndPreservesItsReference() {
        val store = CatalogueStore191<ChannelRecord>()
        val series = ChannelRecord().apply { isF = "1" }
        store.series["Drama"] = mutableListOf(series)

        assertSame(store.series, SeriesCatalogueFeature191.groups(store))
        assertSame(series, SeriesCatalogueFeature191.groups(store)["Drama"]!!.single())
    }

    @Test fun acceptsSeriesKindAndRejectsLiveAndMovieKinds() {
        val series = ChannelRecord().apply { isF = "1" }
        val live = ChannelRecord().apply { g = "News"; pid = "root" }
        val movie = ChannelRecord().apply { g = "Movies" }

        assertEquals("series", SeriesCatalogueFeature191.MODE)
        assertTrue(SeriesCatalogueFeature191.accepts(series))
        assertTrue(!SeriesCatalogueFeature191.accepts(live))
        assertTrue(!SeriesCatalogueFeature191.accepts(movie))
    }
}
