package com.rabie.tv2.domain.catalogue

import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogueRefreshPartPolicy191Test {
    @Test fun channelAndContentActionsKeepTheirLegacyLaneNames() {
        assertEquals("live", CatalogueRefreshPartPolicy191.partFor("get_live_streams", ""))
        assertEquals("live", CatalogueRefreshPartPolicy191.partFor("get_all_channels", ""))
        assertEquals("movie", CatalogueRefreshPartPolicy191.partFor("get_vod_streams", ""))
        assertEquals("series", CatalogueRefreshPartPolicy191.partFor("get_series", ""))
    }

    @Test fun categoryActionUsesTypeAndIgnoresUnsupportedCategories() {
        assertEquals("movie", CatalogueRefreshPartPolicy191.partFor("get_categories", "vod"))
        assertEquals("series", CatalogueRefreshPartPolicy191.partFor("get_categories", "series"))
        assertEquals("", CatalogueRefreshPartPolicy191.partFor("get_categories", "live"))
        assertEquals("", CatalogueRefreshPartPolicy191.partFor("get_categories", ""))
    }

    @Test fun unknownActionsDoNotCountTowardRefreshCompletion() {
        assertEquals("", CatalogueRefreshPartPolicy191.partFor("create_link", "vod"))
        assertEquals("", CatalogueRefreshPartPolicy191.partFor("", "series"))
    }
}
