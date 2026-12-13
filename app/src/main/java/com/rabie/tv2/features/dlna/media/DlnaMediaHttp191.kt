package com.rabie.tv2.features.dlna.media

import com.rabie.tv2.portal.MediaRequestPolicy;
import java.net.HttpURLConnection;
import java.net.URL;
import com.rabie.tv2.features.dlna.live.DlnaProxyServer191

/** Redirect policy and connection lifecycle, independent of screen/session lookup. */
class DlnaMediaHttp191(
    private val connections: (String) -> HttpURLConnection = { URL(it).openConnection() as HttpURLConnection }
) {
    fun open(original: String, target: String, supplied: Map<String, String>): HttpURLConnection {
        var next = target
        repeat(9) { hop ->
            val headers = MediaRequestPolicy.headers(original, next, supplied)
            val connection = com.rabie.tv2.features.dlna.live.DlnaProxyServer191.track(connections(next))
            connection.instanceFollowRedirects = false
            connection.connectTimeout = 8000
            connection.readTimeout = 12000
            headers.forEach { (key, value) -> connection.setRequestProperty(key, value) }
            try {
                val code = connection.responseCode
                if (code !in setOf(301, 302, 303, 307, 308)) {
                    require(code in 200..299) { "Media HTTP $code" }
                    return connection
                }
                val location = connection.getHeaderField("Location") ?: error("Missing media redirect")
                require(hop < 8) { "Media redirect limit" }
                val redirected = URL(URL(next), location)
                require(!(URL(next).protocol.equals("https", true) && redirected.protocol.equals("http", true))) {
                    "TLS downgrade blocked"
                }
                next = redirected.toString()
            } catch (failure: Exception) {
                com.rabie.tv2.features.dlna.live.DlnaProxyServer191.release(connection)
                throw failure
            }
            com.rabie.tv2.features.dlna.live.DlnaProxyServer191.release(connection)
        }
        error("Media redirect limit")
    }
}
