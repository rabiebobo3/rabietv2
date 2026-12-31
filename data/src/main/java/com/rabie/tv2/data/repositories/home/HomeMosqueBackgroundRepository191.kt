package com.rabie.tv2.data.repositories.home

import android.util.Base64
import java.io.ByteArrayInputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.GZIPInputStream

/** Network and disk ownership for the optional mosque background used by Home prayer UI. */
class HomeMosqueBackgroundRepository191(
    private val directory: File,
    private val endpoint: String,
    private val diagnostic: (Exception) -> Unit
) {
    private val destination get() = File(directory, "mosque_bg.jpg")

    fun cachedFile(): File? = destination.takeIf { it.exists() && it.length() > 0 }

    fun load(): File? {
        if (destination.exists() && destination.length() > 0) return destination
        var connection: HttpURLConnection? = null
        val temporary = File(directory, "mosque_bg.jpg.tmp")
        return try {
            connection = URL(endpoint).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 8000
            connection.readTimeout = 10000
            if (connection.responseCode != HttpURLConnection.HTTP_OK) return null

            var encoded = connection.inputStream.bufferedReader().use { it.readText() }.trim()
            if (encoded.startsWith("\"")) encoded = encoded.substring(1)
            if (encoded.endsWith("\"")) encoded = encoded.substring(0, encoded.length - 1)
            val compressed = Base64.decode(encoded, Base64.NO_WRAP)
            GZIPInputStream(ByteArrayInputStream(compressed)).use { input ->
                temporary.outputStream().use { output -> input.copyTo(output, 16 * 1024) }
            }
            if (temporary.length() == 0L) {
                temporary.delete()
                null
            } else {
                if (destination.exists()) destination.delete()
                if (temporary.renameTo(destination)) destination else null
            }
        } catch (error: Exception) {
            temporary.delete()
            diagnostic(error)
            null
        } finally {
            try { connection?.disconnect() } catch (error: Exception) { diagnostic(error) }
        }
    }
}
