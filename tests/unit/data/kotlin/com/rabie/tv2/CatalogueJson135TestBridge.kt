package com.rabie.tv2

/** Compatibility for frozen test fixtures in this module; delegates to the production reader. */
internal object CatalogueJson135 {
    fun elements(json: String?, valid: () -> Boolean = { true }) =
        com.rabie.tv2.data.sources.CatalogueJson135.elements(
            json, com.rabie.tv2.data.sources.CatalogueReplySource, valid
        )
}
