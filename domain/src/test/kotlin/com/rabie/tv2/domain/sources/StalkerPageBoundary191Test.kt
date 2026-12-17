package com.rabie.tv2.domain.sources

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StalkerPageBoundary191Test {
    @Test fun metadataPageCountIsBoundedAndUsesCeiling() {
        assertEquals(1, StalkerPageBoundary.pages(0, 14))
        assertEquals(2, StalkerPageBoundary.pages(15, 14))
        assertEquals(2000, StalkerPageBoundary.pages(100000000, 1))
        assertNull(StalkerPageBoundary.pages(-1, 14))
        assertNull(StalkerPageBoundary.pages(20, 0))
    }

    @Test fun legacyNoMetadataStopPolicyMatchesFourteenItemWindow() {
        assertTrue(StalkerPageBoundary.done(1, 0, 0, null, true))
        assertTrue(StalkerPageBoundary.done(1, 13, 13, null, true))
        assertTrue(StalkerPageBoundary.done(1, 14, 0, null, true))
        assertEquals(false, StalkerPageBoundary.done(1, 14, 1, null, true))
        assertEquals(false, StalkerPageBoundary.done(1, 14, 0, null, false))
    }

    @Test fun authoritativeMetadataOverridesShortPageAndNoNewItemHeuristic() {
        assertEquals(false, StalkerPageBoundary.done(1, 2, 0, 3, true))
        assertTrue(StalkerPageBoundary.done(3, 14, 0, 3, true))
    }
}
