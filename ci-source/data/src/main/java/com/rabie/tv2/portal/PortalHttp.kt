package com.rabie.tv2.portal

import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.Executor;

interface PortalHttp {
    /** Body reader is valid only inside success and is always closed by transport. */
    fun get(url: String, headers: Map<String, String>, success: (Int, Reader) -> Unit, failure: (String) -> Unit)
}

/** Runnable transport, no Android dependency or response-marker strings. Redirects are
 * surfaced, not automatically followed with credentials to another origin. */
class JvmPortalHttp(private val worker: Executor, private val timeoutMillis: Int = 15000) : PortalHttp {
    override fun get(url: String, headers: Map<String, String>, success: (Int, Reader) -> Unit, failure: (String) -> Unit) {
        worker.execute {
            var connection: HttpURLConnection? = null
            var delivered = false
            try {
                connection = URL(url).openConnection() as HttpURLConnection
                connection.instanceFollowRedirects = false
                connection.connectTimeout = timeoutMillis; connection.readTimeout = timeoutMillis
                connection.requestMethod = "GET"
                for ((key, value) in headers) connection.setRequestProperty(key, value)
                val status = connection.responseCode
                val stream = if (status in 200..299) connection.inputStream else connection.errorStream
                if (stream == null) {
                    delivered = true; success(status, java.io.StringReader(""))
                } else stream.bufferedReader(Charsets.UTF_8).use { reader -> delivered = true; success(status, reader) }
            } catch (_: Exception) {
                if (!delivered) failure("Portal transport failed")
            } finally { connection?.disconnect() }
        }
    }
}
