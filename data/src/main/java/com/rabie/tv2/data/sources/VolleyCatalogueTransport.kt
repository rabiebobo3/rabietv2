package com.rabie.tv2.data.sources

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.rabie.tv2.domain.sources.CancellableTextRequestTransport
import com.rabie.tv2.domain.sources.RequestCancellation191;
/** Keeps existing file-backed parsing dispatcher, request tag, headers and retry policy. */
class VolleyCatalogueTransport(
    private val queue: RequestQueue,
    private val tag: Any,
    private val timeoutMillis: Int = 300000,
    private val maxRetries: Int = 1,
    private val headerProvider: () -> Map<String, String> = {
        hashMapOf("Accept" to "application/json,text/javascript,*/*")
    }
) : CancellableTextRequestTransport {
    override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
        getCancellable(url, onSuccess, onError)
    }

    override fun getCancellable(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit): RequestCancellation191 {
        val request = object : CatalogueStringRequest(
            Request.Method.GET, url,
            Response.Listener { response -> onSuccess(response) },
            Response.ErrorListener { error -> onError(if (error != null) error.message else "Unknown error") }
        ) {
            override fun getHeaders(): Map<String, String> = headerProvider()
        }
        request.tag = tag
        request.retryPolicy = DefaultRetryPolicy(timeoutMillis, maxRetries, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)
        queue.add(request)
        return RequestCancellation191 { request.cancel() }
    }
}
