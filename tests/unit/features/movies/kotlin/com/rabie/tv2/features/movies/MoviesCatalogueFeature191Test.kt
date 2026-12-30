package com.rabie.tv2.features.movies

import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class MoviesCatalogueFeature191Test {
    @Test fun ownsMoviePartitionAndPreservesItsReference() {
        val store = CatalogueStore191<ChannelRecord>()
        val movie = ChannelRecord().apply { g = "Movies" }
        store.movie["Films"] = mutableListOf(movie)

        assertSame(store.movie, MoviesCatalogueFeature191.groups(store))
        assertSame(movie, MoviesCatalogueFeature191.groups(store)["Films"]!!.single())
    }

    @Test fun acceptsMovieKindAndRejectsLiveAndSeriesKinds() {
        val movie = ChannelRecord().apply { g = "Movies" }
        val live = ChannelRecord().apply { g = "News"; pid = "root" }
        val series = ChannelRecord().apply { isF = "1" }

        assertEquals("movie", MoviesCatalogueFeature191.MODE)
        assertTrue(MoviesCatalogueFeature191.accepts(movie))
        assertTrue(!MoviesCatalogueFeature191.accepts(live))
        assertTrue(!MoviesCatalogueFeature191.accepts(series))
    }
}
