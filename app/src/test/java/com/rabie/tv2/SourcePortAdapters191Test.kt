package com.rabie.tv2

import com.rabie.tv2.application.composition.main.StalkerDataPortAdapter191
import com.rabie.tv2.application.composition.main.XtreamDataPortAdapter191
import com.rabie.tv2.data.sources.CatalogueReplySource
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.sources.XtreamSessionState191
import org.junit.Assert.*
import org.junit.Test

/** Regression coverage for the new composition adapters, beyond the underlying Data classes. */
class SourcePortAdapters191Test {
    @Test fun stalkerTokenPortDelegatesObjectAndMissingToken() {
        val port = StalkerDataPortAdapter191()
        assertEquals("fixture", port.token("""{"js":{"token":"fixture"}}"""))
        assertNull(port.token("""{"js":{}}"""))
    }

    @Test fun xtreamCategoryPortUpdatesCorrectSessionMap() {
        val port = XtreamDataPortAdapter191()
        val session = XtreamSessionState191()
        val catalogue = CatalogueStore191<ChannelRecord>()
        val json = """[{"category_id":"42","category_name":"Sports"}]"""
        port.categoryResponse("live", json, session, catalogue, CatalogueReplySource) { true }
        assertEquals("Sports", session.xtLiveCats["42"])
        assertTrue(session.xtVodCats.isEmpty())
    }
}
