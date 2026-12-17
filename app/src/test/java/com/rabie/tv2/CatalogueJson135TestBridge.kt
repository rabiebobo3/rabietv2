package com.rabie.tv2
import com.rabie.tv2.data.sources.CatalogueReplySource

/** Compatibility for legacy test fixtures: exercise the real injected reader boundary. */
internal object CatalogueJson135 {
    fun elements(json: String?, valid: () -> Boolean = { true }) =
        com.rabie.tv2.features.sources.xtream.CatalogueJson135.elements(
            json, com.rabie.tv2.data.sources.CatalogueReplySource, valid
        )
}
