package com.rabie.tv2.domain.recovery

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NovaStallRecoveryPolicy191Test {
    @Test fun cooldownKeepsLegacyStrictBoundaryAndNoTimestampMeansNoCooldown() {
        assertTrue(NovaStallRecoveryPolicy191.insideCloseCooldown(69999L, 10000L))
        assertFalse(NovaStallRecoveryPolicy191.insideCloseCooldown(70000L, 10000L))
        assertFalse(NovaStallRecoveryPolicy191.insideCloseCooldown(1000L, 0L))
        assertTrue(NovaStallRecoveryPolicy191.insideCloseCooldown(1000L, 2000L))
    }

    @Test fun stepsRotateAndSelectCandidateReconnectOrDelayedRefetch() {
        assertEquals(
            NovaStallRecoveryPolicy191.Decision(1, NovaStallRecoveryPolicy191.Action.NEXT_CANDIDATE),
            NovaStallRecoveryPolicy191.nextStep(0, true)
        )
        assertEquals(
            NovaStallRecoveryPolicy191.Decision(1, NovaStallRecoveryPolicy191.Action.NO_CANDIDATE),
            NovaStallRecoveryPolicy191.nextStep(0, false)
        )
        assertEquals(
            NovaStallRecoveryPolicy191.Decision(2, NovaStallRecoveryPolicy191.Action.RECONNECT_AND_REFETCH),
            NovaStallRecoveryPolicy191.nextStep(1, false)
        )
        assertEquals(
            NovaStallRecoveryPolicy191.Decision(3, NovaStallRecoveryPolicy191.Action.DELAYED_REFETCH),
            NovaStallRecoveryPolicy191.nextStep(2, true)
        )
    }
}
