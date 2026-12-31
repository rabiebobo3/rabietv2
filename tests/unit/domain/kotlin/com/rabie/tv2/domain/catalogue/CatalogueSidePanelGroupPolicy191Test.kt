package com.rabie.tv2.domain.catalogue

import com.rabie.tv2.domain.model.ChannelRecord
import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogueSidePanelGroupPolicy191Test {
    @Test
    fun stalkerMoviesAndSeriesPreferRemoteValuesWithoutSidePanelFallback() {
        val movieFallback = mutableMapOf("movie-key" to mutableListOf(ChannelRecord()))
        val movieGroups = groups(
            stalker = true, mode = "movie", movieCategories = listOf("Movie group", "Deleted"),
            deleted = setOf("Deleted"), movie = movieFallback
        )
        assertEquals(listOf("Movie group"), movieGroups)

        val noMovieCategories = groups(stalker = true, mode = "movie", movie = movieFallback)
        assertEquals(emptyList<String>(), noMovieCategories)

        val seriesFallback = mutableMapOf("series-key" to mutableListOf(ChannelRecord()))
        assertEquals(emptyList<String>(), groups(stalker = true, mode = "series", series = seriesFallback))
    }

    @Test
    fun stalkerLiveGroupsUseOnlyLiveMapKeys() {
        val live = mutableMapOf(
            "live-key" to mutableListOf(ChannelRecord()),
            "shared" to mutableListOf(ChannelRecord())
        )
        assertEquals(listOf("live-key", "shared"), groups(stalker = true, mode = "live", live = live))
    }

    @Test
    fun nonStalkerUsesOnlyKeysFromTheRequestedModeMap() {
        val movie = mutableMapOf("movie" to mutableListOf(ChannelRecord()))
        val series = mutableMapOf("series" to mutableListOf(ChannelRecord()))
        val live = mutableMapOf("live" to mutableListOf(ChannelRecord()))
        assertEquals(listOf("movie"), groups(mode = "movie", movie = movie, series = series, live = live))
        assertEquals(listOf("series"), groups(mode = "series", movie = movie, series = series, live = live))
        assertEquals(listOf("live"), groups(mode = "other", movie = movie, series = series, live = live))
    }

    @Test
    fun sidePanelKidsFilterRetainsLegacyArabicKeywordDifference() {
        assertEquals(
            listOf("اباحي", "Family"),
            groups(kids = true, mode = "live", live = mutableMapOf(
                "XXX" to mutableListOf(ChannelRecord()),
                "اباحي" to mutableListOf(ChannelRecord()),
                "Family" to mutableListOf(ChannelRecord())
            ))
        )
    }

    private fun groups(
        stalker: Boolean = false,
        mode: String = "live",
        kids: Boolean = false,
        deleted: Set<String> = emptySet(),
        movieCategories: List<String> = emptyList(),
        seriesCategories: List<String> = emptyList(),
        movie: MutableMap<String, MutableList<ChannelRecord>> = mutableMapOf(),
        series: MutableMap<String, MutableList<ChannelRecord>> = mutableMapOf(),
        live: MutableMap<String, MutableList<ChannelRecord>> = mutableMapOf()
    ) = CatalogueSidePanelGroupPolicy191.groups(
        isStalker = stalker,
        mode = mode,
        kidsMode = kids,
        deletedGroups = deleted,
        stalkerMovieCategories = { movieCategories },
        stalkerSeriesCategories = { seriesCategories },
        movieMap = { movie },
        seriesMap = { series },
        liveMap = { live },
        snapshotKeys = { it.keys }
    )
}
