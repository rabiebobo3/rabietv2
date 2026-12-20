package com.rabie.tv2.domain.failover
import com.rabie.tv2.domain.model.ChannelRecord
import org.junit.Assert.*
import org.junit.Test

class FailoverChannelMatcher191Test {
    private fun channel(name: String, group: String = "Live", deleted: Boolean = false): ChannelRecord =
        ChannelRecord().also { it.n = name; it.g = group; it.pid = "root"; it.isDeleted = deleted }

    @Test fun exactMatchWinsOverEarlierPartialMatch() {
        val partial = channel("Sports Extra")
        val exact = channel("Sports")
        assertSame(exact, FailoverChannelMatcher191.find(listOf(partial, exact), "Sports", "live"))
    }

    @Test fun fuzzyMatchIsBidirectionalAndPreservesCatalogueOrder() {
        val first = channel("Sports HD")
        val second = channel("International Sports")
        assertSame(first, FailoverChannelMatcher191.find(listOf(first, second), "Sports", "live"))
        assertSame(first, FailoverChannelMatcher191.find(listOf(first), "Sports HD Extra", "live"))
    }

    @Test fun deletedAndWrongKindChannelsAreIgnored() {
        val deleted = channel("Sports", deleted = true)
        val movie = channel("Sports", group = "Movies")
        val live = channel("Sports")
        assertSame(live, FailoverChannelMatcher191.find(listOf(deleted, movie, live), "Sports", "live"))
    }

    @Test fun emptyCandidateDoesNotWinFuzzyFallback() {
        val empty = channel("")
        assertNull(FailoverChannelMatcher191.find(listOf(empty), "Sports", "live"))
    }

    @Test fun noMatchReturnsNull() {
        assertNull(FailoverChannelMatcher191.find(listOf(channel("News")), "Sports", "live"))
    }
}
