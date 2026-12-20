package com.rabie.tv2.core.common.contracts

import com.rabie.tv2.portal.*

/** Immutable screen input to the portal session; the runtime does not read an Activity. */
internal data class PortalScreenSnapshot191(val key: SessionKey, val token: String, val generation: Int)

/** Android dispatch and receiver delivery are supplied at the screen composition boundary. */
internal interface PortalScreenPort191 {
    fun snapshot(): PortalScreenSnapshot191?
    fun post(action: () -> Unit)
    fun renew(valid: () -> Boolean, done: (Boolean) -> Unit)
    fun deliver(destination: PlaybackDestination, control: String, media: ResolvedMedia,
                title: String, logo: String, kind: PortalMediaKind)
}
