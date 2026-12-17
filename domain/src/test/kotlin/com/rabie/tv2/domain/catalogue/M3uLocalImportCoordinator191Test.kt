package com.rabie.tv2.domain.catalogue

import com.rabie.tv2.domain.model.ChannelRecord
import org.junit.Assert.*
import org.junit.Test
import java.io.BufferedReader
import java.io.StringReader

class M3uLocalImportCoordinator191Test {
    private fun importer(store: CatalogueStore191<ChannelRecord>) = M3uCatalogueImport191(
        M3uPlaylistParser(), M3uCatalogueAssembler191(store, { false }, { false }), { store.database.size }
    )

    @Test fun importsAndClosesReaderBeforeReturningSuccess() {
        val store = CatalogueStore191<ChannelRecord>()
        store.database.add(ChannelRecord().apply { n = "old" })
        var closed = false
        val reader = object : BufferedReader(StringReader("#EXTM3U\n#EXTINF:-1 group-title=News,Local\nhttps://example.test/live\n")) {
            override fun close() { closed = true; super.close() }
        }
        val result = M3uLocalImportCoordinator191({ reader }, importer(store)) { store.database.size }.import()
        assertTrue(result is M3uLocalImportResult191.Imported)
        assertTrue(closed)
        assertEquals("Local", store.database.single().n)
        assertEquals("https://example.test/live", store.database.single().u)
    }

    @Test fun missingReaderAndReaderFailureAreReportedWithoutEscaping() {
        val store = CatalogueStore191<ChannelRecord>()
        val missing = M3uLocalImportCoordinator191({ null }, importer(store)) { store.database.size }.import()
        assertTrue(missing is M3uLocalImportResult191.Failed)
        val failed = M3uLocalImportCoordinator191({ throw IllegalArgumentException("denied") }, importer(store)) { store.database.size }.import()
        assertTrue(failed is M3uLocalImportResult191.Failed)
        assertEquals("denied", (failed as M3uLocalImportResult191.Failed).cause.message)
    }
}
