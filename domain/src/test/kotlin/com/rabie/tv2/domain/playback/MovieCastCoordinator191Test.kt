package com.rabie.tv2.domain.playback

import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.domain.account.*
class MovieCastCoordinator191Test {
    private class Host : MovieCastCoordinator191.Port<String> {
        var active = true; var ip = "192.168.1.2"; var failSet = false; var failPlay = false
        var cancelOnProbe = false; var cancelOnSet = false; var throwsProbe = false
        val events = arrayListOf<String>(); val metadata = arrayListOf<String>()
        override fun current() = active
        override fun probe(source: String, headers: Map<String, String>): String { events.add("probe"); if (throwsProbe) throw IllegalArgumentException("private"); if (cancelOnProbe) active = false; return "media" }
        override fun mime(media: String) = "video/mp4"
        override fun size(media: String) = 30L
        override fun range(media: String) = true
        override fun lanIp() = ip
        override fun prepare(ip: String, media: String): String { events.add("relay"); return "http://phone/video" }
        override fun metadata(title: String, url: String, media: String) = "metadata"
        override fun post(action: String, args: LinkedHashMap<String, String>): MovieCastCoordinator191.Response {
            events.add(action + ":" + (args["CurrentURI"] ?: ""))
            if (action == "SetAVTransportURI") { metadata.add(args["CurrentURIMetaData"]!!); if (cancelOnSet) active = false }
            return MovieCastCoordinator191.Response(if ((action == "SetAVTransportURI" && failSet) || (action == "Play" && failPlay)) 500 else 200, "status")
        }
    }
    private fun send(h: Host, headers: Map<String, String> = emptyMap()) = MovieCastCoordinator191(h).send("http://source/video", "title", headers)
    @Test fun relayWithMetadataPrecedesPlay() { val h = Host(); assertTrue(send(h)!!.accepted); assertEquals(listOf("probe", "relay", "SetAVTransportURI:http://phone/video", "Play:"), h.events); assertEquals(listOf("metadata"), h.metadata) }
    @Test fun failedSetTriesEmptyThenDirectInOriginalOrder() { val h = Host(); h.failSet = true; assertFalse(send(h)!!.accepted); assertEquals(listOf("metadata", "", "metadata", ""), h.metadata); assertFalse(h.events.any { it.startsWith("Play") }) }
    @Test fun credentialsForbidDirectFallbackIgnoringCase() { for (key in listOf("cookie", "AUTHORIZATION", "Referer")) { val h = Host(); h.failSet = true; send(h, mapOf(key to "secret")); assertEquals(2, h.metadata.size); assertFalse(h.events.any { it.contains("source/video") }) } }
    @Test fun directWorksWithoutLanWhenNoCredentials() { val h = Host(); h.ip = ""; assertTrue(send(h)!!.accepted); assertEquals("SetAVTransportURI:http://source/video", h.events[1]) }
    @Test fun noLanAndCredentialsNeverLeakToReceiver() { val h = Host(); h.ip = ""; assertFalse(send(h, mapOf("Cookie" to "secret"))!!.accepted); assertEquals(listOf("probe"), h.events) }
    @Test fun staleBeforeProbeDoesNothing() { val h = Host(); h.active = false; assertNull(send(h)); assertTrue(h.events.isEmpty()) }
    @Test fun staleAfterProbeDoesNotPrepareRelay() { val h = Host(); h.cancelOnProbe = true; assertNull(send(h)); assertEquals(listOf("probe"), h.events) }
    @Test fun staleSetDoesNotPlayOrDeliver() { val h = Host(); h.cancelOnSet = true; assertNull(send(h)); assertFalse(h.events.any { it.startsWith("Play") }) }
    @Test fun failuresAreReportedWithoutCredentialText() { val h = Host(); h.throwsProbe = true; val r = send(h)!!; assertFalse(r.accepted); assertTrue(r.report.contains("IllegalArgumentException")); assertFalse(r.report.contains("private")) }
    @Test fun playFailureContinuesFallback() { val h = Host(); h.failPlay = true; assertFalse(send(h)!!.accepted); assertEquals(4, h.events.count { it == "Play:" }) }
}
