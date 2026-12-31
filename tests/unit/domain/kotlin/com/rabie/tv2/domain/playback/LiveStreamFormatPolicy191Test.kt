package com.rabie.tv2.domain.playback

import org.junit.Assert.assertEquals
import org.junit.Test

class LiveStreamFormatPolicy191Test {
    @Test
    fun switchesHlsToTransportStreamAndPreservesTheRemainingUrl() {
        assertEquals(
            "http://portal/live/name.ts?token=x",
            LiveStreamFormatPolicy191.alternateLiveUrl("http://portal/live/name.m3u8?token=x")
        )
    }

    @Test
    fun switchesTransportStreamToHlsCaseInsensitivelyWithoutChangingOtherText() {
        assertEquals(
            "http://portal/live/name.m3u8?token=x",
            LiveStreamFormatPolicy191.alternateLiveUrl("http://portal/live/name.TS?token=x")
        )
    }

    @Test
    fun preservesNonLiveAndUnknownFormatsAndKeepsHlsPriority() {
        assertEquals("http://portal/movie/name.m3u8", LiveStreamFormatPolicy191.alternateLiveUrl("http://portal/movie/name.m3u8"))
        assertEquals("http://portal/live/name.mp4", LiveStreamFormatPolicy191.alternateLiveUrl("http://portal/live/name.mp4"))
        assertEquals(
            "http://portal/live/name.ts?fallback=.m3u8",
            LiveStreamFormatPolicy191.alternateLiveUrl("http://portal/live/name.m3u8?fallback=.ts")
        )
    }
}
