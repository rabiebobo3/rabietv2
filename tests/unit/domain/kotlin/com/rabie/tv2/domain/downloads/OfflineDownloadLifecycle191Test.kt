package com.rabie.tv2.domain.downloads

import org.junit.Assert.*
import org.junit.Test

class OfflineDownloadLifecycle191Test {
    private class FakePlatform : OfflineDownloadPlatform191 {
        var nextId = 40L
        val removed = mutableListOf<Long>()
        override fun enqueue(url: String, title: String, filename: String, headers: Map<String, String>) = nextId++
        override fun snapshots(ids: List<Long>) = ids.associateWith { OfflineDownloadSnapshot191(it, OfflineDownloadStatus191.RUNNING, 50, 100) }
        override fun remove(id: Long) { removed += id }
    }

    @Test fun onlyOneActiveOperationOwnsAKey() {
        val owner = OfflineDownloadOperationOwner191()
        val first = owner.begin("movie")!!
        assertNull(owner.begin("movie"))
        assertTrue(owner.owns(first))
        assertTrue(owner.finish(first))
        assertNotNull(owner.begin("movie"))
    }

    @Test fun invalidatedOperationCannotCommitAfterRemoval() {
        val platform = FakePlatform()
        val owner = OfflineDownloadOperationOwner191()
        val lifecycle = OfflineDownloadLifecycle191(platform, owner)
        val token = owner.begin("episode")!!
        lifecycle.cancel("episode")
        lifecycle.delete(9L)
        assertFalse(owner.owns(token))
        try {
            lifecycle.enqueue(token, "https://example.test/video.mp4", "Episode", "x.mp4", emptyMap())
            fail("stale operation should be rejected")
        } catch (_: IllegalStateException) { }
        assertEquals(listOf(9L), platform.removed)
    }

    @Test fun adapterSnapshotsExposePlatformNeutralProgress() {
        val snapshot = OfflineDownloadSnapshot191(7, OfflineDownloadStatus191.RUNNING, 25, 100)
        assertEquals(25, snapshot.progressPercent)
        assertEquals(OfflineDownloadFailure191.NONE, snapshot.failure)
    }

    @Test fun completionCannotReclaimInvalidatedOwnership() {
        val owner = OfflineDownloadOperationOwner191()
        val old = owner.begin("same-key")!!
        owner.invalidate("same-key")
        val fresh = owner.begin("same-key")!!
        assertFalse(owner.finish(old))
        assertTrue(owner.owns(fresh))
    }
}
