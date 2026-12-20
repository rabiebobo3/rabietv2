package com.rabie.tv2

import com.rabie.tv2.features.sources.session.SourceFeatureSession191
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
}
