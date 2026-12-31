package com.rabie.tv2.features.sources.binding

import com.rabie.tv2.domain.sources.SourceRequestCoordinator191
import com.rabie.tv2.domain.sources.TextRequestTransport

/** Host-owned request resources exposed to the Sources protocol workflow without Volley types. */
interface XtreamRequestResources191 {
    fun transport(): TextRequestTransport
    fun captureRequest(): SourceRequestCoordinator191.RequestLease
}
