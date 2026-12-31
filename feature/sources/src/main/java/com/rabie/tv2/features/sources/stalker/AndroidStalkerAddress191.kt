package com.rabie.tv2.features.sources.stalker

import android.net.Uri
import com.rabie.tv2.domain.sources.StalkerPortalEndpoint

/** Android URI adapter owned by Sources; parsing/normalization policy remains in Domain. */
fun parseStalkerAddress191(input: String): StalkerPortalEndpoint.Address {
    val uri = Uri.parse(input)
    return object : StalkerPortalEndpoint.Address {
        override val host: String? get() = uri.host
        override val port: Int get() = uri.port
        override val scheme: String? get() = uri.scheme
        override val path: String? get() = uri.path
        override fun queryParameter(name: String): String? = uri.getQueryParameter(name)
    }
}
