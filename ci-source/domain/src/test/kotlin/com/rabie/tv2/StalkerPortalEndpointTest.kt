package com.rabie.tv2

import com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Address;
import com.rabie.tv2.domain.sources.StalkerPortalEndpoint;
import org.junit.Assert.*;
import org.junit.Test;

class StalkerPortalEndpointTest {
    private fun compare(path: String? = "/portal/c/", query: String? = "00:1a:79:12:34:56",
                        host: String? = "portal.test", port: Int = -1, scheme: String? = "http"):
        Pair<StalkerPortalEndpoint.Endpoint?, Throwable?> {
        fun parser(trace: MutableList<String>): (String) -> Address = { source ->
            trace.add(source)
            object : Address {
                override val host: String? get() { trace.add("host"); return host }
                override val port: Int get() { trace.add("port"); return port }
                override val scheme: String? get() { trace.add("scheme"); return scheme }
                override val path: String? get() { trace.add("path"); return path }
                override fun queryParameter(name: String): String? { trace.add("query:$name"); return query }
            }
        }
        val a = arrayListOf<String>(); val b = arrayListOf<String>()
        val old = runCatching { LegacyStalkerPortalEndpoint.prepare("original?mac=value",parser(a)) }
        val current = runCatching { StalkerPortalEndpoint.prepare("original?mac=value",parser(b)) }
        assertEquals(old.getOrNull(),current.getOrNull())
        assertEquals(old.exceptionOrNull()?.javaClass,current.exceptionOrNull()?.javaClass)
        // Null assertion messages may contain compiler-local variable descriptions; compare provider errors exactly.
        if (old.exceptionOrNull() !is NullPointerException) assertEquals(old.exceptionOrNull()?.message,current.exceptionOrNull()?.message)
        assertEquals(a,b)
        assertEquals("original?mac=value",b.first())
        return current.getOrNull() to current.exceptionOrNull()
    }
    @Test fun queryMacAndPortalPath() {
        val value=compare().first!!; assertEquals("http://portal.test/portal",value.base)
        assertEquals("00:1A:79:12:34:56",value.mac)
    }
    @Test fun queryWinsOverDifferentPathMac() {
        assertEquals("00:1A:79:12:34:56",compare(path="/00:11:22:33:44:55/c").first!!.mac)
    }
    @Test fun pathMacFallbackAcceptsColonOrHyphen() {
        for (m in listOf("00:1a:79:12:34:56","00-1a-79-12-34-56"))
            assertEquals("00:1A:79:12:34:56",compare(path="/p/$m/c/",query=null).first!!.mac)
    }
    @Test fun firstMatchingPathSegmentWins() {
        assertEquals("00:11:22:33:44:55",compare(path="/00:11:22:33:44:55/AA:BB:CC:DD:EE:FF",query="").first!!.mac)
    }
    @Test fun noMacProducesOriginalArabicError() {
        assertEquals("⚠️ عنوان MAC غير موجود",compare(path="/portal/c",query=null).second!!.message)
    }
    @Test fun invalidQueryDoesNotFallBackToValidPath() {
        assertEquals("⚠️ عنوان MAC غير صالح",compare(path="/00:11:22:33:44:55",query="bad").second!!.message)
    }
    @Test fun nullPathWithNoQueryRetainsOriginalNullFailure() { assertTrue(compare(path=null,query=null).second is NullPointerException) }
    @Test fun nullPathWithQueryStillWorks() { assertEquals("http://portal.test",compare(path=null).first!!.base) }
    @Test fun nullHostRetainsNullableResultInsteadOfEarlyReconnectReturn() { assertNull(compare(host=null).first!!.host) }
    @Test fun explicitPortIncludingNullHostMatchesLegacy() {
        assertEquals("portal.test:8080",compare(port=8080).first!!.host)
        assertEquals("null:8080",compare(port=8080,host=null).first!!.host)
    }
    @Test fun pathAndSchemeCompatibilityMatrix() {
        for (path in listOf("","/","/c/","/portal/c//","/portal/C/")) compare(path=path,scheme=null)
    }
    @Test fun queryMacFilteringIsUnchanged() {
        for (mac in listOf("001a79123456","00.1a.79.12.34.56"," 00-1a-79-12-34-56 "))
            assertEquals("00:1A:79:12:34:56",compare(query=mac).first!!.mac)
    }
}
