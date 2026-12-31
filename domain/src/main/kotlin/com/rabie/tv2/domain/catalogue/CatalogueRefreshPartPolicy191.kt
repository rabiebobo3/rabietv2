package com.rabie.tv2.domain.catalogue

/** Maps the legacy provider action/type pair to the catalogue lane counted by refresh. */
object CatalogueRefreshPartPolicy191 {
    fun partFor(action: String, type: String): String = when (action) {
        "get_live_streams", "get_all_channels" -> "live"
        "get_vod_streams" -> "movie"
        "get_series" -> "series"
        "get_categories" -> when (type) {
            "vod" -> "movie"
            "series" -> "series"
            else -> ""
        }
        else -> ""
    }
}
