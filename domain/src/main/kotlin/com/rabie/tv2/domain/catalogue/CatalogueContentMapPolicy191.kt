package com.rabie.tv2.domain.catalogue

/** Selects the legacy catalogue map for restored content; Android storage maps stay in Host. */
object CatalogueContentMapPolicy191 {
    enum class Target { LIVE, MOVIE, SERIES }

    fun targetForType(type: String?): Target = when (type) {
        "movie" -> Target.MOVIE
        "series" -> Target.SERIES
        else -> Target.LIVE
    }
}
