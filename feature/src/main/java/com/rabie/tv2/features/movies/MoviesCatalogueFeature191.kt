package com.rabie.tv2.features.movies

import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ChannelKind191

/** Movie catalogue ownership: grouping is shared, while provider parsing stays in source adapters. */
internal object MoviesCatalogueFeature191 {
    const val MODE = "movie"
    fun groups(store: CatalogueStore191<ChannelRecord>) = store.movie
    fun accepts(item: ChannelRecord): Boolean = ChannelKind191.classify(item) == MODE
}
