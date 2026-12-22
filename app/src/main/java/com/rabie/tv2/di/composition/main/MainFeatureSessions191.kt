package com.rabie.tv2.di.composition.main

import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.features.cast.session.CastFeatureSession191
import com.rabie.tv2.features.catalogue.session.CatalogueFeatureSession191
import com.rabie.tv2.features.history.session.WatchHistoryFeatureSession191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.sources.ServerReachabilityProbe191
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
    reachabilityProbe: ServerReachabilityProbe191,
    diagnostics: (Throwable) -> Unit = { error -> Diag.swallowed(error) }
) : AutoCloseable {
    internal val watchHistory = WatchHistoryFeatureSession191<ChannelRecord>(
        create = { ChannelRecord() },
        persist = saveWatchHistory
    )
    internal val catalogue = CatalogueFeatureSession191(
        saveFavorites = saveFavorites,
        saveWatchHistory = saveWatchHistory,
        diagnostics = diagnostics,
        historyOwner = watchHistory.domainOwner
    )
    internal val playback = PlaybackFeatureSession191()
    internal val dlna = DlnaFeatureSession191(diagnostics)
    internal val cast = CastFeatureSession191()
    internal val sources = SourceFeatureSession191(onSourceChanged, reachabilityProbe)

    override fun close() {
        // Stop producers before releasing screen-owned catalogue state.
        sources.close()
        dlna.close()
        cast.close()
        catalogue.closeSearch()
    }
}
