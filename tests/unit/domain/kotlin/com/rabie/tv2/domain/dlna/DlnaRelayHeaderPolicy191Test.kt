package com.rabie.tv2.domain.dlna

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URL

class DlnaRelayHeaderPolicy191Test {
    @Test
    fun sameOriginRespectsSchemeHostAndDefaultPort() {
        assertTrue(DlnaRelayHeaderPolicy191.sameOrigin(URL("https://cdn.example.com/a"), URL("https://CDN.EXAMPLE.COM:443/b")))
        assertFalse(DlnaRelayHeaderPolicy191.sameOrigin(URL("https://cdn.example.com/a"), URL("http://cdn.example.com/b")))
        assertFalse(DlnaRelayHeaderPolicy191.sameOrigin(URL("https://cdn.example.com/a"), URL("https://other.example.com/b")))
    }

    @Test
    fun forwardHeadersStripsCredentialsCrossOriginAndRejectsCrlf() {
        val origin = URL("https://origin.example.com/stream.ts")
        val cross = URL("https://cdn.example.com/seg.ts")
        val headers = mapOf(
            "Cookie" to "auth=secret",
            "Authorization" to "Bearer 123",
            "User-Agent" to "Lavf/58",
            "Accept" to "*/*",
            "X-Evil" to "val\r\nInjected: 1"
        )
        assertEquals(mapOf("User-Agent" to "Lavf/58", "Accept" to "*/*"), DlnaRelayHeaderPolicy191.forwardHeaders(origin, cross, headers))
        val same = DlnaRelayHeaderPolicy191.forwardHeaders(origin, URL("https://origin.example.com/seg2.ts"), headers)
        assertTrue(same.containsKey("Cookie"))
        assertFalse(same.containsKey("X-Evil"))
    }
}
