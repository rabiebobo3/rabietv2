package com.rabie.tv2.data.sources

import com.rabie.tv2.domain.sources.ServerReachabilityProbe191
import com.rabie.tv2.core.network.NetworkTimeouts191
import java.net.HttpURLConnection
import java.net.URL
import java.util.Collections
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/** JVM network adapter. One instance is owned by a screen composition. */
class HttpServerReachabilityProbe191 : ServerReachabilityProbe191 {
    private val closed = AtomicBoolean(false)
    private val executor = Executors.newFixedThreadPool(2) { task ->
        Thread(task, "rabie-server-probe").apply { isDaemon = true }
    }
    private val active = Collections.synchronizedSet(mutableSetOf<HttpURLConnection>())

    override fun probe(
        url: String,
        method: String,
        connectTimeoutMillis: Int,
        readTimeoutMillis: Int,
        callback: (Int?) -> Unit
    ) {
        if (closed.get()) return
        val safeMethod = if (method.equals("HEAD", true)) "HEAD" else "GET"
        val timeouts = NetworkTimeouts191.normalize(connectTimeoutMillis, readTimeoutMillis)
        try {
            executor.execute {
                var connection: HttpURLConnection? = null
                var result: Int? = null
                try {
                    if (!closed.get()) {
                        connection = URL(url).openConnection() as HttpURLConnection
                        connection.requestMethod = safeMethod
                        connection.connectTimeout = timeouts.connectMillis
                        connection.readTimeout = timeouts.readMillis
                        active.add(connection)
                        if (!closed.get()) result = connection.responseCode
                    }
                } catch (_: Exception) {
                    result = null
                } finally {
                    connection?.let { active.remove(it); try { it.disconnect() } catch (_: Exception) { } }
                }
                if (!closed.get()) try { callback(result) } catch (_: Exception) { }
            }
        } catch (_: java.util.concurrent.RejectedExecutionException) {
            // Screen teardown raced with submission; no callback is delivered.
        }
    }

    override fun close() {
        if (!closed.compareAndSet(false, true)) return
        synchronized(active) { active.toList().forEach { try { it.disconnect() } catch (_: Exception) { } }; active.clear() }
        executor.shutdownNow()
    }
}
