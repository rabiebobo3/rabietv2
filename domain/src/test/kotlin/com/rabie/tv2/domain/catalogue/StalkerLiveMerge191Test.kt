package com.rabie.tv2.domain.catalogue

import com.rabie.tv2.domain.model.ChannelRecord
import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import kotlin.concurrent.thread

class StalkerLiveMerge191Test {
    private fun ch(id: String, group: String = "G") = ChannelRecord().apply {
        this.id = id; g = group; pid = "root"; streamType = "live"; isF = "0"
    }
    @Test fun earlierAndLateGroupEntriesAreNotDuplicatedOrReplaced() {
        val store = CatalogueStore191<ChannelRecord>(); val existing = ch("1").apply { n = "user-visible"; isDeleted = true }
        store.database.add(existing); store.live["G"] = arrayListOf(existing)
        val merge = StalkerLiveMerge191(store, { true }, { false })
        assertFalse(merge.accept(ch("1"))); assertSame(existing, store.database[0])
        val groupEntry = ch("2")
        synchronized(store.database) { store.database.add(groupEntry); store.live.getValue("G").add(groupEntry) }
        assertFalse(merge.accept(ch("2"))); assertTrue(merge.accept(ch("3")))
        assertEquals(listOf("1", "2", "3"), store.database.map { it.id }); assertTrue(existing.isDeleted)
        assertEquals(3, store.live.getValue("G").size)
    }
    @Test fun hiddenEntriesAndRevokedSourcesAreNotInserted() {
        val store = CatalogueStore191<ChannelRecord>(); var current = true
        val merge = StalkerLiveMerge191(store, { current }, { it.id == "hidden" || it.g == "Hidden group" })
        assertFalse(merge.accept(ch("hidden"))); assertFalse(merge.accept(ch("x", "Hidden group")))
        current = false; assertFalse(merge.accept(ch("new"))); assertTrue(store.database.isEmpty())
    }
    @Test fun sameIdInDifferentGroupsRemainsDistinct() {
        val store = CatalogueStore191<ChannelRecord>(); val merge = StalkerLiveMerge191(store, { true }, { false })
        assertTrue(merge.accept(ch("1", "A"))); assertTrue(merge.accept(ch("1", "B"))); assertEquals(2, store.database.size)
    }
    @Test fun concurrentGroupAndSnapshotUseDatabaseLockAndDoNotDuplicate() {
        val store = CatalogueStore191<ChannelRecord>(); val merge = StalkerLiveMerge191(store, { true }, { false })
        val start = CountDownLatch(1)
        val group = thread { start.await(); synchronized(store.database) {
            if (store.database.none { it.id == "1" && it.g == "G" }) {
                val item = ch("1"); store.database.add(item)
                synchronized(store.live) { store.live.getOrPut("G") { arrayListOf() }.add(item) }
            }
        } }
        val snapshot = thread { start.await(); merge.accept(ch("1")) }
        start.countDown(); group.join(); snapshot.join()
        assertEquals(1, store.database.size); assertEquals(1, store.live.getValue("G").size)
    }
}
