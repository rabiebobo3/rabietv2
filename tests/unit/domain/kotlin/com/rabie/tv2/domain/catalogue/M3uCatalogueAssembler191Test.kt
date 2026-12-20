package com.rabie.tv2.domain.catalogue

import com.rabie.tv2.domain.model.ChannelRecord
import org.junit.Assert.*
import org.junit.Test

class M3uCatalogueAssembler191Test {
    @Test fun episodeCreatesStableSeriesAndSeasonFoldersAndKeepsEpisodeIdentity() {
        val store = CatalogueStore191<ChannelRecord>()
        val assembler = M3uCatalogueAssembler191(store, { false }, { false })
        val first = ChannelRecord().apply { n = "The Show S02E01"; g = "Series"; u = "https://a/1"; l = "logo" }
        val second = ChannelRecord().apply { n = "The Show S02E02"; g = "Series"; u = "https://a/2" }

        assembler.add(first)
        assembler.add(second)

        assertEquals(4, store.database.size)
        assertEquals(1, store.m3uSeriesFolders.size)
        assertEquals(1, store.m3uSeasonFolders.size)
        assertEquals("episode", first.streamType)
        assertEquals("episode", second.streamType)
        assertEquals(first.pid, second.pid)
        assertEquals("2", first.seasonId)
        assertEquals("The Show", store.m3uSeriesFolders.values.single().n)
        assertEquals("logo", store.m3uSeasonFolders.values.single().l)
        assertEquals(2, store.database.count { it.streamType == "episode" })
    }

    @Test fun explicitFoldersAndMovieLiveClassificationKeepLegacyBuckets() {
        val store = CatalogueStore191<ChannelRecord>()
        val assembler = M3uCatalogueAssembler191(store, { false }, { false })
        assembler.add(ChannelRecord().apply { n = "Series Folder"; g = "Series"; isF = "1"; id = "series-1" })
        assembler.add(ChannelRecord().apply { n = "Film"; g = "أفلام"; streamType = "movie" })
        assembler.add(ChannelRecord().apply { n = "Channel"; g = "News"; streamType = "live" })

        assertEquals(1, store.series["Series"]?.size)
        assertEquals(1, store.movie["أفلام"]?.size)
        assertEquals(1, store.live["News"]?.size)
        assertEquals("series-1", store.database.first().streamId)
    }

    @Test fun kidsPolicyRejectsOnlyItemsMarkedAdultAndClearPreservesStoreContainers() {
        val store = CatalogueStore191<ChannelRecord>()
        val originalDatabase = store.database
        val assembler = M3uCatalogueAssembler191(store, { true }, { it.n.contains("Adult") })
        assembler.add(ChannelRecord().apply { n = "Adult Film"; g = "Movies"; streamType = "movie" })
        assembler.add(ChannelRecord().apply { n = "Family Film"; g = "Movies"; streamType = "movie" })
        assertEquals(listOf("Family Film"), store.database.map { it.n })
        assembler.clearForLoad()
        assertSame(originalDatabase, store.database)
        assertTrue(store.database.isEmpty())
        assertTrue(store.movie.isEmpty())
        assertTrue(store.m3uSeriesFolders.isEmpty())
    }
}
