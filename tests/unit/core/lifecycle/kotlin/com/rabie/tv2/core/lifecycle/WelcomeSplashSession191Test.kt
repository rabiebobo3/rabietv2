package com.rabie.tv2.core.lifecycle

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WelcomeSplashSession191Test {
    @Test fun homeClaimSuppressesMainAndDuplicateHomeClaims() {
        val gate = WelcomeSplashGate191()
        assertTrue(gate.claimHome())
        assertFalse(gate.claimHome())
        assertFalse(gate.claimMain())
    }

    @Test fun mainFirstPreservesTheLegacyIndependentHomeWelcome() {
        val gate = WelcomeSplashGate191()
        assertTrue(gate.claimMain())
        assertFalse(gate.claimMain())
        assertTrue(gate.claimHome())
        assertFalse(gate.claimHome())
    }
}
