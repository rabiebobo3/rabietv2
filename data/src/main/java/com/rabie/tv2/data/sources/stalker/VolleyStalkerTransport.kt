package com.rabie.tv2.data.sources.stalker

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.toolbox.StringRequest;
import com.rabie.tv2.domain.sources.CancellableTextRequestTransport
import com.rabie.tv2.domain.sources.RequestCancellation191;

/** Headers read lazily per Volley request as before; normal StringRequest delivery retained. */
class VolleyStalkerTransport(
    private val queue: RequestQueue,
    private val tag: Any,
    private val timeoutMillis: Int,
    private val headers: () -> Map<String, String>
) : CancellableTextRequestTransport {
    override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
        getCancellable(url, onSuccess, onError)
    }

    override fun getCancellable(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit): RequestCancellation191 {
        val request = object : StringRequest(Request.Method.GET, url,
            Response.Listener { onSuccess(it) }, Response.ErrorListener { onError(it?.message) }) {
            override fun getHeaders(): Map<String, String> = headers()
        }
        request.tag = tag
        request.retryPolicy = DefaultRetryPolicy(timeoutMillis, 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)
        queue.add(request)
        return RequestCancellation191 { request.cancel() }
    }
    companion object {
        /** Pure191 episode header policy. Invoke when headers are requested, not at session creation. */
        fun episodeHeaders191(baseHeaders: Map<String, String>, token: String, cookie: String,
                              basePath: String): Map<String, String> { var headers: MutableMap<String, String> = HashMap(baseHeaders); if (token != null && !token.isEmpty()) headers.put(      "Authorization"      ,       "Bearer "       + token); if (cookie != null && !cookie.isEmpty()) headers.put(      "Cookie"      , cookie); headers.put(      "Referer"      , basePath +       "/c/"      ); headers.put(      "X-User-Agent"      ,       "Model: MAG322; Link: Ethernet"      ); headers.put(      "User-Agent"      ,       "Mozilla/5.0 (QtEmbedded; Linux; C)"      ); headers.put(      "Accept"      ,       "*/*"      ); return headers; }
    }
}
