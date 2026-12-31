package com.rabie.tv2.features.search

import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.search.CatalogueSearch191
import com.rabie.tv2.domain.search.SearchSession191

/**
 * Search feature orchestration boundary. It composes screen-owned favourites/history and the
 * shared catalogue/database snapshot, while Domain retains filtering and voice-match policy.
 */
class SearchFeatureCoordinator191<T : ChannelRecord>(
    session: SearchSession191,
    diagnostics: (Exception) -> Unit = {}
) {
    private val catalogueSearch = CatalogueSearch191<T>(session, diagnostics)

    fun source(
        mode: String,
        favorites: List<T>,
        history: List<T>,
        groups: Collection<List<T>>,
        database: List<T>
    ): List<T> = catalogueSearch.source(mode, favorites, history, groups, database)

    fun search(
        query: String,
        source: List<T>,
        voice: Boolean,
        current: () -> Boolean = { true },
        allow: (T) -> Boolean
    ): CatalogueSearch191.Decision<T> = catalogueSearch.search(query, source, voice, current, allow)
}
