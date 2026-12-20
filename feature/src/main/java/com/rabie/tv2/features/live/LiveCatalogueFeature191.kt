package com.rabie.tv2.features.live

import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ChannelKind191

/** Live owns access to its catalogue partition; source adapters continue to own provider protocols. */
internal object LiveCatalogueFeature191 {
    const val MODE = "live"
    fun groups(store: CatalogueStore191<ChannelRecord>) = store.live
    fun accepts(item: ChannelRecord): Boolean = ChannelKind191.classify(item) == MODE
}
