package com.rabie.tv2.portal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackContractTest {
    private val lease = SessionLease(SessionKey("source-a", "https://provider.example/portal.php", "00:11"), 7L)

    @Test fun mediaContractStripsCredentialsAcrossOriginsAndForbiddenHeaders() {
        val media = MediaContract.resolved(
            lease, 3L, PortalMediaKind.LIVE, "https://cdn.example/live.m3u8",
            mapOf("Authorization" to "Bearer secret", "Cookie" to "sid=secret", "Host" to "provider.example", "User-Agent" to "player"),
            900L
        )
        assertEquals(mapOf("User-Agent" to "player"), media.headers)
    }

    @Test fun trustedOriginPreservesCredentialsButRescueDoesNot() {
        val headers = mapOf("Authorization" to "Bearer secret", "Cookie" to "sid=secret", "Referer" to "https://provider.example/c/")
        val trusted = MediaContract.resolved(lease, 3L, PortalMediaKind.MOVIE,
            "https://provider.example/movie.mp4", headers, 900L)
        assertEquals(headers, trusted.headers)
        val rescue = MediaContract.resolved(lease, 3L, PortalMediaKind.MOVIE,
            "https://provider.example/movie.mp4", headers, 900L, rescue = true)
        assertTrue(rescue.headers.isEmpty())
    }

    @Test fun handoffRejectsStaleLeaseSelectionAndExpiredMedia() {
        var current = lease
        var selected = 3L
        var now = 10L
        var delivered = 0
        val handoff = PlaybackHandoff({ current }, { selected }, { now },
            mapOf(PlaybackDestination.CAST to PlaybackSink { delivered++ }))
        val media = MediaContract.resolved(lease, 3L, PortalMediaKind.LIVE,
            "https://provider.example/live.m3u8", emptyMap(), 20L)
        assertTrue(handoff.send(PlaybackDestination.CAST, media))
        assertEquals(1, delivered)
        selected++
        assertFalse(handoff.send(PlaybackDestination.CAST, media))
        selected--
        current = SessionLease(lease.key, lease.revision + 1)
        assertFalse(handoff.send(PlaybackDestination.CAST, media))
        current = lease
        now = 20L
        assertFalse(handoff.send(PlaybackDestination.CAST, media))
        assertEquals(1, delivered)
    }
}
