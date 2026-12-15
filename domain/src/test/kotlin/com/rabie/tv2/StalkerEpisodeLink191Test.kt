package com.rabie.tv2

import com.rabie.tv2.domain.sources.StalkerEpisodeLink191
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StalkerEpisodeLink191Test {
    @Test fun identityRequiresSeriesAndEpisode() {
        assertTrue(StalkerEpisodeLink191.hasIdentity("10", "3"))
        assertFalse(StalkerEpisodeLink191.hasIdentity("", "3"))
        assertFalse(StalkerEpisodeLink191.hasIdentity("10", ""))
    }

    @Test fun cacheKeyTrimsEachSegmentAndKeepsMissingSeasonEmpty() {
        assertEquals("e:10:2:5", StalkerEpisodeLink191.cacheKey(" 10 ", " 2 ", " 5 "))
        assertEquals("e:10::5", StalkerEpisodeLink191.cacheKey("10", null, "5"))
    }

    @Test fun compositeSeriesIdUsesLeadingSegment() {
        assertEquals("77", StalkerEpisodeLink191.cleanSeriesId("77:77"))
        assertEquals("77", StalkerEpisodeLink191.cleanSeriesId(" 77 "))
    }

    @Test fun compositeSeasonUsesTrailingSegmentAndDefaultsToOne() {
        assertEquals("4", StalkerEpisodeLink191.cleanSeasonNumber("77:4"))
        assertEquals("2", StalkerEpisodeLink191.cleanSeasonNumber(" 2 "))
        assertEquals("1", StalkerEpisodeLink191.cleanSeasonNumber(""))
        assertEquals("1", StalkerEpisodeLink191.cleanSeasonNumber("77:"))
    }

    @Test fun numericIdsBecomeNumbersAndOthersStayText() {
        assertEquals(12, StalkerEpisodeLink191.jsonNumberOrText("12"))
        assertEquals("s12", StalkerEpisodeLink191.jsonNumberOrText("s12"))
    }

    @Test fun createLinkUrlKeepsLegacyParameterOrder() {
        assertEquals("https://h/c/server/load.php?action=create_link&type=vod&cmd=CMD&series=5&JsHttpRequest=1-xml",
            StalkerEpisodeLink191.createLinkUrl("https://h/c", "CMD", "5"))
    }

    @Test fun createLinkUrlOmitsSeriesForDirectCommands() {
        assertEquals("https://h/c/server/load.php?action=create_link&type=vod&cmd=CMD&JsHttpRequest=1-xml",
            StalkerEpisodeLink191.createLinkUrl("https://h/c", "CMD"))
    }
}
