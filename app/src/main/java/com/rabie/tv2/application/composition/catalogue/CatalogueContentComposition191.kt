package com.rabie.tv2.application.composition.catalogue

import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.features.live.LiveCatalogueFeature191
import com.rabie.tv2.features.movies.MoviesCatalogueFeature191
import com.rabie.tv2.features.series.SeriesCatalogueFeature191

/** Shared screen dispatches to the content-specific owners without duplicating catalogue state. */
object CatalogueContentComposition191 {
    fun groups(mode: String, store: CatalogueStore191<ChannelRecord>) = when (mode) {
        MoviesCatalogueFeature191.MODE -> MoviesCatalogueFeature191.groups(store)
        SeriesCatalogueFeature191.MODE -> SeriesCatalogueFeature191.groups(store)
        else -> LiveCatalogueFeature191.groups(store)
    }

    fun isContentMode(mode: String): Boolean =
        mode == LiveCatalogueFeature191.MODE ||
            mode == MoviesCatalogueFeature191.MODE ||
            mode == SeriesCatalogueFeature191.MODE
}
