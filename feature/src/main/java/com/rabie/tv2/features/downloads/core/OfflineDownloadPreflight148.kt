package com.rabie.tv2.features.downloads.core

import com.rabie.tv2.domain.downloads.OfflinePolicy148
import com.rabie.tv2.domain.downloads.OfflinePreflightPolicy191
import java.net.HttpURLConnection
import java.net.URL

/** Performs bounded HTTP validation before a request is handed to Android DownloadManager. */
internal object OfflineDownloadPreflight148 {
    data class Result(val extension: String, val expectedBytes: Long)

    fun safeHeaders(headers: Map<String, String>): Map<String, String> =
        OfflinePreflightPolicy191.safeHeaders(headers)

    fun inspect(url: String, headers: Map<String, String>): Result {
        require(OfflinePolicy148.http(url)) { "الرابط ليس ملف HTTP/HTTPS مباشرًا" }
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 15_000
        connection.readTimeout = 15_000
        connection.instanceFollowRedirects = true
        try {
            safeHeaders(headers).forEach { (name, value) -> connection.setRequestProperty(name, value) }
            connection.setRequestProperty("Range", "bytes=0-511")
            val code = connection.responseCode
            if (code != HttpURLConnection.HTTP_OK && code != HttpURLConnection.HTTP_PARTIAL) {
                throw java.io.IOException("رفض السيرفر طلب التنزيل (HTTP $code)")
            }
            val expected = OfflinePreflightPolicy191.expectedBytes(
                code,
                connection.getHeaderField("Content-Range"),
                connection.getHeaderField("Content-Length")
            )
            val sample = connection.inputStream.use { input ->
                val buffer = ByteArray(512)
                var count = 0
                while (count < buffer.size) {
                    val read = input.read(buffer, count, buffer.size - count)
                    if (read < 0) break
                    count += read
                }
                buffer.copyOf(count)
            }
            return Result(
                OfflinePolicy148.format(connection.url.toString(), connection.contentType.orEmpty(), sample),
                expected
            )
        } finally {
            connection.disconnect()
        }
    }
}
