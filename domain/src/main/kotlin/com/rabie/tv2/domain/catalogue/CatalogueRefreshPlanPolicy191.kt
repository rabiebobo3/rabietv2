package com.rabie.tv2.domain.catalogue

/** Pure route and provider-lane rules for a catalogue refresh request. */
object CatalogueRefreshPlanPolicy191 {
    enum class Route { LOAD_DIRECTLY, RESOLVE_ASSIGNED_PANEL }

    /** Mirrors the refresh screen's legacy comma split: trim entries, retain empty slots. */
    fun parseAssignedIds(raw: String): List<String> = raw.split(",").map { it.trim() }

    fun route(serverId: String, assignedIds: Collection<String>): Route =
        if (serverId.startsWith("fb_") || assignedIds.contains(serverId)) {
            Route.RESOLVE_ASSIGNED_PANEL
        } else {
            Route.LOAD_DIRECTLY
        }

    fun expectedParts(serverType: String?, macType: String, xtreamType: String): List<String> =
        if (serverType == macType || serverType == xtreamType) {
            listOf("live", "movie", "series")
        } else {
            listOf("playlist")
        }
}
