package com.rabie.tv2.application

import com.android.volley.RequestQueue
import com.rabie.tv2.domain.sources.RequestGenerations191
import com.rabie.tv2.portal.PlaybackDestination

/** Narrow app-composition port for request identity and source playback handoff.
 * Feature consumers depend on these operations, not the Sources implementation or its owner.
 */
internal interface SourceRequestAccess191 {
    val requestQueue: RequestQueue
    val requestTag: Any
    val generations: RequestGenerations191
    fun handoffKnown191(url: String, destination: PlaybackDestination, control: String = ""): Boolean
    fun headersFor191(url: String): Map<String, String>?
}
