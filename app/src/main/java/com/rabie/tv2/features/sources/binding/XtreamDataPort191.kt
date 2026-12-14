package com.rabie.tv2.features.sources.binding

import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.sources.CatalogueReplySource191
import com.rabie.tv2.domain.sources.XtreamSessionState191

/** Compatibility aggregate retained at the composition boundary. */
internal interface XtreamDataPort191 : XtreamRequestPort191, XtreamCataloguePort191, XtreamEpisodePort191
