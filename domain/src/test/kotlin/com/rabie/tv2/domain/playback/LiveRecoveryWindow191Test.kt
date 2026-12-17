package com.rabie.tv2.domain.playback

import org.junit.Assert.assertEquals
import org.junit.Test

class LiveRecoveryWindow191Test {
    @Test fun enforcesSevenSecondCooldownWithoutCountingSuppressedEvents() {
        val policy = LiveRecoveryWindow191()
        assertEquals(LiveRecoveryWindow191.Decision.RETRY_SOURCE, policy.record("a", 10_000L))
        assertEquals(LiveRecoveryWindow191.Decision.COOLDOWN, policy.record("a", 16_999L))
        assertEquals(LiveRecoveryWindow191.Decision.RETRY_SOURCE, policy.record("a", 17_000L))
    }

    @Test fun requestsRescueOnThirdAcceptedEventInsideRollingWindow() {
        val policy = LiveRecoveryWindow191()
        assertEquals(LiveRecoveryWindow191.Decision.RETRY_SOURCE, policy.record("a", 10_000L))
        assertEquals(LiveRecoveryWindow191.Decision.RETRY_SOURCE, policy.record("a", 17_000L))
        assertEquals(LiveRecoveryWindow191.Decision.REQUEST_RESCUE, policy.record("a", 24_000L))
        assertEquals(LiveRecoveryWindow191.Decision.RETRY_SOURCE, policy.record("a", 31_000L))
    }

    @Test fun expiresEventsOutsideWindowAndResetsWhenChannelChanges() {
        val policy = LiveRecoveryWindow191()
        assertEquals(LiveRecoveryWindow191.Decision.RETRY_SOURCE, policy.record("a", 10_000L))
        assertEquals(LiveRecoveryWindow191.Decision.RETRY_SOURCE, policy.record("a", 17_000L))
        assertEquals(LiveRecoveryWindow191.Decision.RETRY_SOURCE, policy.record("a", 137_001L))
        assertEquals(LiveRecoveryWindow191.Decision.RETRY_SOURCE, policy.record("b", 137_002L))
    }

    @Test fun resetClearsCooldownAndWindow() {
        val policy = LiveRecoveryWindow191()
        policy.record("a", 10_000L)
        policy.reset()
        assertEquals(LiveRecoveryWindow191.Decision.RETRY_SOURCE, policy.record("a", 10_001L))
    }

    @Test fun changingActiveSourceResetsRecoveryWindowForSameChannel() {
        val policy = LiveRecoveryWindow191()
        assertEquals(LiveRecoveryWindow191.Decision.RETRY_SOURCE, policy.record("server-a|channel", 10_000L))
        assertEquals(LiveRecoveryWindow191.Decision.RETRY_SOURCE, policy.record("server-a|channel", 17_000L))
        assertEquals(LiveRecoveryWindow191.Decision.RETRY_SOURCE, policy.record("server-b|channel", 17_001L))
        assertEquals(LiveRecoveryWindow191.Decision.RETRY_SOURCE, policy.record("server-b|channel", 24_001L))
    }
}
