package com.rabie.tv2.domain.catalogue

import com.rabie.tv2.domain.model.ChannelRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogueLookupPolicy191Test {
    @Test fun folderFlagShortCircuitsLazyChildLookupAndOtherwiseUsesChildren() {
        var reads = 0
        val hasChildren = { reads++; true }

        assertTrue(CatalogueLookupPolicy191.isFolderNode("1", hasChildren))
        assertEquals(0, reads)
        assertTrue(CatalogueLookupPolicy191.isFolderNode("0", hasChildren))
        assertEquals(1, reads)
        assertFalse(CatalogueLookupPolicy191.isFolderNode("true") { reads++; false })
        assertEquals(2, reads)
    }

    @Test fun childLookupRejectsEmptyIdAndFindsMatchingParentInSnapshotOrder() {
        val child = ChannelRecord().apply { id = "child"; pid = "folder" }
        var reads = 0
        val snapshot = { reads++; listOf(child) }

        assertFalse(CatalogueLookupPolicy191.hasChildren(null, snapshot))
        assertFalse(CatalogueLookupPolicy191.hasChildren("", snapshot))
        assertEquals(0, reads)
        assertTrue(CatalogueLookupPolicy191.hasChildren("folder", snapshot))
        assertEquals(1, reads)
    }

    @Test fun idLookupRejectsEmptyAndReturnsFirstMatchingRecord() {
        val first = ChannelRecord().apply { id = "same" }
        val second = ChannelRecord().apply { id = "same" }
        val database = mutableListOf(first, second)
        var reads = 0
        val snapshot = { reads++; database.toList() }

        assertNull(CatalogueLookupPolicy191.findById("", database) { snapshot() })
        assertEquals(0, reads)
        assertSame(first, CatalogueLookupPolicy191.findById("same", database) { snapshot() })
        assertEquals(1, reads)
    }

    @Test fun categoryLookupKeepsFirstExactNameMatch() {
        val categories = linkedMapOf("one" to "Drama", "two" to "Drama")

        assertNull(CatalogueLookupPolicy191.findCategoryId(categories, "drama"))
        assertTrue(CatalogueLookupPolicy191.findCategoryId(categories, "Drama") == "one")
    }

    @Test fun savedCategoryIsUsedOnlyWhenStillAvailableOtherwiseFirstGroupWins() {
        val groups = listOf("Live", "Cinema")

        assertEquals("Cinema", CatalogueLookupPolicy191.selectCategory(groups, "Cinema"))
        assertEquals("Live", CatalogueLookupPolicy191.selectCategory(groups, "Removed"))
        assertEquals("Live", CatalogueLookupPolicy191.selectCategory(groups, ""))
        assertNull(CatalogueLookupPolicy191.selectCategory(emptyList(), null))
    }
}
