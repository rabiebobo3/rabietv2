package com.rabie.tv2.application.composition.main

import com.rabie.tv2.core.diagnostics.Diag
import com.rabie.tv2.features.cast.session.CastFeatureSession191
import com.rabie.tv2.features.catalogue.session.CatalogueFeatureSession191
import com.rabie.tv2.features.dlna.session.DlnaFeatureSession191
import com.rabie.tv2.features.playback.session.PlaybackFeatureSession191
import com.rabie.tv2.features.sources.session.SourceFeatureSession191

/**
 * Owns the per-Main-screen feature sessions as one lifecycle unit.
 * Feature graphs consume the individual session capabilities; they do not own their lifecycle.
 */
internal class MainFeatureSessions191(
    saveFavorites: () -> Unit,
    saveWatchHistory: () -> Unit,
    onSourceChanged: (SourceFeatureSession191) -> Unit,
    diagnostics: (Throwable) -> Unit = { error -> Diag.swallowed(error) }
) : AutoCloseable {
    internal val catalogue = CatalogueFeatureSession191(
        saveFavorites = saveFavorites,
        saveWatchHistory = saveWatchHistory,
        diagnostics = diagnostics
    )
    internal val playback = PlaybackFeatureSession191()
    internal val dlna = DlnaFeatureSession191(diagnostics)
    internal val cast = CastFeatureSession191()
    internal val sources = SourceFeatureSession191(onSourceChanged)

    override fun close() {
        // Stop producers before releasing screen-owned catalogue state.
        sources.close()
        dlna.close()
        cast.close()
        catalogue.closeSearch()
    }
}
