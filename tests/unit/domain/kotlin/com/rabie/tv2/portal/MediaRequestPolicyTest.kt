package com.rabie.tv2.portal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaRequestPolicyTest {
    @Test fun sameOriginRetainsCredentialsAndStripsHopSpecificHeaders() {
        val supplied = linkedMapOf(
            "Authorization" to "Bearer token", "Cookie" to "session=value", "Referer" to "https://media.example/",
            "Host" to "media.example", "Connection" to "keep-alive", "Content-Length" to "5", "User-Agent" to "player"
        )
        val result = MediaRequestPolicy.headers("https://media.example/a.m3u8", "https://media.example/b.ts", supplied)
        assertEquals(linkedMapOf("Authorization" to "Bearer token", "Cookie" to "session=value",
            "Referer" to "https://media.example/", "User-Agent" to "player"), result)
    }

    @Test fun crossOriginStripsCredentialsAndReferralHeaders() {
        val supplied = mapOf(
            "Authorization" to "Bearer token", "Cookie" to "session=value", "Proxy-Authorization" to "proxy",
            "Referer" to "https://provider.example/", "X-User-Agent" to "device", "User-Agent" to "player"
        )
        assertEquals(mapOf("User-Agent" to "player"), MediaRequestPolicy.headers(
            "https://provider.example/live.m3u8", "https://cdn.example/chunk.ts", supplied))
    }

    @Test fun originComparisonIncludesSchemeAndEffectivePort() {
        val credentials = mapOf("Authorization" to "secret")
        assertTrue(MediaRequestPolicy.headers("https://media.example/a", "https://media.example:443/b", credentials).containsKey("Authorization"))
        assertFalse(MediaRequestPolicy.headers("https://media.example/a", "http://media.example/b", credentials).containsKey("Authorization"))
        assertFalse(MediaRequestPolicy.headers("https://media.example/a", "https://media.example:444/b", credentials).containsKey("Authorization"))
    }

    @Test fun rejectsUnsafeUrlsAndHeaderInjection() {
        assertTrue(runCatching { MediaRequestPolicy.headers("file:///media", "https://cdn.example/a", emptyMap()) }.isFailure)
        assertTrue(runCatching { MediaRequestPolicy.headers("https://media.example/a", "https://media.example/b",
            mapOf("X-Test\r\nInjected" to "value")) }.isFailure)
        assertTrue(runCatching { MediaRequestPolicy.headers("https://media.example/a", "https://user@media.example/b", emptyMap()) }.isFailure)
    }
}
