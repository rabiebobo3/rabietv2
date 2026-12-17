package com.rabie.tv2.domain.dlna

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DlnaSendPolicy191Test {
    @Test
    fun m3u8CandidateOrderPreservesProxyDirectTsAndProxyTsFallbacks() {
        val list = DlnaSendPolicy191.planCandidates(
            url = "http://edge.example.com/live/1.m3u8",
            prepared187 = false,
            movieLocal171 = false,
            mime = { "application/x-mpegURL" },
            proxyUrl = { u -> "http://127.0.0.1:9999/ts?u=$u" },
            prepareRelay = { "" },
            relayMime = { "" }
        )
        assertEquals(4, list.size)
        assertEquals("http://127.0.0.1:9999/ts?u=http://edge.example.com/live/1.m3u8", list[0].url)
        assertEquals("http://edge.example.com/live/1.m3u8", list[1].url)
        assertEquals("http://edge.example.com/live/1.ts", list[2].url)
        assertEquals("http://127.0.0.1:9999/ts?u=http://edge.example.com/live/1.ts", list[3].url)
    }

    @Test
    fun buildsEscapedSoapEnvelopesWithAndWithoutDidl() {
        val svc = "urn:schemas-upnp-org:service:AVTransport:1"
        val escUrl = DlnaSendPolicy191.escapeXml("http://edge/a?x=1&y=2")
        val escTitle = DlnaSendPolicy191.escapeXml("News <HD> & Live")
        val withDidl = DlnaSendPolicy191.setUriEnvelope(svc, escUrl, escTitle, "video/mp2t", true)
        assertTrue(withDidl.contains("DIDL-Lite"))
        assertTrue(withDidl.contains("News &lt;HD&gt; &amp; Live"))

        val noDidl = DlnaSendPolicy191.setUriEnvelope(svc, escUrl, escTitle, "video/mp2t", false)
        assertFalse(noDidl.contains("DIDL-Lite"))
        assertEquals(2, DlnaSendPolicy191.playEnvelopes(svc).size)
    }
}
