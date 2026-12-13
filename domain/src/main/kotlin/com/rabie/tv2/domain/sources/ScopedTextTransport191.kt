package com.rabie.tv2.domain.sources

/** Keeps the delegate's URL, threading, retry and header policies unchanged.
 * A single captured lease guards admission and both success/failure delivery. */
class ScopedTextTransport191(
    private val delegate: TextRequestTransport,
    private val current: () -> Boolean
) : TextRequestTransport {
    override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
        if (!current()) return
        delegate.get(url, { if (current()) onSuccess(it) }, { if (current()) onError(it) })
    }
}
