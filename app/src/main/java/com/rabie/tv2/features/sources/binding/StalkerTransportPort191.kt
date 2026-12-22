package com.rabie.tv2.features.sources.binding

import com.rabie.tv2.domain.sources.TextRequestTransport
import com.rabie.tv2.domain.sources.CancellableTextRequestTransport

/** HTTP transport creation contract at the Android composition boundary. */
internal interface StalkerTransportPort191 {
    fun transport(tag: Any, timeoutMillis: Int, headers: () -> Map<String, String>): TextRequestTransport
    fun catalogueTransport(tag: Any, timeoutMillis: Int, retries: Int, headers: () -> Map<String, String>): TextRequestTransport
    fun portalTransport(tag: Any, timeoutMillis: Int, headers: () -> Map<String, String>): TextRequestTransport
    fun cancellableTransport(tag: Any, timeoutMillis: Int, headers: () -> Map<String, String>): CancellableTextRequestTransport
}
