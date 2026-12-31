package com.rabie.tv2.features.history.session

import com.rabie.tv2.domain.favorites.PersonalLibrary191
import com.rabie.tv2.domain.model.ChannelRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class WatchHistoryFeatureSession191Test {
    private fun channel(name: String, url: String) = ChannelRecord().also {
        it.n = name
        it.u = url
        it.g = "group"
    }

    @Test fun featureSessionsOwnSeparateStateAndPersistRecordedMutations() {
        var writes = 0
        val first = WatchHistoryFeatureSession191<ChannelRecord>(
            create = { ChannelRecord() }, persist = { writes++ }, now = { 191L }, limit = 2
        )
        val second = WatchHistoryFeatureSession191<ChannelRecord>(
            create = { ChannelRecord() }, persist = {}, now = { 292L }, limit = 2
        )

        first.record(channel("one", "url-one"))
        first.record(channel("two", "url-two"))
        first.record(channel("three", "url-three"))

        assertEquals(3, writes)
        assertEquals(listOf("three", "two"), first.items.map { it.n })
        assertEquals(listOf(191L, 191L), first.items.map { it.watchedAt })
        assertTrue(second.items.isEmpty())
        assertNotSame(first.domainOwner, second.domainOwner)
        assertNotSame(first.items, second.items)
    }

    @Test fun libraryCompatibilityViewSharesTheFeatureOwnedHistoryState() {
        var writes = 0
        val history = WatchHistoryFeatureSession191<ChannelRecord>(
            create = { ChannelRecord() }, persist = { writes++ }, now = { 777L }
        )
        val library = PersonalLibrary191<ChannelRecord>(
            create = { ChannelRecord() },
            saveFavs = {},
            saveWatchHistory = { error("injected owner must persist") },
            historyOwner = history.domainOwner
        )

        library.addToWatchHistory(channel("current", "url-current"))

        assertSame(history.items, library.watchHistory)
        assertEquals("current", library.watchHistory.single().n)
        assertEquals(777L, library.watchHistory.single().watchedAt)
        assertEquals(1, writes)
    }

    @Test fun restoringStoredSnapshotDoesNotWriteBack() {
        var writes = 0
        val history = WatchHistoryFeatureSession191<ChannelRecord>(
            create = { ChannelRecord() }, persist = { writes++ }
        )
        val restored = listOf(channel("persisted", "url-persisted"))

        history.restore(restored)

        assertEquals(listOf("persisted"), history.items.map { it.n })
        assertNotSame(restored, history.items)
        assertEquals(0, writes)
    }
}
