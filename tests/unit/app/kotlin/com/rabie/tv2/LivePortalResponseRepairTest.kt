package com.rabie.tv2

import com.rabie.tv2.data.sources.stalker.StalkerResponseDecoder;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.core.common.ui.extractUrlFromResponse

class LivePortalResponseRepairTest {
    private val url = "http://stream.example:8080/live/5.ts?token=opaque"
    @Test fun legacyCmdIsPreserved() {
        assertEquals(url, StalkerResponseDecoder.extractUrlFromResponse("""{"js":{"cmd":"ffmpeg $url"}}"""))
    }
    @Test fun urlFieldWorksWhenCmdIsAbsent() {
        assertEquals(url, StalkerResponseDecoder.extractUrlFromResponse("""{"js":{"url":"$url"}}"""))
    }
    @Test fun linkFieldWorksWhenCmdAndUrlAreAbsent() {
        assertEquals(url, StalkerResponseDecoder.extractUrlFromResponse("""{"js":{"link":"$url"}}"""))
    }
    @Test fun emptyCmdDoesNotHideUrl() {
        assertEquals(url, StalkerResponseDecoder.extractUrlFromResponse("""{"js":{"cmd":"","url":"$url"}}"""))
    }
    @Test fun jsStringWorks() {
        assertEquals(url, StalkerResponseDecoder.extractUrlFromResponse("""{"js":"ffmpeg $url"}"""))
    }
    @Test fun plainTextResponseWorks() {
        assertEquals(url, StalkerResponseDecoder.extractUrlFromResponse("ffmpeg $url"))
    }
    @Test fun errorResponseDoesNotInventAStream() {
        assertTrue(StalkerResponseDecoder.extractUrlFromResponse("""{"js":{"error":"authorization failed"}}""").isNullOrEmpty())
    }
    @Test fun htmlErrorIsNotAcceptedAsStream() {
        assertNull(StalkerResponseDecoder.extractUrlFromResponse("<html>Unauthorized</html>"))
    }
}
