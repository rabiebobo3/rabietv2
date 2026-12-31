package com.rabie.tv2.features.catalogue.screen

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RefreshView156Test {
    @Test fun snapshotKeepsBrowsePositionAndSupportsImmutableCopies() {
        val original = RefreshView156("series", "Drama", "folder-2", listOf("root", "folder-2"), 7, true)

        assertEquals("series", original.mode)
        assertEquals("Drama", original.category)
        assertEquals("folder-2", original.pid)
        assertEquals(listOf("root", "folder-2"), original.parents)
        assertEquals(7, original.firstItem)
        assertTrue(original.focusedGroup)
        assertEquals(original, original.copy(firstItem = 7))
        assertFalse(original.copy(focusedGroup = false).focusedGroup)
    }
}
