package com.rabie.tv2.domain.dlna

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DlnaDiscoveryPolicy191Test {
    @Test
    fun buildsSsdpMSearchAndExtractsLocationHeader() {
        val req = DlnaDiscoveryPolicy191.request(DlnaDiscoveryPolicy191.TARGETS[0])
        assertTrue(req.startsWith("M-SEARCH * HTTP/1.1"))
        assertTrue(req.contains("ST: urn:schemas-upnp-org:service:AVTransport:1"))

        val resp = "HTTP/1.1 200 OK\r\nLOCATION: http://192.168.1.40:49152/description.xml\r\n\r\n"
        assertEquals("http://192.168.1.40:49152/description.xml", DlnaDiscoveryPolicy191.location(resp))
        assertNull(DlnaDiscoveryPolicy191.location("HTTP/1.1 200 OK\r\n\r\n"))
    }

    @Test
    fun parsesRendererWithRelativeControlUrlAndManualFallback() {
        val xml = "<root><device><friendlyName>Bedroom TV</friendlyName><service><serviceType>urn:schemas-upnp-org:service:AVTransport:1</serviceType><controlURL>AVTransport/control</controlURL></service></device></root>"
        val parsed = DlnaDiscoveryPolicy191.parse(xml, "http://192.168.1.40:49152/description.xml", false)
        assertNotNull(parsed)
        assertEquals("Bedroom TV", parsed!!.name)
        assertEquals("http://192.168.1.40:49152/AVTransport/control", parsed.control)
    }
}
