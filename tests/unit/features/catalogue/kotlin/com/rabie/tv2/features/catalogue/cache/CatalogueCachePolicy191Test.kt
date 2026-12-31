package com.rabie.tv2.features.catalogue.cache

import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogueCachePolicy191Test {
    @Test
    fun linkTtlRetainsLegacyCaseSensitiveLivePrefixRule() {
        assertEquals(CatalogueCachePolicy191.LIVE_LINK_TTL_MILLIS, CatalogueCachePolicy191.linkTtlMillis("lv:channel"))
        assertEquals(CatalogueCachePolicy191.LINK_CACHE_TTL_MILLIS, CatalogueCachePolicy191.linkTtlMillis("lv"))
        assertEquals(CatalogueCachePolicy191.LINK_CACHE_TTL_MILLIS, CatalogueCachePolicy191.linkTtlMillis("LV:channel"))
        assertEquals(CatalogueCachePolicy191.LINK_CACHE_TTL_MILLIS, CatalogueCachePolicy191.linkTtlMillis("vod:channel"))
    }

    @Test
    fun expirationKeepsStrictGreaterThanBoundary() {
        assertEquals(false, CatalogueCachePolicy191.isExpired(10_000L, 0L, 10_000L))
        assertEquals(true, CatalogueCachePolicy191.isExpired(10_001L, 0L, 10_000L))
        assertEquals(false, CatalogueCachePolicy191.isExpired(0L, 1L, 0L))
    }

    @Test
    fun legacyCacheLifetimesRemainUnchanged() {
        assertEquals(6 * 60 * 60 * 1000L, CatalogueCachePolicy191.SMART_CACHE_TTL_MILLIS)
        assertEquals(2 * 60 * 60 * 1000L, CatalogueCachePolicy191.LINK_CACHE_TTL_MILLIS)
        assertEquals(5 * 60 * 1000L, CatalogueCachePolicy191.LIVE_LINK_TTL_MILLIS)
    }
}
