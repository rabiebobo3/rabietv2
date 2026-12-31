package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.model.ChannelRecord
import org.junit.Assert.assertEquals
import org.junit.Test

class StalkerEpisodePlaybackRoutePolicy191Test {
    @Test
    fun ignoresNullAndPrefersDirectCommandBeforeEpisodeIdentity() {
        assertEquals(StalkerEpisodePlaybackRoutePolicy191.Route.IGNORE, StalkerEpisodePlaybackRoutePolicy191.route(null))
        val direct = ChannelRecord().apply { u = "http://media/episode"; movieId = "series"; seasonId = "1" }
        assertEquals(StalkerEpisodePlaybackRoutePolicy191.Route.DIRECT_MOVIE, StalkerEpisodePlaybackRoutePolicy191.route(direct))
    }

    @Test
    fun loadsEpisodeOnlyWhenBothLegacyIdsArePresent() {
        val episode = ChannelRecord().apply { movieId = "series"; seasonId = "1" }
        assertEquals(StalkerEpisodePlaybackRoutePolicy191.Route.LOAD_EPISODE, StalkerEpisodePlaybackRoutePolicy191.route(episode))
        episode.seasonId = ""
        assertEquals(StalkerEpisodePlaybackRoutePolicy191.Route.PLAY_CHANNEL, StalkerEpisodePlaybackRoutePolicy191.route(episode))
        episode.movieId = ""
        episode.seasonId = "1"
        assertEquals(StalkerEpisodePlaybackRoutePolicy191.Route.PLAY_CHANNEL, StalkerEpisodePlaybackRoutePolicy191.route(episode))
    }
}
