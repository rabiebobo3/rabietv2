package com.rabie.tv2.domain.recovery

import org.junit.Assert.assertEquals
import org.junit.Test

class NovaSourceQueryPolicy191Test {
    @Test
    fun hiddenHostCandidateRetainsOriginalPortAndPrivatePrefixRules() {
        assertEquals("http://cdn.example:8080", NovaSourceQueryPolicy191.hiddenHostCandidate("portal", "http://cdn.example", 8080))
        assertEquals("10.0.0.2:80", NovaSourceQueryPolicy191.hiddenHostCandidate("portal", "10.0.0.2", 80))
        assertEquals(null, NovaSourceQueryPolicy191.hiddenHostCandidate("portal", "192.168.1.4", 80))
        assertEquals(null, NovaSourceQueryPolicy191.hiddenHostCandidate("portal", "192.1680.1.4", 80))
        assertEquals(null, NovaSourceQueryPolicy191.hiddenHostCandidate("portal", "", 80))
        assertEquals(null, NovaSourceQueryPolicy191.hiddenHostCandidate("portal", "cdn", 0))
        assertEquals(null, NovaSourceQueryPolicy191.hiddenHostCandidate("cdn:80", "cdn", 80))
    }

    @Test
    fun ordersOriginalStreamAlternateHttpsWithoutPortAndHiddenHostFallback() {
        assertEquals(
            listOf(
                "http://portal.test:8080/live/a.m3u8?token=signed",
                "http://portal.test:8080/live/a.ts?token=signed",
                "https://portal.test/live/a.m3u8?token=signed",
                "http://10.0.0.9/live/a.m3u8?token=signed"
            ),
            NovaSourceQueryPolicy191.candidates(
                "http://portal.test:8080/live/a.m3u8?token=signed",
                "http://portal.test:8080/live/a.ts?token=signed",
                "10.0.0.9"
            )
        )
    }

    @Test
    fun preservesLegacySchemeMatchingNoPathAndDeduplication() {
        assertEquals(
            listOf("http://portal.test", "https://portal.test"),
            NovaSourceQueryPolicy191.candidates("http://portal.test", "http://portal.test", "")
        )
        assertEquals(
            listOf("HTTP://portal.test/live/a.ts"),
            NovaSourceQueryPolicy191.candidates("HTTP://portal.test/live/a.ts", null, "10.0.0.9")
        )
    }
}
