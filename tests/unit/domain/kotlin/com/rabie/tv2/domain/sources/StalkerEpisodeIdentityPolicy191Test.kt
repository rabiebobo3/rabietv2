package com.rabie.tv2.domain.sources

import org.junit.Assert.assertEquals
import org.junit.Test

class StalkerEpisodeIdentityPolicy191Test {
    @Test fun preservesLegacySeriesAndSeasonNormalization() {
        val identity = StalkerEpisodeIdentityPolicy191.parse("series: 701", "season: 03")
        assertEquals("series", identity.seriesId)
        assertEquals("03", identity.seasonNumber)
    }

    @Test fun blankSeasonFallsBackToOneAndPlainSeriesIdIsTrimmed() {
        val identity = StalkerEpisodeIdentityPolicy191.parse(" 812 ", "season:")
        assertEquals("812", identity.seriesId)
        assertEquals("1", identity.seasonNumber)
    }
}
