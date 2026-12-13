package com.rabie.tv2

import com.rabie.tv2.features.catalogue.session.CatalogueFeatureSession191
import org.junit.Assert.*
import org.junit.Test
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.domain.model.ChannelRecord

class CatalogueFeatureSession191Test {
    private fun session() = CatalogueFeatureSession191({}, {}, {})

    @Test fun catalogueAndSearchStateAreOwnedPerScreenSession() {
        val first = session()
        val second = session()
        assertNotSame(first.store, second.store)
        assertNotSame(first.screen, second.screen)
        assertNotSame(first.navigation, second.navigation)
        assertNotSame(first.refresh, second.refresh)
        assertNotSame(first.stalkerScreen, second.stalkerScreen)
        assertNotSame(first.search, second.search)
        assertNotSame(first.personalLibrary, second.personalLibrary)
    }

    @Test fun closingSearchDoesNotClearCatalogueOrPersonalLibrary() {
        val value = session()
        value.store.database.add(com.rabie.tv2.domain.model.ChannelRecord().also { it.id = "keep" })
        value.personalLibrary.favList.add(com.rabie.tv2.domain.model.ChannelRecord().also { it.id = "fav" })
        value.closeSearch()
        assertEquals("keep", value.store.database.single().id)
        assertEquals("fav", value.personalLibrary.favList.single().id)
        assertFalse(value.search.isCurrent(value.search.begin()))
    }
}
