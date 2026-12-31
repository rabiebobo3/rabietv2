package com.rabie.tv2.features.sources

import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.features.sources.session.SourceProtocolFeatureSession191
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Test

class SourceProtocolFeatureSession191Test {
    @Test fun ownsIndependentProtocolAndActivationStatePerScreen() {
        var changes = 0
        val first = SourceProtocolFeatureSession191 { changes++ }
        val second = SourceProtocolFeatureSession191 { changes++ }

        first.runtime.activeServerId = "server-a"
        first.runtime.activeServerId = "server-b"

        assertEquals(2, changes)
        assertEquals("server-b", first.runtime.activeServerId)
        assertEquals("", second.runtime.activeServerId)
        assertNotSame(first.stalker, second.stalker)
        assertNotSame(first.xtream, second.xtream)
        assertNotSame(first.verification, second.verification)
    }
}
