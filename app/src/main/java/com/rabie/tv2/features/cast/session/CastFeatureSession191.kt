package com.rabie.tv2.features.cast.session

import com.rabie.tv2.features.cast.ui.CastSessionOwner191

/** Screen-scoped Cast SDK session and listener-registration owner. */
internal class CastFeatureSession191 {
    val sdk = CastSessionOwner191()
    fun close() = sdk.close()
}
