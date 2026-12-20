package com.rabie.tv2.domain.cast

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveCastUrlPlanner191Test {
    @Test
    fun xtreamTsEndpointPrependsHlsCandidatePreservingQuery() {
        val url = "http://edge.example.com:8080/live/user/pass/1234.ts?token=a+b%2Fc"
        val planned = LiveCastUrlPlanner191.sources(url)
        assertEquals(2, planned.size)
        assertEquals("http://edge.example.com:8080/live/user/pass/1234.m3u8?token=a+b%2Fc", planned[0].url)
        assertEquals("application/x-mpegURL", planned[0].mime)
        assertEquals(url, planned[1].url)
        assertEquals("video/mp2t", planned[1].mime)
    }

    @Test
    fun rejectsNonHttpSchemesAndMapsStandardMimeTypes() {
        assertTrue(LiveCastUrlPlanner191.sources("file:///tmp/live.ts").isEmpty())
        assertEquals("application/dash+xml", LiveCastUrlPlanner191.sources("https://cdn.example.com/a.mpd").single().mime)
        assertEquals("video/mp4", LiveCastUrlPlanner191.sources("https://cdn.example.com/v.mp4").single().mime)
    }
}
