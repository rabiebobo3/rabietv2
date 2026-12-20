package com.rabie.tv2.domain.catalogue

import com.rabie.tv2.domain.model.ChannelRecord
import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogueNameCleaning191Test {
    @Test fun sharedRecordAcrossCollectionsIsNormalizedOnlyOnce() {
        val shared = ChannelRecord().also { it.n = "  #ARABIC News  " }
        val second = ChannelRecord().also { it.n = "  #Sports  " }
        val calls = ArrayList<String>()
        val pass = CatalogueNameCleaning191()
        val normalize: (String) -> String = { value -> calls.add(value); value.trim().removePrefix("#") }

        assertEquals(1, pass.clean(listOf(shared), normalize))
        assertEquals(1, pass.clean(listOf(shared, second), normalize))
        assertEquals(listOf("  #ARABIC News  ", "  #Sports  "), calls)
        assertEquals("ARABIC News", shared.n)
        assertEquals("Sports", second.n)
    }

    @Test fun separatePassesCanRevisitSameRecord() {
        val record = ChannelRecord().also { it.n = "#News" }
        assertEquals(1, CatalogueNameCleaning191().clean(listOf(record)) { it.removePrefix("#") })
        assertEquals(1, CatalogueNameCleaning191().clean(listOf(record)) { it + "!" })
        assertEquals("News!", record.n)
    }

    @Test fun distinctRecordsAreNotCollapsedByValueEquality() {
        val first = object : ChannelRecord() {
            override fun equals(other: Any?) = other is ChannelRecord
            override fun hashCode() = 1
        }.also { it.n = "#First" }
        val second = object : ChannelRecord() {
            override fun equals(other: Any?) = other is ChannelRecord
            override fun hashCode() = 1
        }.also { it.n = "#Second" }
        val calls = ArrayList<String>()

        val changed = CatalogueNameCleaning191().clean(listOf(first, second)) {
            calls.add(it)
            it.removePrefix("#")
        }

        assertEquals(2, changed)
        assertEquals(listOf("#First", "#Second"), calls)
        assertEquals("First", first.n)
        assertEquals("Second", second.n)
    }

    @Test fun unchangedNamesAreNotCountedAsChanges() {
        val record = ChannelRecord().also { it.n = "News" }
        assertEquals(0, CatalogueNameCleaning191().clean(listOf(record)) { it })
    }
}
