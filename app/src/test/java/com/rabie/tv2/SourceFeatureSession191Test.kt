package com.rabie.tv2

import com.rabie.tv2.features.sources.session.SourceFeatureSession191
import com.rabie.tv2.domain.sources.ServerReachabilityProbe191
import org.junit.Assert.*
import org.junit.Test

class SourceFeatureSession191Test {
    @Test fun protocolAndActivationStateAreOwnedPerScreen() {
        val first = SourceFeatureSession191 {}
        val second = SourceFeatureSession191 {}
        assertNotSame(first.requests, second.requests)
        assertNotSame(first.stalker, second.stalker)
        assertNotSame(first.xtream, second.xtream)
        assertNotSame(first.verification, second.verification)
        assertNotSame(first.runtime, second.runtime)
        assertNotSame(first.runtime.activationScope, second.runtime.activationScope)
    }

    @Test fun sourceChangeCallbackReceivesItsOwningSession() {
        lateinit var received: SourceFeatureSession191
        val owner = SourceFeatureSession191 { received = it }
        owner.runtime.activeServerId = "A"
        owner.runtime.activeServerId = "B"
        assertSame(owner, received)
    }
    @Test fun probeIsCreatedLazilyAndClosedWithItsSourceSession() {
        var creations = 0
        var closes = 0
        val probe = object : ServerReachabilityProbe191 {
            override fun probe(url: String, method: String, connectTimeoutMillis: Int,
                               readTimeoutMillis: Int, callback: (Int?) -> Unit) = Unit
            override fun close() { closes++ }
        }
        val owner = SourceFeatureSession191(createReachabilityProbe = { creations++; probe }) {}
        assertEquals(0, creations)
        assertSame(probe, owner.reachabilityProbe)
        assertSame(probe, owner.reachabilityProbe)
        assertEquals(1, creations)
        owner.close()
        assertEquals(1, closes)
    }
}
