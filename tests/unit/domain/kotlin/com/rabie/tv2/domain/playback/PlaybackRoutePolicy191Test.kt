package com.rabie.tv2.domain.playback

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackRoutePolicy191Test {
    @Test fun stalkerLiveUsesItsDedicatedPlaybackRoute() {
        assertEquals(
            PlaybackRoutePolicy191.Route.STALKER_LIVE,
            PlaybackRoutePolicy191.route(isStalkerServer = true, channelType = "live", streamType = "channel")
        )
        // Legacy exclusions are only exact values; other stream labels still route as live.
        assertEquals(
            PlaybackRoutePolicy191.Route.STALKER_LIVE,
            PlaybackRoutePolicy191.route(isStalkerServer = true, channelType = "live", streamType = "Live")
        )
    }

    @Test fun nonStalkerAndNonLiveTypesUseTheStandardPlayer() {
        for (type in listOf("movie", "episode")) {
            assertEquals(
                PlaybackRoutePolicy191.Route.STANDARD_PLAYER,
                PlaybackRoutePolicy191.route(isStalkerServer = true, channelType = "live", streamType = type)
            )
        }
        assertEquals(
            PlaybackRoutePolicy191.Route.STANDARD_PLAYER,
            PlaybackRoutePolicy191.route(isStalkerServer = false, channelType = "live", streamType = "channel")
        )
        assertEquals(
            PlaybackRoutePolicy191.Route.STANDARD_PLAYER,
            PlaybackRoutePolicy191.route(isStalkerServer = true, channelType = "Live", streamType = "channel")
        )
        assertEquals(
            PlaybackRoutePolicy191.Route.STANDARD_PLAYER,
            PlaybackRoutePolicy191.route(isStalkerServer = true, channelType = null, streamType = null)
        )
    }
}
