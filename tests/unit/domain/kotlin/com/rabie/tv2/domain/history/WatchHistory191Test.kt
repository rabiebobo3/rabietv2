package com.rabie.tv2.domain.history

import com.rabie.tv2.domain.model.ChannelRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Test

class WatchHistory191Test {
    @Test fun recordCopiesLegacySnapshotMovesUrlToFrontAndPersistsOnce() {
        var persisted = 0
        val owner = WatchHistory191(::ChannelRecord, { persisted++ }, { 42L })
        val first = channel("same", "First").apply { resumePos = 999; isDeleted = true }
        val other = channel("other", "Other")
        val updated = channel("same", "Updated").apply { streamId = "sid" }
        owner.record(first)
        owner.record(other)
        owner.record(updated)

        assertEquals(listOf("Updated", "Other"), owner.items.map { it.n })
        assertEquals(42L, owner.items.first().watchedAt)
        assertEquals("sid", owner.items.first().streamId)
        assertEquals(0L, owner.items.first().resumePos)
        assertTrue(!owner.items.first().isDeleted)
        assertNotSame(updated, owner.items.first())
        assertEquals(3, persisted)
    }

    @Test fun missingUrlAndNullRecordAreIgnoredWithoutPersistence() {
        var persisted = 0
        val owner = WatchHistory191(::ChannelRecord, { persisted++ }, { 42L })
        owner.record(channel("", "No URL"))
        owner.record(null)
        assertTrue(owner.items.isEmpty())
        assertEquals(0, persisted)
    }

    @Test fun listIsNewestFirstAndBoundedAtLegacyLimit() {
        var persisted = 0
        val owner = WatchHistory191(::ChannelRecord, { persisted++ }, { 7L })
        repeat(WatchHistory191.DEFAULT_LIMIT + 4) { owner.record(channel("url-$it", "item-$it")) }

        assertEquals(WatchHistory191.DEFAULT_LIMIT, owner.items.size)
        assertEquals("item-103", owner.items.first().n)
        assertEquals("item-4", owner.items.last().n)
        assertEquals(WatchHistory191.DEFAULT_LIMIT + 4, persisted)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNonPositiveLimit() {
        WatchHistory191(::ChannelRecord, {}, { 0L }, 0)
    }

    private fun channel(url: String, name: String) = ChannelRecord().apply {
        u = url
        n = name
        g = "group"
        l = "logo"
        id = "id"
        pid = "parent"
        isF = "favorite"
        streamType = "movie"
        streamId = "stream"
        desc = "description"
        rating = "8"
        year = "2026"
        movieId = "movie"
        seasonId = "season"
        cmd = "command"
    }
}
