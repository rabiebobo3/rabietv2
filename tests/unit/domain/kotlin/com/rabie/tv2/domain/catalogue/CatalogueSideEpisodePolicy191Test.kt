package com.rabie.tv2.domain.catalogue

import com.rabie.tv2.domain.model.ChannelRecord
import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogueSideEpisodePolicy191Test {
    @Test
    fun expandableSideRowsKeepExactLegacyFlagsAndStreamTypes() {
        assertEquals(true, CatalogueSideEpisodePolicy191.isExpandableSideRow(ChannelRecord().apply { isF = "1" }))
        assertEquals(true, CatalogueSideEpisodePolicy191.isExpandableSideRow(ChannelRecord().apply { streamType = "series" }))
        assertEquals(true, CatalogueSideEpisodePolicy191.isExpandableSideRow(ChannelRecord().apply { streamType = "season" }))
        assertEquals(false, CatalogueSideEpisodePolicy191.isExpandableSideRow(ChannelRecord().apply { isF = "true"; streamType = "Series" }))
        assertEquals(false, CatalogueSideEpisodePolicy191.isExpandableSideRow(ChannelRecord().apply { streamType = "episode" }))
    }

    @Test
    fun collectsDirectAndNestedEpisodesInLegacyTraversalOrder() {
        val direct = ChannelRecord().apply { id = "direct"; pid = "series"; streamType = "episode" }
        val season = ChannelRecord().apply { id = "season"; pid = "series"; isF = "1" }
        val nested = ChannelRecord().apply { id = "nested"; pid = "season"; streamType = "episode" }
        val deleted = ChannelRecord().apply { id = "deleted"; pid = "season"; streamType = "episode"; isDeleted = true }
        val unrelated = ChannelRecord().apply { id = "other"; pid = "other-series"; streamType = "episode" }
        val root = ChannelRecord().apply { id = "series"; pid = "parent"; streamType = "series" }

        assertEquals(listOf(direct, nested), CatalogueSideEpisodePolicy191.collect(
            "series", listOf(root, direct, season, nested, deleted, unrelated)
        ))
    }

    @Test
    fun emptyRootAndDeletedDirectEpisodesProduceNoResults() {
        val deleted = ChannelRecord().apply { id = "episode"; pid = "series"; streamType = "episode"; isDeleted = true }
        assertEquals(emptyList<ChannelRecord>(), CatalogueSideEpisodePolicy191.collect("series", listOf(deleted)))
        assertEquals(emptyList<ChannelRecord>(), CatalogueSideEpisodePolicy191.collect("", listOf(deleted)))
    }
}
