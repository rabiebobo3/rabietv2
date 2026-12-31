package com.rabie.tv2.domain.playback

/** Pure source-protocol routing for a selected channel; effects stay in feature adapters. */
object PlaybackRoutePolicy191 {
    enum class Route { STANDARD_PLAYER, STALKER_LIVE }
    enum class SidePanelRoute { STALKER_MOVIE, STALKER_EPISODE, SMART, CHANNEL }
    enum class CatalogueItemRoute { STALKER_MOVIE, STALKER_EPISODE, CHANNEL }

    fun catalogueItemRoute(isStalkerServer: Boolean, streamType: String?): CatalogueItemRoute = when {
        isStalkerServer && streamType == "movie" -> CatalogueItemRoute.STALKER_MOVIE
        isStalkerServer && streamType == "episode" -> CatalogueItemRoute.STALKER_EPISODE
        else -> CatalogueItemRoute.CHANNEL
    }

    fun sidePanelRoute(isStalkerServer: Boolean, streamType: String?, doubleClick: Boolean): SidePanelRoute =
        when {
            isStalkerServer && streamType == "movie" -> SidePanelRoute.STALKER_MOVIE
            isStalkerServer && streamType == "episode" -> SidePanelRoute.STALKER_EPISODE
            doubleClick -> SidePanelRoute.SMART
            else -> SidePanelRoute.CHANNEL
        }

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
