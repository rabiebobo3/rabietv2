package com.rabie.tv2.features.series

import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ChannelKind191

/** Series owns its catalogue partition; season/episode loading stays with provider adapters. */
internal object SeriesCatalogueFeature191 {
    const val MODE = "series"
    fun groups(store: CatalogueStore191<ChannelRecord>) = store.series
    fun accepts(item: ChannelRecord): Boolean = ChannelKind191.classify(item) == MODE
}
