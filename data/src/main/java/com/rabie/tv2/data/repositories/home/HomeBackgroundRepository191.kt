package com.rabie.tv2.data.repositories.home

import android.util.Base64;
import java.io.File;
import java.net.HttpURLConnection;
import java.net.URL;
/** Disk/network ownership for the optional home backgrounds, independent of any Activity. */
class HomeBackgroundRepository191(private val directory: File, private val endpoint: String,
                                   private val diagnostic: (Exception) -> Unit) {
    fun file(index: Int) = File(directory, "bg_$index.jpg")
    fun download(onChanged: () -> Unit) {
        for (index in 1..3) {
            var connection: HttpURLConnection? = null
            try {
                val destination = file(index)
                if (destination.exists() && destination.length() > 1000) continue
                connection = URL(endpoint + index + ".json").openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 8000; connection.readTimeout = 10000
                if (connection.responseCode != 200) continue
                var encoded = connection.inputStream.bufferedReader().use { it.readText() }.trim()
                if (encoded.startsWith("\"")) encoded = encoded.substring(1)
                if (encoded.endsWith("\"")) encoded = encoded.substring(0, encoded.length - 1)
                val data = Base64.decode(encoded, Base64.NO_WRAP)
                if (data.size > 1000) {
                    val temporary = File(directory, "bg_$index.tmp")
                    temporary.outputStream().use { it.write(data) }
                    if (destination.exists()) destination.delete()
                    temporary.renameTo(destination)
                    onChanged()
                }
            } catch (error: Exception) { diagnostic(error) }
            finally { try { connection?.disconnect() } catch (error: Exception) { diagnostic(error) } }
        }
    }
}
