package com.rabie.tv2.domain.recovery

import com.rabie.tv2.domain.model.ServerRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LiveFailoverProbePolicy191Test {
    private fun server(id: String, url: String = "", mac: String = ""): ServerRecord =
        ServerRecord().apply { this.id = id; this.url = url; this.mac = mac }

    @Test fun mirrorSelectionAdvancesOneSlotAndBuildsUniqueQueryWithoutChangingExistingQuery() {
        val servers = listOf(server("one"), server("two", "  https://two.test/live?token=x  "))
        val selected = LiveFailoverProbePolicy191.nextMirror(servers, "one", 0, 42L)!!
        assertEquals(1, selected.nextIndex)
        assertEquals("two", selected.server?.id)
        assertEquals("https://two.test/live?token=x&smart_race_42", selected.probeUrl)
    }

    @Test fun mirrorIndexAdvancesEvenWhenSlotIsActiveOrHasNoAddressAndDoesNotScanAhead() {
        val servers = listOf(server("active", "https://a.test"), server("empty"), server("good", "https://g.test"))
        val active = LiveFailoverProbePolicy191.nextMirror(servers, "active", 2, 1L)!!
        assertEquals(0, active.nextIndex)
        assertEquals("active", active.server?.id)
        assertNull(active.probeUrl)
        val empty = LiveFailoverProbePolicy191.nextMirror(servers, "active", 0, 1L)!!
        assertEquals(1, empty.nextIndex)
        assertNull(empty.probeUrl)
        assertNull(LiveFailoverProbePolicy191.nextMirror(emptyList(), "active", 0, 1L))
    }

    @Test fun primaryProbePrefersUrlThenMacAndPreservesBroadHttpPrefixRule() {
        assertEquals("HTTPSomething", LiveFailoverProbePolicy191.primaryProbeUrl(server("p", url = "HTTPSomething", mac = "mac")))
        assertEquals("http://mac-address", LiveFailoverProbePolicy191.primaryProbeUrl(server("p", mac = "mac-address")))
        assertNull(LiveFailoverProbePolicy191.primaryProbeUrl(server("p")))
    }
}
