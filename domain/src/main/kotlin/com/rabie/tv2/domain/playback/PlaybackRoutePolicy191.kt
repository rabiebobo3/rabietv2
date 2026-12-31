package com.rabie.tv2.domain.playback

/** Pure source-protocol routing for a selected channel; effects stay in feature adapters. */
object PlaybackRoutePolicy191 {
    enum class Route { STANDARD_PLAYER, STALKER_LIVE }

    /**
     * Retains the legacy case-sensitive stream classifier and Stalker exclusions. In particular,
     * channel type must be exactly `live`; movie/episode records always use the standard route.
     */
    fun route(isStalkerServer: Boolean, channelType: String?, streamType: String?): Route =
        if (isStalkerServer && channelType == "live" && streamType != "movie" && streamType != "episode") {
            Route.STALKER_LIVE
        } else {
            Route.STANDARD_PLAYER
        }
}
