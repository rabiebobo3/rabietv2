package com.rabie.tv2.features.sources.binding

import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.sources.CatalogueReplySource191
import com.rabie.tv2.domain.sources.XtreamSessionState191

/** Category and catalogue-entry decoding workflow. */
internal interface XtreamCataloguePort191 {
    fun categoryResponse(kind: String, response: String?, session: XtreamSessionState191,
        catalogue: CatalogueStore191<ChannelRecord>, replySource: CatalogueReplySource191,
        allow: (ChannelRecord) -> Boolean)
    fun entryResponse(kind: String, response: String?, session: XtreamSessionState191,
        catalogue: CatalogueStore191<ChannelRecord>, replySource: CatalogueReplySource191,
        allow: (ChannelRecord) -> Boolean)
}
