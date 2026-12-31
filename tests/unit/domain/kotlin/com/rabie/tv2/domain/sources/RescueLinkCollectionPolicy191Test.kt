package com.rabie.tv2.domain.sources

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RescueLinkCollectionPolicy191Test {
    @Test fun legacyLinkPrefersExplicitUrlFieldEvenWhenEmpty() {
        assertEquals("http://nested", RescueLinkCollectionPolicy191.legacyUrl("http://nested", "http://direct"))
        assertEquals("", RescueLinkCollectionPolicy191.legacyUrl("", "http://direct"))
        assertEquals("http://direct", RescueLinkCollectionPolicy191.legacyUrl(null, "http://direct"))
        assertEquals(null, RescueLinkCollectionPolicy191.legacyUrl(null, null))
    }

    @Test fun panelLinksRetainFixedFieldOrderAndNullSlots() {
        assertEquals(listOf("one", null, "three", "four"), RescueLinkCollectionPolicy191.panelUrls("one", null, "three", "four"))
    }

    @Test fun acceptsLegacyHttpPrefixAndRejectsNullOrOtherSchemes() {
        assertTrue(RescueLinkCollectionPolicy191.shouldAdd("http://host/live", emptyList()))
        assertTrue(RescueLinkCollectionPolicy191.shouldAdd("https://host/live", emptyList()))
        assertFalse(RescueLinkCollectionPolicy191.shouldAdd(null, emptyList()))
        assertFalse(RescueLinkCollectionPolicy191.shouldAdd("rtsp://host/live", emptyList()))
        assertFalse(RescueLinkCollectionPolicy191.shouldAdd("HTTP://host/live", emptyList()))
    }

    @Test fun deduplicatesOnlyExactStringsAndPreservesLegacyPrefixSemantics() {
        assertFalse(RescueLinkCollectionPolicy191.shouldAdd("http://host/live", listOf("http://host/live")))
        assertTrue(RescueLinkCollectionPolicy191.shouldAdd("http://host/live/", listOf("http://host/live")))
        assertTrue(RescueLinkCollectionPolicy191.shouldAdd("httpanything", emptyList()))
    }
}
