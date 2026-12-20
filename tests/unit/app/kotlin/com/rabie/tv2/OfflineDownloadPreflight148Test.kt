package com.rabie.tv2

import com.rabie.tv2.features.downloads.core.OfflineDownloadPreflight148
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineDownloadPreflight148Test {
    @Test fun keepsOnlySupportedRequestHeaders() {
        val safe = OfflineDownloadPreflight148.safeHeaders(
            mapOf("User-Agent" to "RabieTV", "Cookie" to "sid=abc", "X-Injected" to "ignored")
        )
        assertEquals(mapOf("User-Agent" to "RabieTV", "Cookie" to "sid=abc"), safe)
    }

    @Test fun rejectsHeaderLineInjection() {
        val safe = OfflineDownloadPreflight148.safeHeaders(
            mapOf("Referer" to "https://example.org\r\nX-Evil: yes", "Accept" to "video/*")
        )
        assertFalse(safe.containsKey("Referer"))
        assertTrue(safe.containsKey("Accept"))
    }
}
