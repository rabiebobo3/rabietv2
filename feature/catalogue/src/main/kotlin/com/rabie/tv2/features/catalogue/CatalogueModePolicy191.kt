package com.rabie.tv2.features.catalogue

/** Selects the catalogue mode after load while preserving queued-mode priority and fallbacks. */
object CatalogueModePolicy191 {
    private val supportedModes = setOf("live", "movie", "series", "fav", "history")

    fun afterLoad(pendingMode: String?, currentMode: String?): String {
        val requested = pendingMode?.takeIf { it.isNotEmpty() }
            ?: currentMode?.takeIf { it.isNotEmpty() }
            ?: "live"
        return requested.takeIf(supportedModes::contains) ?: "live"
    }
}
