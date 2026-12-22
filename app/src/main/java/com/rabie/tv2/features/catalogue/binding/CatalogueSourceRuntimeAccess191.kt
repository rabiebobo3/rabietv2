package com.rabie.tv2.features.catalogue.binding

import com.android.volley.RequestQueue
import com.rabie.tv2.domain.sources.RequestGenerations191

/** Catalogue-facing source request state required for refresh attribution and stale-request guards. */
internal interface CatalogueSourceRuntimeAccess191 {
    val requestQueue: RequestQueue
    val generations: RequestGenerations191
}
