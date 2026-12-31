package com.rabie.tv2.domain.downloads

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class OfflinePreflightPolicy191Test {
    @Test
    fun safeHeadersFiltersDisallowedKeysAndCrlfValues() {
        val out = OfflinePreflightPolicy191.safeHeaders(
            mapOf(
                "User-Agent" to "RabieTV2/191",
                "Host" to "evil.example",
                "Referer" to "https://good.example\r\nX-Injected: 1",
                "Cookie" to "sid=abc"
            )
        )
        assertEquals(mapOf("User-Agent" to "RabieTV2/191", "Cookie" to "sid=abc"), out)
        assertFalse(out.containsKey("Host"))
        assertFalse(out.containsKey("Referer"))
    }

    @Test
    fun expectedBytesPrefersContentRangeOnPartialContent() {
        assertEquals(4096L, OfflinePreflightPolicy191.expectedBytes(206, "bytes 0-511/4096", "512"))
        assertEquals(1024L, OfflinePreflightPolicy191.expectedBytes(200, null, "1024"))
        assertEquals(-1L, OfflinePreflightPolicy191.expectedBytes(206, "bytes 0-511/*", "512"))
    }
}
