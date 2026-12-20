package com.rabie.tv2.domain.dlna

import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class DlnaSoapPolicy191Test {
    private val service = "urn:schemas-upnp-org:service:AVTransport:1"

    @Test
    fun setUriIncludesMetadataWhenRequested() {
        val soap = DlnaSoapPolicy191.setUri(service, "http://edge/movie.mp4?a=1&b=2", "Movie & <1>", "video/mp4", true)
        assertTrue(soap.contains("SetAVTransportURI"))
        assertTrue(soap.contains("http://edge/movie.mp4?a=1&amp;b=2"))
        assertTrue(soap.contains("CurrentURIMetaData"))
    }

    @Test
    fun simplePlayIncludesOrOmitsSpeed() {
        assertTrue(DlnaSoapPolicy191.simple(service, "Play", true).contains("<Speed>1</Speed>"))
        assertFalse(DlnaSoapPolicy191.simple(service, "Play", false).contains("<Speed>"))
    }

    @Test
    fun rejectServiceInjection() {
        assertThrows(IllegalArgumentException::class.java) {
            DlnaSoapPolicy191.simple("urn:test\r\nx: bad", "Play", true)
        }
    }
}
