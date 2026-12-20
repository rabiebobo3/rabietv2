package com.rabie.tv2.domain.downloads

import org.junit.Assert.assertEquals
import org.junit.Test

class OfflinePlaybackFormat191Test {
    @Test
    fun formatsMinutesAndHoursAndClampsNegativeValues() {
        assertEquals("00:00", OfflinePlaybackFormat191.formatTime(-500L))
        assertEquals("02:05", OfflinePlaybackFormat191.formatTime(125_000L))
        assertEquals("1:01:05", OfflinePlaybackFormat191.formatTime(3_665_000L))
    }

    @Test
    fun computesBoundedProgressPermille() {
        assertEquals(0, OfflinePlaybackFormat191.progressPermille(500L, 0L))
        assertEquals(500, OfflinePlaybackFormat191.progressPermille(30_000L, 60_000L))
        assertEquals(1000, OfflinePlaybackFormat191.progressPermille(90_000L, 60_000L))
    }
}
