package com.rabie.tv2.features.dlna.media

import com.rabie.tv2.domain.dlna.DlnaMediaRedirectPolicy191
import com.rabie.tv2.features.dlna.live.DlnaProxyServer191
import com.rabie.tv2.portal.MediaRequestPolicy
import java.net.HttpURLConnection
import java.net.URL

/** Redirect policy and connection lifecycle, independent of screen/session lookup. */
class DlnaMediaHttp191(
    private val connections: (String) -> HttpURLConnection = { URL(it).openConnection() as HttpURLConnection }
) {
    fun open(original: String, target: String, supplied: Map<String, String>): HttpURLConnection {
        var next = target
        repeat(DlnaMediaRedirectPolicy191.MAX_HOPS + 1) { hop ->
            val headers = MediaRequestPolicy.headers(original, next, supplied)
            val connection = DlnaProxyServer191.track(connections(next))
            connection.instanceFollowRedirects = false
            connection.connectTimeout = 8000
            connection.readTimeout = 12000
            headers.forEach { (key, value) -> connection.setRequestProperty(key, value) }
            try {
                val code = connection.responseCode
                if (!DlnaMediaRedirectPolicy191.isRedirect(code)) {
                    DlnaMediaRedirectPolicy191.requireSuccess(code)
                    return connection
                }
                next = DlnaMediaRedirectPolicy191.nextLocation(next, connection.getHeaderField("Location"), hop)
            } catch (failure: Exception) {
                DlnaProxyServer191.release(connection)
                throw failure
            }
            DlnaProxyServer191.release(connection)
        }
        error("Media redirect limit")
    }
}
