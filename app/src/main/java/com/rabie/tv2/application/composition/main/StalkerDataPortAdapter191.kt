package com.rabie.tv2.application.composition.main

import com.rabie.tv2.features.sources.binding.*
import com.rabie.tv2.features.sources.servers.SourceRequests191

/** Compatibility facade. Each Stalker data responsibility is owned by a focused adapter. */
internal class StalkerDataPortAdapter191(private val requests: SourceRequests191) :
    StalkerDataPort191,
    StalkerTransportPort191 by StalkerHttpTransportAdapter191(requests),
    StalkerSessionDataPort191 by StalkerSessionDecoderAdapter191(),
    StalkerCatalogueDataPort191 by StalkerCatalogueDataAdapter191(),
    StalkerSeriesDataPort191 by StalkerSeriesDataAdapter191()
