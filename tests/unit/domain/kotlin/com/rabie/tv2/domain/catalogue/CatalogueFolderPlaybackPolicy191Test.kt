package com.rabie.tv2.domain.catalogue

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class CatalogueFolderPlaybackPolicy191Test {
    @Test fun selectsXtreamSeriesAndSeasonParentIds() {
        assertEquals(
            CatalogueFolderPlaybackAction191.XtreamSeriesInfo("series-1", "folder-1"),
            CatalogueFolderPlaybackPolicy191.decide("xtream", "xtream", "mac", false, "series-1", "folder-1", null, "series", null)
        )
        assertEquals(
            CatalogueFolderPlaybackAction191.XtreamSeriesInfo("series-1", "parent-1"),
            CatalogueFolderPlaybackPolicy191.decide("xtream", "xtream", "mac", false, "series-1", "folder-1", "parent-1", "season", null)
        )
        assertEquals(
            CatalogueFolderPlaybackAction191.XtreamSeriesInfo("series-1", "folder-1"),
            CatalogueFolderPlaybackPolicy191.decide("xtream", "xtream", "mac", false, "series-1", "folder-1", null, "season", null)
        )
    }

    @Test fun selectsStalkerEpisodeOrSeriesTreeAndHonorsSessionReadiness() {
        assertEquals(
            CatalogueFolderPlaybackAction191.StalkerEpisodes("series-1", "season-2"),
            CatalogueFolderPlaybackPolicy191.decide("mac", "xtream", "mac", true, "series-1", "folder-1", null, "season", "season-2")
        )
        assertEquals(
            CatalogueFolderPlaybackAction191.StalkerEpisodes("series-1", "folder-1"),
            CatalogueFolderPlaybackPolicy191.decide("mac", "xtream", "mac", true, "series-1", "folder-1", null, "season", "")
        )
        assertEquals(
            CatalogueFolderPlaybackAction191.StalkerSeriesTree("series-1"),
            CatalogueFolderPlaybackPolicy191.decide("mac", "xtream", "mac", true, "series-1", "folder-1", null, "series", null)
        )
        assertSame(
            CatalogueFolderPlaybackAction191.None,
            CatalogueFolderPlaybackPolicy191.decide("mac", "xtream", "mac", false, "series-1", "folder-1", null, "season", "season-2")
        )
    }

    @Test fun rejectsUnknownProtocolsAndEmptySeriesIdentity() {
        assertSame(
            CatalogueFolderPlaybackAction191.None,
            CatalogueFolderPlaybackPolicy191.decide("other", "xtream", "mac", true, "series-1", "folder-1", null, null, null)
        )
        assertSame(
            CatalogueFolderPlaybackAction191.None,
            CatalogueFolderPlaybackPolicy191.decide("xtream", "xtream", "mac", true, "", "folder-1", null, null, null)
        )
    }
}
