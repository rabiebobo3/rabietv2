package com.rabie.tv2.domain.cast

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CastSwitchPolicy191Test {
    @Test
    fun rejectsEmptyContentIdentity() {
        assertThrows(IllegalArgumentException::class.java) {
            CastSwitchPolicy191(1, "", 1000L)
        }
    }

    @Test
    fun staleGenerationAlwaysReturnsStale() {
        val policy = CastSwitchPolicy191(1, "ch-1", 1000L)
        assertEquals(
            CastSwitchPolicy191.Outcome.STALE,
            policy.observe(2, "ch-1", true, false, 1500L)
        )
    }

    @Test
    fun matchingContentTransitionsBetweenWaitingPlayingPausedAndTimeout() {
        val policy = CastSwitchPolicy191(3, "ch-3", 1000L)
        assertEquals(CastSwitchPolicy191.Outcome.WAITING, policy.observe(3, "other", true, false, 5000L))
        assertEquals(CastSwitchPolicy191.Outcome.PLAYING, policy.observe(3, "ch-3", true, false, 5000L))
        assertEquals(CastSwitchPolicy191.Outcome.PAUSED, policy.observe(3, "ch-3", false, true, 6000L))
        assertEquals(CastSwitchPolicy191.Outcome.TIMED_OUT, policy.observe(3, "other", false, false, 21000L))
        assertEquals(CastSwitchPolicy191.Outcome.STALE, policy.observe(4, "ch-3", true, false, 21000L))
        assertEquals(CastSwitchPolicy191.Outcome.WAITING, policy.observe(3, "ch-3", false, false, 20000L))
    }
}
