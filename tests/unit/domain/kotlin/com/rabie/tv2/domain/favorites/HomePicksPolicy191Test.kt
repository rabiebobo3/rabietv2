package com.rabie.tv2.domain.favorites

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomePicksPolicy191Test {
    @Test
    fun keyAndContainsPreserveModePipeCategoryContract() {
        assertEquals("live|Sports", HomePicksPolicy191.key("live", "Sports"))
        assertTrue(HomePicksPolicy191.contains(setOf("live|Sports"), "live", "Sports"))
        assertFalse(HomePicksPolicy191.contains(setOf("live|Sports"), "movie", "Sports"))
    }

    @Test
    fun toggleAddsAndRemovesWhileProducingJoinedCsv() {
        val first = HomePicksPolicy191.toggle(emptySet(), "live", "News")
        assertTrue(first.added)
        assertEquals(setOf("live|News"), first.updated)
        assertEquals("live|News", first.joinedCsv)

        val second = HomePicksPolicy191.toggle(first.updated, "live", "News")
        assertFalse(second.added)
        assertTrue(second.updated.isEmpty())
        assertEquals("", second.joinedCsv)
    }
}
