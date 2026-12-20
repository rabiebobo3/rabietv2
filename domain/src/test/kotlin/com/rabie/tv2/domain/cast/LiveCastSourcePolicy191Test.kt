package com.rabie.tv2.domain.cast

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveCastSourcePolicy191Test {
    @Test
    fun nonLiveAlwaysReturnsLegacySource() {
        assertEquals(
            "http://legacy/vod.mp4",
            LiveCastSourcePolicy191.select(false, "http://legacy/vod.mp4", "http://prepared/live.m3u8")
        )
    }

    @Test
    fun liveUsesPreparedHttpOrHttpsWhenValid() {
        assertEquals(
            "https://prepared/live.m3u8",
            LiveCastSourcePolicy191.select(true, "http://legacy/live", "https://prepared/live.m3u8")
        )
        assertEquals(
            "http://prepared:8080/live.ts",
            LiveCastSourcePolicy191.select(true, "http://legacy/live", "http://prepared:8080/live.ts")
        )
    }

    @Test
    fun liveFallsBackToLegacyWhenPreparedIsMissingOrNonHttp() {
        assertEquals(
            "http://legacy/live",
            LiveCastSourcePolicy191.select(true, "http://legacy/live", "file:///local/stream.ts")
        )
        assertEquals(
            "http://legacy/live",
            LiveCastSourcePolicy191.select(true, "http://legacy/live", null)
        )
        assertFalse(LiveCastSourcePolicy191.http("rtmp://host/app"))
        assertTrue(LiveCastSourcePolicy191.http("https://cdn.example.com/stream"))
    }

    @Test
    fun handoffRequiresLiveConnectedCastSessionAndHttpUrl() {
        assertTrue(LiveCastSourcePolicy191.canHandoff(true, true, true, "https://cdn.example.com/live.m3u8"))
        assertFalse(LiveCastSourcePolicy191.canHandoff(false, true, true, "https://cdn.example.com/live.m3u8"))
        assertFalse(LiveCastSourcePolicy191.canHandoff(true, false, true, "https://cdn.example.com/live.m3u8"))
        assertFalse(LiveCastSourcePolicy191.canHandoff(true, true, false, "https://cdn.example.com/live.m3u8"))
        assertFalse(LiveCastSourcePolicy191.canHandoff(true, true, true, "file:///tmp/live.ts"))
    }
}
