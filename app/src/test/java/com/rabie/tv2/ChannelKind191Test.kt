package com.rabie.tv2

import com.rabie.tv2.domain.model.ChannelKind191
import com.rabie.tv2.domain.model.ChannelRecord
import org.junit.Assert.*
import org.junit.Test

class ChannelKind191Test {
    @Test fun nullAndEmptyParentKeepLegacyClassification() {
        assertEquals("live", ChannelKind191.classify(null))
        assertEquals("series", ChannelKind191.classify(ChannelRecord()))
        assertEquals("live", ChannelKind191.classify(ChannelRecord().also { it.pid = "root" }))
    }
    @Test fun seriesFlagStillTakesPrecedenceOverMovieGroup() {
        val channel = ChannelRecord().also { it.g = "MOVIES"; it.isF = "1" }
        assertEquals("series", ChannelKind191.classify(channel))
        channel.isF = "0"
        assertEquals("movie", ChannelKind191.classify(channel))
    }
    @Test fun groupParentAndIdentifierRulesRetainOrdering() {
        for (group in listOf("movie", "أفلام", "افلام")) {
            val channel = ChannelRecord().also { it.g = group; it.pid = "season" }
            assertEquals("movie", ChannelKind191.classify(channel))
        }
        for (group in listOf("series", "مسلسل", "حلقات", "المسلسلات")) {
            val channel = ChannelRecord().also { it.g = group }
            assertEquals("series", ChannelKind191.classify(channel))
        }
        for (id in listOf("series_1", "season_2")) {
            val channel = ChannelRecord().also { it.id = id; it.pid = "root" }
            assertEquals("series", ChannelKind191.classify(channel))
        }
        assertEquals("series", ChannelKind191.classify(ChannelRecord().also { it.pid = "parent" }))
    }
}
