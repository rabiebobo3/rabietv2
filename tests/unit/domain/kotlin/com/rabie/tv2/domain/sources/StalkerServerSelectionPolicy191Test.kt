package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.model.ServerRecord
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StalkerServerSelectionPolicy191Test {
    private fun server(id: String, type: String): ServerRecord =
        ServerRecord().apply { this.id = id; this.type = type }

    @Test fun requiresExactActiveIdAndLegacyProtocolLabel() {
        val servers = listOf(server("one", "M3U"), server("two", "MAC"))
        assertTrue(StalkerServerSelectionPolicy191.isActiveStalkerServer("two", servers, "MAC"))
        assertFalse(StalkerServerSelectionPolicy191.isActiveStalkerServer("one", servers, "MAC"))
        assertFalse(StalkerServerSelectionPolicy191.isActiveStalkerServer("TWO", servers, "MAC"))
        assertFalse(StalkerServerSelectionPolicy191.isActiveStalkerServer("two", servers, "mac"))
    }

    @Test fun emptyActiveIdNeverSelectsAndAnyDuplicateMatchSuffices() {
        assertFalse(
            StalkerServerSelectionPolicy191.isActiveStalkerServer("", listOf(server("", "MAC")), "MAC")
        )
        assertTrue(
            StalkerServerSelectionPolicy191.isActiveStalkerServer(
                "two", listOf(server("two", "M3U"), server("two", "MAC")), "MAC"
            )
        )
        assertFalse(StalkerServerSelectionPolicy191.isActiveStalkerServer("two", emptyList(), "MAC"))
    }
}
