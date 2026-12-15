package com.rabie.tv2.features.offline.core

import java.net.HttpURLConnection
import java.net.URL
import com.rabie.tv2.domain.offline.OfflinePolicy148

/** Performs bounded HTTP validation before a request is handed to Android DownloadManager. */
internal object OfflineDownloadPreflight148 {
    data class Result(val extension: String, val expectedBytes: Long)

    private val allowedHeaders = setOf("user-agent", "referer", "origin", "cookie", "authorization", "accept")

    fun safeHeaders(headers: Map<String, String>): Map<String, String> =
        headers.filterKeys { it.lowercase(java.util.Locale.ROOT) in allowedHeaders }
            .filterValues { !it.contains('\r') && !it.contains('\n') }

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
            val range = connection.getHeaderField("Content-Range").orEmpty()
            val expected = if (code == HttpURLConnection.HTTP_PARTIAL) {
                range.substringAfterLast('/', "").toLongOrNull() ?: -1L
            } else {
                connection.getHeaderField("Content-Length")?.toLongOrNull() ?: -1L
            }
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
