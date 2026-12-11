package com.rabie.tv2

import com.rabie.tv2.domain.sources.StalkerReconnectEndpoint.Address;
import com.rabie.tv2.domain.sources.StalkerReconnectEndpoint;
import org.junit.Assert.*;
import org.junit.Test;

class StalkerReconnectEndpointTest {
    private fun compare(path: String? = "/portal/c/", host: String? = "example.test", port: Int = -1,
                        scheme: String? = "http", mac: String? = "00:1a:79:12:34:56",
                        url: String = "http://example.test/portal/c/?mac=other"): StalkerReconnectEndpoint.Endpoint? {
        fun parser(trace: MutableList<String>): (String) -> Address = { source ->
            trace.add("parse:$source")
            object : Address {
                override val host: String? get() { trace.add("host"); return host }
                override val port: Int get() { trace.add("port"); return port }
                override val scheme: String? get() { trace.add("scheme"); return scheme }
                override val path: String? get() { trace.add("path"); return path }
            }
        }
        val before = arrayListOf<String>(); val after = arrayListOf<String>()
        val old = LegacyStalkerReconnectEndpoint.prepare(url,mac,parser(before))
        val result = StalkerReconnectEndpoint.prepare(url,mac,parser(after))
        assertEquals(old,result); assertEquals(before,after)
        assertEquals("parse:"+url.substringBefore('?'),after.first())
        return result
    }
    @Test fun conventionalPortalAndMac() {
        val value = compare()!!
        assertEquals("http://example.test/portal",value.base)
        assertEquals("00:1A:79:12:34:56",value.mac)
    }
    @Test fun explicitPortPreservesHeaderHost() {
        val value = compare(port=8080)!!
        assertEquals("example.test:8080",value.host)
        assertEquals("http://example.test:8080/portal",value.base)
    }
    @Test fun rootAndMissingPaths() { for (p in listOf(null,"","/")) assertEquals("http://example.test",compare(path=p)!!.base) }
    @Test fun trailingPathRulesMatchLegacy() {
        for (p in listOf("/portal","/portal/","/portal/c","/portal/c/","/c/","/portal/c//","/portal/C/")) compare(path=p)
    }
    @Test fun missingHostReturnsWithoutOtherUriReads() { assertNull(compare(host=null)) }
    @Test fun nullSchemeRemainsLiteralLegacyString() { assertTrue(compare(scheme=null)!!.base.startsWith("null://")) }
    @Test fun macSeparatorsAreFilteredAsBefore() {
        for (m in listOf("001a79123456","00-1a-79-12-34-56"," 00:1a:79:12:34:56 ","00.1a.79.12.34.56"))
            assertEquals("00:1A:79:12:34:56",compare(mac=m)!!.mac)
    }
    @Test fun invalidMacLengthsAndNullReturnNoEndpoint() {
        for (m in listOf(null,"","00:1A:79","001A7912345678","not-a-mac")) assertNull(compare(mac=m))
    }
    @Test fun queryRemovedBeforeParsingEvenWithAdditionalQuestionMarks() { compare(url="http://example.test/p?mac=x?extra=y") }
    @Test fun queryAtFirstCharacterStillPassesEmptySourceToParser() { compare(url="?mac=x") }
    @Test fun addressFailurePropagatesToExistingAdapterCatch() {
        val error = IllegalArgumentException("parse")
        try { StalkerReconnectEndpoint.prepare("u","bad") { throw error }; fail("Expected parser failure") }
        catch (actual:IllegalArgumentException) { assertSame(error,actual) }
    }
    @Test fun noExtraSchemeOrHostValidationIsIntroduced() { compare(host="[::1]",port=8888,scheme="https") }
    @Test fun sharedRulesRetainIndependentLegacyPolicyAcrossEndpointMatrix() {
        for(path in listOf<String?>(null,"","/","/c/","/c//","/AA-BB-CC-DD-EE-FF/c/","/portal.php"))
        for(mac in listOf<String?>(null,""," ","001A79123456","aa:bb:cc:dd:ee:ff"," 00-1a-79-12-34-56 ","invalid","001A791234567"))
        for(host in listOf<String?>(null,"host")) for(port in listOf(-1,8080))
        for(scheme in listOf<String?>(null,"http","https")) {
            compare(path=path,mac=mac,host=host,port=port,scheme=scheme)
        }
    }
}
