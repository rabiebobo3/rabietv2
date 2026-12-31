package com.rabie.tv2.domain.recovery

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NovaPlaybackGuardPolicy191Test {
    @Test
    fun bufferingAndPositionStallsKeepTheirStrictTimeoutBoundaries() {
        assertFalse(NovaPlaybackGuardPolicy191.bufferingExpired(12000L, 0L))
        assertFalse(NovaPlaybackGuardPolicy191.bufferingExpired(12000L, 0L + 1L))
        assertFalse(NovaPlaybackGuardPolicy191.bufferingExpired(12000L, 1L))
        assertFalse(NovaPlaybackGuardPolicy191.bufferingExpired(13000L, 1000L))
        assertTrue(NovaPlaybackGuardPolicy191.bufferingExpired(13001L, 1000L))
        assertFalse(NovaPlaybackGuardPolicy191.positionStalled(4500L, 1000L))
        assertTrue(NovaPlaybackGuardPolicy191.positionStalled(4501L, 1000L))
    }

    @Test
    fun bufferedSeekKeepsCountAndCooldownLimits() {
        assertFalse(NovaPlaybackGuardPolicy191.maySeekBufferedPosition(15000L, 0L, 0))
        assertTrue(NovaPlaybackGuardPolicy191.maySeekBufferedPosition(15001L, 0L, 0))
        assertTrue(NovaPlaybackGuardPolicy191.maySeekBufferedPosition(15001L, 0L, 1))
        assertFalse(NovaPlaybackGuardPolicy191.maySeekBufferedPosition(15001L, 0L, 2))
    }

    @Test
    fun refillRequiresLowBufferSlowProgressAndFewerThanThreeGuardRefills() {
        assertFalse(NovaPlaybackGuardPolicy191.shouldRefill(4000L, 0, 1L, 3000L))
        assertFalse(NovaPlaybackGuardPolicy191.shouldRefill(3999L, 0, 1L, 2501L))
        assertTrue(NovaPlaybackGuardPolicy191.shouldRefill(3999L, 0, 1L, 2502L))
        assertFalse(NovaPlaybackGuardPolicy191.shouldRefill(3999L, 3, 1L, 2502L))
        assertFalse(NovaPlaybackGuardPolicy191.shouldRefill(3999L, 0, 0L, 2502L))
    }
}
