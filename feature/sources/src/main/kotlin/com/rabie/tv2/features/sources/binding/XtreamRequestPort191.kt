package com.rabie.tv2.features.sources.binding

import com.rabie.tv2.domain.sources.XtreamSessionState191

/** HTTP request workflow only; provider parsing is deliberately excluded. */
interface XtreamRequestPort191 {
    fun fetch(
        session: XtreamSessionState191, resources: XtreamRequestResources191, ttlMillis: Long,
        online: () -> Boolean, nowMillis: () -> Long, valid: () -> Boolean,
        encode: (String) -> String, action: String?, params: MutableMap<String, String>?,
        onSuccess: (String) -> Unit, onError: (String?) -> Unit
    )
}
