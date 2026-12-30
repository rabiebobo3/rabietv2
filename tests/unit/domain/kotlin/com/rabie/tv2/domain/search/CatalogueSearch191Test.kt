package com.rabie.tv2.domain.search

import com.rabie.tv2.domain.model.ChannelRecord;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.domain.sources.*
class CatalogueSearch191Test {
    private val search = CatalogueSearch191<ChannelRecord>(SearchSession191())
    private fun ch(name: String, group: String = "") = ChannelRecord().apply { n = name; g = group; pid = "root" }
    @Test fun favoritesAndHistoryRetainTheirDirectSources() {
        val fav = arrayListOf(ch("fav")); val history = arrayListOf(ch("history"))
        assertSame(fav, search.source("fav", fav, history, emptyList(), emptyList()))
        assertSame(history, search.source("history", fav, history, emptyList(), emptyList()))
    }
    @Test fun nestedEntriesAreAddedOnceInExistingOrder() {
        val first = ch("one"); val child = ch("child").apply { pid = "folder" }; val root = ch("root")
        assertEquals(listOf(first, child), search.source("live", emptyList(), emptyList(), listOf(listOf(first, child)), listOf(child, root)))
    }
    @Test fun arabicTokensCanMatchInDifferentOrderAndGroupMatchesRemain() {
        val name = ch("قناة الرياضة الجزائرية"); val group = ch("other", "الرياضة الجزائرية")
        assertEquals(listOf(name), search.search("الجزائرية قناة", listOf(name, group), false) { true }.matches)
        assertEquals(listOf(name, group), search.search("الرياضة", listOf(name, group), false) { true }.matches)
    }
    @Test fun deletedAndDisallowedAreNeverReturnedOrVoicePicked() {
        val deleted = ch("sport").apply { isDeleted = true }; val blocked = ch("sport")
        val result = search.search("sport", listOf(deleted, blocked), true) { false }
        assertTrue(result.matches.isEmpty()); assertNull(result.pick)
    }
    @Test fun normalSearchNeverSchedulesVoiceActions() {
        val result = search.search("sport", listOf(ch("sport")), false) { true }
        assertEquals(CatalogueSearch191.Notice.NONE, result.notice); assertNull(result.clearAfter); assertNull(result.pick)
    }
    @Test fun exactVoiceMatchWinsOverOtherContainsMatches() {
        val near = ch("sport hd"); val exact = ch("sport")
        val result = search.search("sport", listOf(near, exact), true) { true }
        assertSame(exact, result.pick); assertEquals(900L, result.clearAfter)
    }
    @Test fun uniquePrefixIsPickedButAmbiguousPrefixesAreNot() {
        val first = ch("sport hd"); val second = ch("news sport")
        assertSame(first, search.search("sport", listOf(first, second), true) { true }.pick)
        val result = search.search("sport", listOf(first, ch("sport two")), true) { true }
        assertNull(result.pick); assertEquals(CatalogueSearch191.Notice.CHOOSE, result.notice); assertNull(result.clearAfter)
    }
    @Test fun phoneticFallbackRetainsBestMatchAndClearTiming() {
        val channel = ch("sbwrt")
        val result = search.search("سبورت", listOf(channel), true) { true }
        assertTrue(result.matches.isEmpty()); assertSame(channel, result.pick); assertEquals(900L, result.clearAfter)
    }
    @Test fun missingVoiceResultKeeps1600MillisecondClear() {
        val result = search.search("absent", listOf(ch("zzz")), true) { true }
        assertEquals(CatalogueSearch191.Notice.NOT_FOUND, result.notice); assertEquals(1600L, result.clearAfter)
    }
    @Test fun invalidatedGenerationStopsDuringCatalogueTraversalWithoutReturningPartialResults() {
        val first = ch("sport one")
        val second = ch("sport two")
        var current = true
        val result = search.search("sport", listOf(first, second), false, { current }) { item ->
            if (item === first) current = false
            true
        }
        assertTrue(result.matches.isEmpty())
        assertEquals(CatalogueSearch191.Notice.NONE, result.notice)
    }

    @Test fun invalidatedVoiceGenerationStopsDuringSuggestionScoring() {
        val first = ch("zzz")
        val second = ch("yyy")
        var current = true
        val result = search.search("سبورت", listOf(first, second), true, { current }) { item ->
            if (item === first) current = false
            true
        }
        assertTrue(result.matches.isEmpty())
        assertNull(result.pick)
        assertNull(result.suggestions)
    }

}
