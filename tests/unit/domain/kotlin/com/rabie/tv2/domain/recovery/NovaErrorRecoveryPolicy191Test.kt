package com.rabie.tv2.domain.recovery

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NovaErrorRecoveryPolicy191Test {
    @Test fun portalStatusCodesTakePriorityAndRequestRenewal() {
        assertEquals(NovaErrorRecoveryPolicy191.Action.REQUIRE_SESSION_RENEWAL,
            NovaErrorRecoveryPolicy191.decide(458, true, true, 0))
        assertEquals(NovaErrorRecoveryPolicy191.Action.REQUIRE_SESSION_RENEWAL,
            NovaErrorRecoveryPolicy191.decide(401, false, false, 2))
    }

    @Test fun rateLimitsUseTwoLegacyDelaysThenStop() {
        assertEquals(NovaErrorRecoveryPolicy191.Action.RETRY_RATE_LIMIT,
            NovaErrorRecoveryPolicy191.decide(429, true, true, 0))
        assertEquals(3000L, NovaErrorRecoveryPolicy191.rateLimitDelayMillis(0))
        assertEquals(NovaErrorRecoveryPolicy191.Action.RETRY_RATE_LIMIT,
            NovaErrorRecoveryPolicy191.decide(403, false, true, 1))
        assertEquals(5000L, NovaErrorRecoveryPolicy191.rateLimitDelayMillis(1))
        assertEquals(NovaErrorRecoveryPolicy191.Action.RATE_LIMIT_EXHAUSTED,
            NovaErrorRecoveryPolicy191.decide(429, false, true, 2))
        assertNull(NovaErrorRecoveryPolicy191.rateLimitDelayMillis(2))
    }

    @Test fun ioFailurePrecedesCandidateAndGenericFailurePrefersNextCandidate() {
        assertEquals(NovaErrorRecoveryPolicy191.Action.REFILL_LINK,
            NovaErrorRecoveryPolicy191.decide(-1, true, true, 0))
        assertEquals(NovaErrorRecoveryPolicy191.Action.NEXT_CANDIDATE,
            NovaErrorRecoveryPolicy191.decide(-1, false, true, 0))
        assertEquals(NovaErrorRecoveryPolicy191.Action.TRY_SESSION_RENEWAL,
            NovaErrorRecoveryPolicy191.decide(-1, false, false, 0))
    }
}
