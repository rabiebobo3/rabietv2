package com.rabie.tv2.features.cast.session

/** Narrow lifecycle capability exported by Cast to its Android host. */
interface CastSessionAccess191 {
    val casting: Boolean
    val contextReady: Boolean
    val listenerReady: Boolean
    fun close()
}
