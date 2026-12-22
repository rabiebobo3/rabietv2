package com.rabie.tv2.domain.sources

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RescueLinkCollectionPolicy191Test {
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
