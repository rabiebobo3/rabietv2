package com.rabie.tv2.domain.playback

import org.junit.Assert.*
import org.junit.Test

class LiveFailureBudget136Test {
    @Test fun originalRetryThenRescueDespiteEngineRestart() {
        val policy = LiveFailureBudget136()
        assertEquals(1, policy.record("server|bein1", 1000))
        assertEquals(0, policy.record("server|bein1", 1100))
        assertEquals(2, policy.record("server|bein1", 4000))
        assertEquals(2, policy.record("server|bein1", 7000))
    }

    @Test fun newChannelAndStableWindowResetBudget() {
        val policy = LiveFailureBudget136()
        assertEquals(1, policy.record("one", 0))
        assertEquals(1, policy.record("two", 2000))
        assertEquals(2, policy.record("two", 4000))
        assertEquals(1, policy.record("two", 125000))
        policy.reset()
        assertEquals(1, policy.record("two", 126000))
    }
}
