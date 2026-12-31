package com.rabie.tv2.domain.downloads

import java.util.Locale

/**
 * Pure-JVM HTTP preflight header sanitization and content-length resolution policy
 * extracted from OfflineDownloadPreflight148 (continuation 88).
 */
object OfflinePreflightPolicy191 {
    private val allowedHeaders = setOf("user-agent", "referer", "origin", "cookie", "authorization", "accept")

    fun safeHeaders(headers: Map<String, String>): Map<String, String> =
        headers.filterKeys { it.lowercase(Locale.ROOT) in allowedHeaders }
            .filterValues { !it.contains('\r') && !it.contains('\n') }

    fun expectedBytes(httpCode: Int, contentRange: String?, contentLength: String?): Long =
        if (httpCode == 206) {
            contentRange.orEmpty().substringAfterLast('/', "").toLongOrNull() ?: -1L
        } else {
            contentLength?.toLongOrNull() ?: -1L
        }
}
