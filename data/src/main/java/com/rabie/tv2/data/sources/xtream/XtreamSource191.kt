package com.rabie.tv2.data.sources.xtream

import com.rabie.tv2.domain.sources.TextRequestTransport;
import com.rabie.tv2.domain.sources.XtreamSessionState191;

/** Non-Android Xtream request binding. Cache references are captured at construction; URL
 * credentials and parameters are read lazily only when the unchanged API client requests them.
 * No queue ownership, retries, response policy, cancellation or clock changes here.
 */
class XtreamSource191(private val session: XtreamSessionState191,
    transport: TextRequestTransport, ttlMillis: Long, online: () -> Boolean,
    nowMillis: () -> Long, valid: () -> Boolean, private val encode: (String) -> String) {
    private val client = XtreamApiClient(transport,
        session.xtreamCache, session.xtreamCacheTime, ttlMillis, online, nowMillis, valid)

    fun fetch(action: String?, params: MutableMap<String, String>?,
        onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
        client.fetch({ session.buildApiUrl191(action, params, encode) }, onSuccess, onError)
    }
}
