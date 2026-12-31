package com.rabie.tv2.features.catalogue.cache

/** Time-to-live values owned by Catalogue rather than Main's shared statics. */
object CatalogueCachePolicy191 {
    const val SMART_CACHE_TTL_MILLIS = 6 * 60 * 60 * 1000L
    const val LINK_CACHE_TTL_MILLIS = 2 * 60 * 60 * 1000L
    const val LIVE_LINK_TTL_MILLIS = 5 * 60 * 1000L

    fun linkTtlMillis(cacheKey: String): Long =
        if (cacheKey.startsWith("lv:")) LIVE_LINK_TTL_MILLIS else LINK_CACHE_TTL_MILLIS

    fun isExpired(nowMillis: Long, storedAtMillis: Long, ttlMillis: Long): Boolean =
        nowMillis - storedAtMillis > ttlMillis
}
