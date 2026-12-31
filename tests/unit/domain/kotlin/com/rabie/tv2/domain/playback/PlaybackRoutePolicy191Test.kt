package com.rabie.tv2.domain.playback

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackRoutePolicy191Test {
    @Test fun catalogueItemRouteKeepsStalkerMovieEpisodeSpecialCasesExact() {
        assertEquals(PlaybackRoutePolicy191.CatalogueItemRoute.STALKER_MOVIE,
            PlaybackRoutePolicy191.catalogueItemRoute(true, "movie"))
        assertEquals(PlaybackRoutePolicy191.CatalogueItemRoute.STALKER_EPISODE,
            PlaybackRoutePolicy191.catalogueItemRoute(true, "episode"))
        assertEquals(PlaybackRoutePolicy191.CatalogueItemRoute.CHANNEL,
            PlaybackRoutePolicy191.catalogueItemRoute(false, "movie"))
        assertEquals(PlaybackRoutePolicy191.CatalogueItemRoute.CHANNEL,
            PlaybackRoutePolicy191.catalogueItemRoute(true, "Movie"))
    }

    @Test fun sidePanelRoutePreservesProtocolAndClickSpecificDispatch() {
        assertEquals(PlaybackRoutePolicy191.SidePanelRoute.STALKER_MOVIE,
            PlaybackRoutePolicy191.sidePanelRoute(true, "movie", true))
        assertEquals(PlaybackRoutePolicy191.SidePanelRoute.STALKER_EPISODE,
            PlaybackRoutePolicy191.sidePanelRoute(true, "episode", false))
        assertEquals(PlaybackRoutePolicy191.SidePanelRoute.SMART,
            PlaybackRoutePolicy191.sidePanelRoute(false, "movie", true))
        assertEquals(PlaybackRoutePolicy191.SidePanelRoute.CHANNEL,
            PlaybackRoutePolicy191.sidePanelRoute(false, "movie", false))
        assertEquals(PlaybackRoutePolicy191.SidePanelRoute.SMART,
            PlaybackRoutePolicy191.sidePanelRoute(true, "Movie", true))
        assertEquals(PlaybackRoutePolicy191.SidePanelRoute.CHANNEL,
            PlaybackRoutePolicy191.sidePanelRoute(true, "Episode", false))
    }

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
