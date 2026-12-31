package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.model.ChannelRecord

/** Chooses the legacy Stalker episode playback path; Android effects stay in the adapter. */
object StalkerEpisodePlaybackRoutePolicy191 {
    enum class Route { IGNORE, DIRECT_MOVIE, LOAD_EPISODE, PLAY_CHANNEL }

    fun route(episode: ChannelRecord?): Route {
        if (episode == null) return Route.IGNORE
        if (StalkerPlaybackCommandPolicy191.isDirectPlaybackCommand(episode.u)) return Route.DIRECT_MOVIE
        if (episode.movieId.isNotEmpty() && episode.seasonId.isNotEmpty()) return Route.LOAD_EPISODE
        return Route.PLAY_CHANNEL
    }
}
