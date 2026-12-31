package com.rabie.tv2.features.catalogue.cache

import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogueCachePolicy191Test {
    @Test
    fun legacyCacheLifetimesRemainUnchanged() {
        assertEquals(6 * 60 * 60 * 1000L, CatalogueCachePolicy191.SMART_CACHE_TTL_MILLIS)
        assertEquals(2 * 60 * 60 * 1000L, CatalogueCachePolicy191.LINK_CACHE_TTL_MILLIS)
        assertEquals(5 * 60 * 1000L, CatalogueCachePolicy191.LIVE_LINK_TTL_MILLIS)
    }
}
