package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.model.ServerRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class AssignedFailoverServerPolicy191Test {
    @Test
    fun mapsRemoteServerFieldsWithLegacyDefaultsAndPortalFallback() {
        val mac = AssignedFailoverServerPolicy191.fromRemoteFields("mac-id", mapOf(
            "name" to "Panel", "url" to "", "portal" to "http://portal", "username" to "u", "password" to "p", "mac" to "m", "type" to "mac"
        ))
        assertEquals("mac-id", mac.remoteId)
        assertEquals("Panel", mac.name)
        assertEquals("http://portal", mac.url)
        assertEquals("u", mac.username)
        assertEquals("p", mac.password)
        assertEquals("m", mac.mac)
        assertEquals(AssignedPanelServer191.Protocol.MAC, mac.protocol)

        val m3u = AssignedFailoverServerPolicy191.fromRemoteFields("fallback-id", mapOf("type" to "m3u"))
        assertEquals("fallback-id", m3u.name)
        assertEquals("", m3u.url)
        assertEquals(AssignedPanelServer191.Protocol.M3U, m3u.protocol)
        assertEquals(AssignedPanelServer191.Protocol.XTREAM,
            AssignedFailoverServerPolicy191.fromRemoteFields("id", mapOf("type" to "MAC")).protocol)
    }

    @Test
    fun parsesAndSerializesLegacyCommaSeparatedAssignmentIds() {
        assertEquals(listOf("first", "second", "first"), AssignedFailoverServerPolicy191.parseIds(" first, ,second,first, "))
        assertEquals("first,second,first", AssignedFailoverServerPolicy191.idsCsv(listOf("first", "second", "first")))
        assertEquals(emptyList<String>(), AssignedFailoverServerPolicy191.parseIds(" , , "))
        assertEquals("", AssignedFailoverServerPolicy191.idsCsv(emptyList()))
    }

    @Test
    fun followsSubscriberOrderAndIgnoresUnresolvedIds() {
        val a = ServerRecord().apply { id = "a" }
        val b = ServerRecord().apply { id = "b" }
        val c = ServerRecord().apply { id = "c" }
        val ordered = AssignedFailoverServerPolicy191.ordered(listOf("c", "missing", "a", "b"), listOf(a, b, c))
        assertEquals(3, ordered.size)
        assertSame(c, ordered[0])
        assertSame(a, ordered[1])
        assertSame(b, ordered[2])
    }

    @Test
    fun retainsLegacyRepeatedIdAndObjectDeduplicationSemantics() {
        val first = ServerRecord().apply { id = "a" }
        val sameId = ServerRecord().apply { id = "a" }
        val b = ServerRecord().apply { id = "b" }
        val ordered = AssignedFailoverServerPolicy191.ordered(listOf("a", "a", "b"), listOf(first, sameId, b))
        assertEquals(3, ordered.size)
        assertSame(first, ordered[0])
        assertSame(sameId, ordered[1])
        assertSame(b, ordered[2])
    }
}
