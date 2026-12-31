package com.rabie.tv2

import com.rabie.tv2.domain.sources.StalkerRequestCandidates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StalkerCatalogueRequestPolicy191Test {
    private val policy = StalkerRequestCandidates { "ENC[$it]" }

    @Test fun categoryEndpointsKeepLegacyTypeAndParameterOrder() {
        assertEquals("https://host/server/load.php?type=vod&action=get_categories&JsHttpRequest=1-xml",
            policy.categories("https://host", "vod"))
        assertEquals("https://host/server/load.php?type=series&action=get_categories&JsHttpRequest=1-xml",
            policy.categories("https://host", "series"))
    }

    @Test fun genreEndpointRetainsItvRequestShape() {
        assertEquals("https://host/server/load.php?type=itv&action=get_genres&JsHttpRequest=1-xml",
            policy.liveGenres("https://host/server/load.php"))
    }

    @Test fun orderedPagesKeepCategoryAndPageOrderWithoutImplicitEncoding() {
        assertEquals("https://host/server/load.php?type=vod&action=get_ordered_list&genre=12&p=3&JsHttpRequest=1-xml",
            policy.orderedCategoryPage("https://host/", "vod", "12", 3))
    }

    @Test fun portalPhpIsNotTreatedAsDirectory() {
        assertTrue(policy.categories("https://host/portal.php", "series").startsWith("https://host/portal.php?"))
    }
}
