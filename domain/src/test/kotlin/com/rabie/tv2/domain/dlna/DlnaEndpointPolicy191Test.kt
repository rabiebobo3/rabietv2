package com.rabie.tv2.domain.dlna

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class DlnaEndpointPolicy191Test {
    @Test
    fun parseSelectsAvTransportAndFriendlyName() {
        val xml = """
            <root xmlns="urn:schemas-upnp-org:device-1-0">
              <URLBase>http://192.168.1.10:8080</URLBase>
              <device>
                <friendlyName>Living Room TV</friendlyName>
                <serviceList>
                  <service>
                    <serviceType>urn:schemas-upnp-org:service:RenderingControl:1</serviceType>
                    <controlURL>/ctrl/render</controlURL>
                  </service>
                  <service>
                    <serviceType>urn:schemas-upnp-org:service:AVTransport:1</serviceType>
                    <controlURL>/ctrl/av</controlURL>
                  </service>
                </serviceList>
              </device>
            </root>
        """.trimIndent()
        val ep = DlnaEndpointPolicy191.parse(xml, "http://192.168.1.10:8080/desc.xml", null)
        assertNotNull(ep)
        assertEquals("http://192.168.1.10:8080/ctrl/av", ep!!.control)
        assertEquals("urn:schemas-upnp-org:service:AVTransport:1", ep.service)
        assertEquals("Living Room TV", ep.name)
    }

    @Test
    fun parseRejectsDoctypeAndEntity() {
        val xml = "<!DOCTYPE root><root/>"
        assertNull(DlnaEndpointPolicy191.parse(xml, "http://192.168.1.10/desc.xml", null))
    }

    @Test
    fun resolveRejectsUserInfoAndFragments() {
        assertEquals("", DlnaEndpointPolicy191.resolve("http://192.168.1.10/desc.xml", "", "http://user@192.168.1.10/av"))
        assertEquals("", DlnaEndpointPolicy191.resolve("http://192.168.1.10/desc.xml", "", "/av#frag"))
    }
}
