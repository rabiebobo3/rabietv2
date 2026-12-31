package com.rabie.tv2.domain.home

import org.junit.Assert.*;
import org.junit.Test;

class HomeRowsPolicy191Test {
    data class Item(val category: String, val index: Int)
    private val live = (0..20).map { Item("sport", it) }
    private val catalogue = linkedMapOf("series" to listOf(Item("drama", 1)), "live" to live, "movie" to emptyList())
    @Test fun defaultsFollowFeatureOrderNotMapOrder() {
        val rows = HomeRowsPolicy191.select(catalogue, emptySet()) { it.category }
        assertEquals(listOf("live", "series"), rows.map { it.mode }); assertEquals(21, rows.first().items.size)
    }
    @Test fun pinsAreLimitedTo15WithoutReorderingItems() {
        val rows = HomeRowsPolicy191.select(catalogue, setOf("live|sport")) { it.category }
        assertEquals(15, rows.single().items.size); assertEquals((0..14).toList(), rows.single().items.map { it.index })
        assertEquals("📌 sport", rows.single().title)
    }
    @Test fun unmatchedPinsFallBackToDefaults() {
        val rows = HomeRowsPolicy191.select(catalogue, setOf("live|missing")) { it.category }
        assertEquals(listOf("live", "series"), rows.map { it.mode })
    }
    @Test fun someMatchedPinsDoNotAddUnpinnedDefaults() {
        val rows = HomeRowsPolicy191.select(catalogue, setOf("series|drama", "live|missing")) { it.category }
        assertEquals(listOf("series"), rows.map { it.mode })
    }
    @Test fun fallbackPinsUsedOnlyWhenSetIsEmpty() {
        assertEquals(setOf("live|a", "movie|b"), HomeRowsPolicy191.picks(emptySet(), " live|a, ,movie|b "))
        assertEquals(setOf("series|c"), HomeRowsPolicy191.picks(setOf("series|c"), "live|a"))
    }
    @Test fun emptyCatalogueHasNoRows() { assertTrue(HomeRowsPolicy191.select(emptyMap<String,List<Item>>(), emptySet()) { it.category }.isEmpty()) }
    @Test fun picksDoesNotMutatePreferenceSet() { val original = hashSetOf("live|a"); HomeRowsPolicy191.picks(original, "").clear(); assertEquals(setOf("live|a"), original) }
}
