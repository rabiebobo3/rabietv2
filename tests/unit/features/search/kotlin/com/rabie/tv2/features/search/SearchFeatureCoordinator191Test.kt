package com.rabie.tv2.features.search

import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.search.CatalogueSearch191
import com.rabie.tv2.domain.search.SearchSession191
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchFeatureCoordinator191Test {
    private fun record(name: String, parent: String? = "root") = ChannelRecord().also {
        it.n = name
        it.pid = parent
    }

    @Test fun favoritesAndHistoryModesUseOnlyTheirScreenOwnedRecords() {
        val favorites = listOf(record("Favorite"))
        val history = listOf(record("History"))
        val coordinator = SearchFeatureCoordinator191<ChannelRecord>(SearchSession191())

        assertSame(favorites, coordinator.source("fav", favorites, history, listOf(listOf(record("Group"))), listOf(record("DB"))))
        assertSame(history, coordinator.source("history", favorites, history, listOf(listOf(record("Group"))), listOf(record("DB"))))
    }

    @Test fun contentSearchCombinesGroupsThenOnlyNonRootDatabaseItems() {
        val groupItem = record("Group item")
        val child = record("Child item", "group-1")
        val root = record("Root item", "root")
        val coordinator = SearchFeatureCoordinator191<ChannelRecord>(SearchSession191())

        val source = coordinator.source("live", emptyList(), emptyList(), listOf(listOf(groupItem)), listOf(child, root, groupItem))

        assertEquals(listOf(groupItem, child), source)
    }

    @Test fun featureDelegatesFilteringAndCancellationToDomainPolicy() {
        val session = SearchSession191()
        val coordinator = SearchFeatureCoordinator191<ChannelRecord>(session)
        val records = listOf(record("Alpha"), record("Beta"))
        val result = coordinator.search("alp", records, voice = false, allow = { true })
        assertEquals(listOf(records[0]), result.matches)
        assertEquals(CatalogueSearch191.Notice.NONE, result.notice)

        val stale = coordinator.search("alp", records, voice = false, current = { false }, allow = { true })
        assertTrue(stale.matches.isEmpty())
        assertEquals(CatalogueSearch191.Notice.NONE, stale.notice)
    }
}
