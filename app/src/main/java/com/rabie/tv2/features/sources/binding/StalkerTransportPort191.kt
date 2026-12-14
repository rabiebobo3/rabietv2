package com.rabie.tv2.features.sources.binding

import com.android.volley.RequestQueue
import com.rabie.tv2.domain.sources.TextRequestTransport

/** HTTP transport creation contract at the Android composition boundary. */
internal interface StalkerTransportPort191 {
    fun transport(queue: RequestQueue, tag: Any, timeoutMillis: Int, headers: () -> Map<String, String>): TextRequestTransport
    fun catalogueTransport(queue: RequestQueue, tag: Any, timeoutMillis: Int, retries: Int, headers: () -> Map<String, String>): TextRequestTransport
}

