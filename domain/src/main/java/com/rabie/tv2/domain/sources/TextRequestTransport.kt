package com.rabie.tv2.domain.sources

/** Adapter preserves transport scheduling, response threading and cancellation ownership. */
interface TextRequestTransport {
    fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit)
}
