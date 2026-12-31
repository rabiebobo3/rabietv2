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
    fun serviceStopEnvelopePreservesLegacyCompactSoapBody() {
        val service = "urn:schemas-upnp-org:service:AVTransport:1"
        assertEquals(
            "<s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\"><s:Body><u:Stop xmlns:u=\"urn:schemas-upnp-org:service:AVTransport:1\"><InstanceID>0</InstanceID></u:Stop></s:Body></s:Envelope>",
            DlnaSendPolicy191.serviceStopEnvelope(service)
        )
    }

    @Test
    fun transportInfoEnvelopePreservesLegacyStatusProbeBody() {
        val service = "urn:schemas-upnp-org:service:AVTransport:1"
        assertEquals(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?><s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\" s:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\"><s:Body><u:GetTransportInfo xmlns:u=\"urn:schemas-upnp-org:service:AVTransport:1\"><InstanceID>0</InstanceID></u:GetTransportInfo></s:Body></s:Envelope>",
            DlnaSendPolicy191.transportInfoEnvelope(service)
        )
    }

    @Test
    fun transportStateExtractionRetainsLegacyOffsetAndTrimRules() {
        assertEquals(">PLAYING", DlnaSendPolicy191.transportState("<CurrentTransportState>PLAYING</CurrentTransportState>"))
        assertEquals(">", DlnaSendPolicy191.transportState("<CurrentTransportState></CurrentTransportState>"))
        assertEquals(null, DlnaSendPolicy191.transportState("<currentTransportState>PLAYING</currentTransportState>"))
        assertEquals(null, DlnaSendPolicy191.transportState("<CurrentTransportState>PLAYING"))
    }

    @Test
    fun streamMimePreservesLegacyCaseSubstringOrderAndFallback() {
        assertEquals("application/vnd.apple.mpegurl", DlnaSendPolicy191.streamMime("http://host/live.M3U8?source=.ts"))
        assertEquals("video/mp2t", DlnaSendPolicy191.streamMime("http://host/live.ts?token=x"))
        assertEquals("video/mp4", DlnaSendPolicy191.streamMime("http://host/movie.mp4"))
        assertEquals("video/x-matroska", DlnaSendPolicy191.streamMime("http://host/movie.mkv"))
        assertEquals("video/mpeg", DlnaSendPolicy191.streamMime("not-a-known-format"))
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
