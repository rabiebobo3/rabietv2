package com.rabie.tv2.domain.dlna

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class DlnaMediaRedirectPolicy191Test {
    @Test
    fun resolvesRelativeRedirectsAndAccepts2xx() {
        assertTrue(DlnaMediaRedirectPolicy191.isRedirect(302))
        assertFalse(DlnaMediaRedirectPolicy191.isRedirect(200))
        DlnaMediaRedirectPolicy191.requireSuccess(206)
        assertEquals(
            "https://cdn.example.com/v2/stream.ts",
            DlnaMediaRedirectPolicy191.nextLocation("https://cdn.example.com/v1/live", "/v2/stream.ts", 0)
        )
    }

    @Test
    fun blocksTlsDowngradeMissingLocationAndHopOverflow() {
        assertThrows(IllegalArgumentException::class.java) {
            DlnaMediaRedirectPolicy191.nextLocation("https://cdn.example.com/live", "http://edge.example.com/live", 0)
        }
        assertThrows(IllegalStateException::class.java) {
            DlnaMediaRedirectPolicy191.nextLocation("https://cdn.example.com/live", null, 0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            DlnaMediaRedirectPolicy191.nextLocation("https://cdn.example.com/live", "/next", 8)
        }
    }
}
