package com.rabie.tv2.domain.catalogue

import com.rabie.tv2.domain.model.ChannelRecord
import org.junit.Assert.*
import org.junit.Test
import java.io.BufferedReader
import java.io.StringReader

class M3uCatalogueImport191Test {
    private fun reader(value: String) = BufferedReader(StringReader(value))

    @Test fun importsRecordsThroughAssemblerAndKeepsMetadataAndOrder() {
        val store = CatalogueStore191<ChannelRecord>()
        val assembler = M3uCatalogueAssembler191(store, { false }, { false })
        val importer = M3uCatalogueImport191(M3uPlaylistParser(), assembler) { store.database.size }
        importer.readIntoCatalogue(reader("""#EXTM3U
#EXTINF:-1 tvg-id="news" group-title="News" tvg-logo="logo",News HD
https://example.test/live
#EXTINF:-1 type="movie" group-title="Movies",Film
https://example.test/movie
"""))
        assertEquals(2, store.database.size)
        assertEquals("News HD", store.database[0].n)
        assertEquals("news", store.database[0].id)
        assertEquals("logo", store.database[0].l)
        assertEquals(0, store.database[0].order)
        assertEquals(1, store.database[1].order)
        assertEquals(1, store.live["News"]?.size)
        assertEquals(1, store.movie["Movies"]?.size)
    }

    @Test fun clearsPreviousCatalogueBeforeImportAndPreservesPartialParserResults() {
        val store = CatalogueStore191<ChannelRecord>()
        store.database.add(ChannelRecord().apply { n = "old" })
        val importer = M3uCatalogueImport191(M3uPlaylistParser(), M3uCatalogueAssembler191(store, { false }, { false })) { store.database.size }
        importer.readIntoCatalogue(reader("""#EXTINF:-1 group-title="News",Kept
https://example.test/live
#EXTINF:-1 group-title="Broken",No URL
"""))
        assertEquals(listOf("Kept"), store.database.map { it.n })
    }
    @Test fun m3uImportDoesNotClearStalkerCategoryMaps() {
        val store = CatalogueStore191<ChannelRecord>()
        store.stalkerGenres["live"] = "Live"
        store.stalkerMovieCategories["movies"] = "Movies"
        store.stalkerSeriesCategories["series"] = "Series"
        M3uCatalogueImport191(M3uPlaylistParser(), M3uCatalogueAssembler191(store, { false }, { false })) { store.database.size }
            .readIntoCatalogue(reader("#EXTM3U"))
        assertEquals("Live", store.stalkerGenres["live"])
        assertEquals("Movies", store.stalkerMovieCategories["movies"])
        assertEquals("Series", store.stalkerSeriesCategories["series"])
    }
}
