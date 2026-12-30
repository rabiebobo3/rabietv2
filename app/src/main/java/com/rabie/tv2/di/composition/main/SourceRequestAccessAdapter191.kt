package com.rabie.tv2.di.composition.main

import com.rabie.tv2.application.SourceRequestAccess191
import com.rabie.tv2.portal.PlaybackDestination
import com.rabie.tv2.domain.sources.RequestGenerations191
import com.rabie.tv2.features.sources.servers.SourceRequests191

/** Host-neutral compatibility surface over the Sources-owned request resource session. */
internal class SourceRequestAccessAdapter191(
    private val requests: SourceRequests191
) : SourceRequestAccess191 {
    override val requestQueue get() = requests.requestQueue
    override val requestTag get() = requests.requestTag
    override val generations: RequestGenerations191 get() = requests.generations
    override fun handoffKnown191(url: String, destination: PlaybackDestination, control: String): Boolean =
        requests.handoffKnown191(url, destination, control)
    override fun headersFor191(url: String): Map<String, String>? = requests.headersFor191(url)
}
