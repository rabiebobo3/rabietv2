package com.rabie.tv2

import com.rabie.tv2.features.sources.session.SourceFeatureSession191
import com.rabie.tv2.domain.sources.ServerReachabilityProbe191
import org.junit.Assert.*
import org.junit.Test

class SourceFeatureSession191Test {
    private class Probe : ServerReachabilityProbe191 {
        var closed = false
        override fun probe(url: String, method: String, connectTimeoutMillis: Int, readTimeoutMillis: Int, callback: (Int?) -> Unit) = Unit
        override fun close() { closed = true }
    }

    @Test fun protocolAndActivationStateAreOwnedPerScreen() {
        val first = SourceFeatureSession191({}, Probe())
        val second = SourceFeatureSession191({}, Probe())
        assertNotSame(first.requests, second.requests)
        assertNotSame(first.stalker, second.stalker)
        assertNotSame(first.xtream, second.xtream)
        assertNotSame(first.verification, second.verification)
        assertNotSame(first.runtime, second.runtime)
        assertNotSame(first.runtime.activationScope, second.runtime.activationScope)
    }

    @Test fun sourceChangeCallbackReceivesItsOwningSession() {
        lateinit var received: SourceFeatureSession191
        val owner = SourceFeatureSession191({ received = it }, Probe())
        owner.runtime.activeServerId = "A"
        owner.runtime.activeServerId = "B"
        assertSame(owner, received)
    }

    @Test fun closeReleasesTheInjectedProbe() {
        val probe = Probe()
        SourceFeatureSession191({}, probe).close()
        assertTrue(probe.closed)
    }
}
