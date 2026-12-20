package com.rabie.tv2.data.sources.m3u

import com.rabie.tv2.domain.sources.CancellablePlaylistDownloader191;
import java.io.File;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL
import java.io.InterruptedIOException
import java.util.concurrent.atomic.AtomicBoolean;

/** Network/file ownership isolated from Activity. No catalogue mutations or UI callbacks. */
class HttpPlaylistDownloader(
    private val cacheDirectory: File,
    private val openConnection: (String) -> HttpURLConnection,
    private val maxBytes: Long
) : CancellablePlaylistDownloader191 {
    /**
     * Source-compatible convenience constructor: keeps the injected connection as the
     * trailing lambda while retaining the production 128 MiB ceiling.
     */
    constructor(
        cacheDirectory: File,
        openConnection: (String) -> HttpURLConnection = { URL(it).openConnection() as HttpURLConnection }
    ) : this(cacheDirectory, openConnection, MAX_BYTES)
    private val cancelled = AtomicBoolean(false)
    private val connectionsLock = Any()
    private val activeConnections = java.util.Collections.newSetFromMap(
        java.util.IdentityHashMap<HttpURLConnection, Boolean>()
    )

    companion object { private const val MAX_BYTES = 128L * 1024 * 1024 }

    /** Interrupts a blocked connect/read when the owning source activation is revoked. */
    override fun cancel() {
        val connections = synchronized(connectionsLock) {
            cancelled.set(true)
            activeConnections.toList()
        }
        connections.forEach { it.disconnect() }
    }

    override fun download(url: String, checkCancelled: () -> Unit): File {
        var connection: HttpURLConnection? = null
        var outputFile: File? = null
        try {
            if (cancelled.get()) throw InterruptedIOException("Playlist download cancelled")
            connection = openConnection(url.trim())
            synchronized(connectionsLock) {
                if (cancelled.get()) throw InterruptedIOException("Playlist download cancelled")
                activeConnections.add(connection)
            }
            connection.connectTimeout = 15000
            connection.readTimeout = 25000
            connection.instanceFollowRedirects = true
            connection.setRequestProperty("Accept-Encoding", "identity")
            if (cancelled.get()) throw InterruptedIOException("Playlist download cancelled")
            if (connection.responseCode !in 200..299) throw IOException("HTTP " + connection.responseCode)
            val file = File.createTempFile("playlist135", ".m3u", cacheDirectory)
            outputFile = file
            connection.inputStream.use { input ->
                file.outputStream().use { output ->
                    val buffer = ByteArray(16384)
                    var total = 0L
                    while (true) {
                        if (cancelled.get()) throw InterruptedIOException("Playlist download cancelled")
                        checkCancelled()
                        val count = input.read(buffer)
                        if (cancelled.get()) throw InterruptedIOException("Playlist download cancelled")
                        checkCancelled()
                        if (count < 0) break
                        total += count
                        if (total > maxBytes) throw IOException("Playlist too large")
                        output.write(buffer, 0, count)
                    }
                }
            }
            return file
        } catch (error: Exception) {
            outputFile?.delete()
            throw error
        } finally {
            connection?.disconnect()
            synchronized(connectionsLock) { activeConnections.remove(connection) }
        }
    }
}
