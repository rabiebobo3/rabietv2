package com.rabie.tv2.domain.dlna

import org.junit.Assert.assertEquals
import org.junit.Test
import java.net.ProtocolException
import java.net.SocketException
import java.net.UnknownServiceException

class DlnaControlPolicy191Test {
    @Test
    fun soapActionValueRetainsQuotedServiceActionFormat() {
        assertEquals("\"urn:schemas-upnp-org:service:AVTransport:1#Stop\"",
            DlnaControlPolicy191.soapAction("urn:schemas-upnp-org:service:AVTransport:1", "Stop"))
    }

    @Test
    fun parsesUpnpErrorCodeAndGenericSoapFault() {
        val withCode = "<s:Fault><detail><UPnPError><errorCode>701</errorCode></UPnPError></detail></s:Fault>"
        val parsed = DlnaControlPolicy191.parseFault(withCode)
        assertEquals(701, parsed.fault)
        assertEquals("", parsed.error)

        val generic = "<s:Fault><faultstring>Action Failed</faultstring></s:Fault>"
        val genericParsed = DlnaControlPolicy191.parseFault(generic)
        assertEquals(0, genericParsed.fault)
        assertEquals("SOAP_FAULT", genericParsed.error)
    }

    @Test
    fun classifiesNetworkAndCleartextExceptionsWithoutLeakingMessages() {
        assertEquals("CONNECTION_RESET", DlnaControlPolicy191.classify(SocketException("Connection reset for http://secret/token")))
        assertEquals("PROTOCOL_ERROR", DlnaControlPolicy191.classify(ProtocolException("secret")))
        assertEquals("CLEARTEXT_BLOCKED", DlnaControlPolicy191.classify(UnknownServiceException("CLEARTEXT communication not permitted")))
    }
}
