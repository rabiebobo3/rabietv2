package com.rabie.tv2.domain.sources

/** A single physical HTTP request cancellation handle; it owns no Android types. */
fun interface RequestCancellation191 {
    fun cancel()
}

/** Optional transport capability for actively interrupting an admitted request. */
interface CancellableTextRequestTransport : TextRequestTransport {
    fun getCancellable(
        url: String,
        onSuccess: (String) -> Unit,
        onError: (String?) -> Unit
    ): RequestCancellation191

    override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
        getCancellable(url, onSuccess, onError)
    }
}
