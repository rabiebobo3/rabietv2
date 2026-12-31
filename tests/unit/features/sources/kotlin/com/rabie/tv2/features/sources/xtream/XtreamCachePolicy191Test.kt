package com.rabie.tv2.features.sources.xtream

import org.junit.Assert.assertEquals
import org.junit.Test

class XtreamCachePolicy191Test {
    @Test
    fun requestCacheLifetimeRemainsUnchanged() {
        assertEquals(5 * 60 * 1000L, XtreamCachePolicy191.REQUEST_CACHE_TTL_MILLIS)
    }
}
