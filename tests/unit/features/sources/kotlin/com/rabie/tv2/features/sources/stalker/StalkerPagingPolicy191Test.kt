package com.rabie.tv2.features.sources.stalker

import org.junit.Assert.assertEquals
import org.junit.Test

class StalkerPagingPolicy191Test {
    @Test
    fun legacyWindowAndPageLimitRemainUnchanged() {
        assertEquals(3, StalkerPagingPolicy191.WINDOW)
        assertEquals(40, StalkerPagingPolicy191.MAX_PAGES)
    }
}
