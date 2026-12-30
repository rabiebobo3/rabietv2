package com.rabie.tv2.domain.sources

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StalkerPlaybackCommandPolicy191Test {
    @Test fun recognizesLegacyDirectCommandPrefixes() {
        for (command in listOf("http://host/file", "http-stream", "ffmpeg http://host/file", "rtmp://host/live", "mms://host/live")) {
            assertTrue(command, StalkerPlaybackCommandPolicy191.isDirectPlaybackCommand(command))
        }
    }

    @Test fun preservesCaseSensitivityAndLegacyBroadHttpPrefix() {
        for (command in listOf(null, "", "null", "HTTP://host/file", "provider-command")) {
            assertFalse(command, StalkerPlaybackCommandPolicy191.isDirectPlaybackCommand(command))
        }
        // Legacy behavior intentionally accepts any value beginning with the literal "http".
        assertTrue("httpsomething", StalkerPlaybackCommandPolicy191.isDirectPlaybackCommand("httpsomething"))
    }

    @Test fun resolvesLegacyFailoverFallbackAndTrimsOnlyFfmpegPayload() {
        assertEquals("http://primary/file", StalkerPlaybackCommandPolicy191.failoverFallbackUrl("ffmpeg http://primary/file", null))
        assertEquals("http://primary/file", StalkerPlaybackCommandPolicy191.failoverFallbackUrl("ffmpeg   http://primary/file  ", null))
        assertEquals("http://fallback/file", StalkerPlaybackCommandPolicy191.failoverFallbackUrl(null, "http://fallback/file"))
        assertEquals("httpx", StalkerPlaybackCommandPolicy191.failoverFallbackUrl("httpx", "http://unused"))
        assertNull(StalkerPlaybackCommandPolicy191.failoverFallbackUrl("rtmp://host/live", null))
        assertNull(StalkerPlaybackCommandPolicy191.failoverFallbackUrl("HTTP://host/file", null))
    }
}
