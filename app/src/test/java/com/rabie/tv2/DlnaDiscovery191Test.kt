package com.rabie.tv2

import com.rabie.tv2.features.dlna.discovery.DlnaDiscovery191;
import java.io.IOException;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.features.sources.m3u.*

class DlnaDiscovery191Test {
    private val service = "urn:schemas-upnp-org:service:AVTransport:2"
    private fun xml(name: String = "TV", control: String = "control") = "<friendlyName>$name</friendlyName><serviceType>$service</serviceType><controlURL>$control</controlURL>"
    private class Socket(private val responses: List<String>, private val advance: () -> Unit) : DlnaDiscovery191.Ssdp {
        val sent = arrayListOf<String>(); var reads = 0; var closed = false
        override fun send(request: String) { sent.add(request) }
        override fun receive(): String { advance(); return responses[reads++ % responses.size] }
        override fun close() { closed = true }
    }
    @Test fun locationIsCaseInsensitiveAndTrimmed() {
        assertEquals("http://tv/desc", DlnaDiscovery191.location("HTTP/1.1 200 OK\r\nLoCaTiOn: http://tv/desc \r\n\r\n"))
    }
    @Test fun malformedOrMissingLocationIsIgnored() {
        assertNull(DlnaDiscovery191.location("LOCATION: http://tv"))
        assertNull(DlnaDiscovery191.location("LOCATION: \r\n"))
        assertNull(DlnaDiscovery191.location("HTTP/1.1 200 OK\r\n"))
    }
    @Test fun requestPreservesDiscoveryTargetsAndCrlf() {
        assertEquals("M-SEARCH * HTTP/1.1\r\nHOST: 239.255.255.250:1900\r\nMAN: \"ssdp:discover\"\r\nMX: 2\r\nST: ssdp:all\r\n\r\n", DlnaDiscovery191.request("ssdp:all"))
    }
    @Test fun descriptionKeepsServiceVersionAndLegacyRootControlResolution() {
        val r = DlnaDiscovery191.parse(xml(), "http://tv:49152/path/desc", false)!!
        assertEquals("TV", r.name); assertEquals("http://tv:49152/control", r.control); assertEquals(service, r.service)
    }
    @Test fun unnamedRendererUsesExistingDisplayFallback() {
        assertEquals("شاشة DLNA", DlnaDiscovery191.parse(xml(""), "http://tv/desc", false)!!.name)
    }
    @Test fun descriptionWithoutAvTransportOrControlIsNotPlayable() {
        assertNull(DlnaDiscovery191.parse("<friendlyName>TV</friendlyName>", "http://tv/desc", false))
        assertNull(DlnaDiscovery191.parse("<serviceType>$service</serviceType>", "http://tv/desc", false))
    }
    @Test fun manualFallbackRemainsSeparateFromAutomaticDiscovery() {
        val text = "<controlURL>/before</controlURL><serviceType>$service</serviceType>"
        assertNull(DlnaDiscovery191.parse(text, "http://tv/desc", false))
        assertEquals("http://tv/before", DlnaDiscovery191.parse(text, "http://tv/desc", true)!!.control)
    }
    @Test fun busyRemainsOwnedUntilDeliveryAndOldCompletionCannotClearNewSearch() {
        val d = DlnaDiscovery191(); val first = d.begin()!!
        assertNull(d.begin()); assertTrue(d.complete(first))
        val second = d.begin()!!; assertFalse(d.complete(first)); assertNull(d.begin())
        assertTrue(d.complete(second)); assertNotNull(d.begin()); d.close()
    }
    @Test fun closedOwnerRejectsNewSearchAndLateDelivery() {
        val d = DlnaDiscovery191(); val ticket = d.begin()!!; d.close(); d.close()
        assertNull(d.begin()); assertFalse(d.complete(ticket)); assertTrue(d.discover(ticket).renderers.isEmpty())
    }
    @Test fun scanDeduplicatesLocationsRotatesTargetsAndKeepsDescriptorTimeouts() {
        var now = 0L
        val socket = Socket(listOf("LOCATION: http://tv/desc\r\n")) { now += 1500 }
        var fetches = 0
        val d = DlnaDiscovery191({ socket }, { url, connect, read ->
            assertEquals("http://tv/desc", url); assertEquals(2500, connect); assertEquals(2500, read); fetches++; xml()
        }, { now })
        val ticket = d.begin()!!; val result = d.discover(ticket)
        assertEquals(1, result.renderers.size); assertEquals(1, fetches); assertTrue(socket.closed)
        assertEquals(3, socket.sent.size)
        assertTrue(socket.sent[0].contains("AVTransport:1")); assertTrue(socket.sent[1].contains("upnp:rootdevice")); assertTrue(socket.sent[2].contains("ssdp:all"))
        assertNull(d.begin()); assertTrue(d.complete(ticket))
    }
    @Test fun closeDuringReceiveClosesSocketAndSuppressesDescriptorWorkAndDelivery() {
        lateinit var d: DlnaDiscovery191
        var closes = 0; var fetches = 0
        val socket = object : DlnaDiscovery191.Ssdp {
            override fun send(request: String) {}
            override fun receive(): String { d.close(); return "LOCATION: http://tv/desc\r\n" }
            override fun close() { closes++ }
        }
        d = DlnaDiscovery191({ socket }, { _, _, _ -> fetches++; xml() }, { 0L })
        val t = d.begin()!!; assertTrue(d.discover(t).renderers.isEmpty())
        assertTrue(closes >= 1); assertEquals(0, fetches); assertFalse(d.complete(t))
    }
    @Test fun failedDescriptionDoesNotDiscardOtherRenderers() {
        var now = 0L
        val socket = Socket(listOf("LOCATION: http://bad/desc\r\n", "LOCATION: http://good/desc\r\n")) { now += 2250 }
        val d = DlnaDiscovery191({ socket }, { url, _, _ -> if (url.contains("bad")) throw IOException("offline") else xml() }, { now })
        val t = d.begin()!!; val result = d.discover(t)
        assertEquals(listOf("http://good/control"), result.renderers.map { it.control }); assertTrue(socket.closed)
    }
    @Test fun unsupportedNamesAreRetainedAndDeduplicated() {
        var now = 0L
        val socket = Socket(listOf("LOCATION: http://tv/a\r\n", "LOCATION: http://tv/b\r\n")) { now += 2250 }
        val d = DlnaDiscovery191({ socket }, { _, _, _ -> "<friendlyName>TV</friendlyName><serviceType>$service</serviceType>" }, { now })
        assertEquals(listOf("TV"), d.discover(d.begin()!!).unsupportedNames)
    }
    @Test fun manualProbePreservesOrderTimeoutsAndStopsAtFirstHit() {
        val urls = arrayListOf<String>()
        val d = DlnaDiscovery191(descriptions = { url, connect, read ->
            urls.add(url); assertEquals(700, connect); assertEquals(900, read)
            if (urls.size == 8) xml() else throw IOException("not found")
        })
        val hit = d.probeIp("192.168.1.4")!!
        assertEquals("http://192.168.1.4:49152/description.xml", urls.first())
        assertEquals("http://192.168.1.4:49153/description.xml", urls.last())
        assertEquals(8, urls.size); assertEquals("جهاز 192.168.1.4", hit.name)
        assertEquals("http://192.168.1.4:49153/control", hit.control)
    }
    @Test fun closedOwnerDoesNotStartManualNetworkWork() {
        var calls = 0
        val d = DlnaDiscovery191(descriptions = { _, _, _ -> calls++; xml() })
        d.close(); assertNull(d.probeIp("192.168.1.4")); assertEquals(0, calls)
    }
}
