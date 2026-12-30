package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.compat.RescueNames136
import org.junit.Assert.*
import org.junit.Test

class RescueChannelMatcher191Test {
    @Test fun matchesPrimaryNameAndAliasAfterSharedNormalization() {
        val target = RescueNames136.normalize("AR Sports HD")
        assertTrue(RescueChannelMatcher191.matches(listOf(RescueNames136.normalize("Sports"), target), target))
    }
    @Test fun rejectsSubstringAndEmptyTarget() {
        val target = RescueNames136.normalize("News")
        assertFalse(RescueChannelMatcher191.matches(listOf(RescueNames136.normalize("News Extra")), target))
        assertFalse(RescueChannelMatcher191.matches(listOf(target), ""))
    }
    @Test fun exactMatchIsIndependentOfCandidateOrder() {
        val target = RescueNames136.normalize("قناة ١")
        assertTrue(RescueChannelMatcher191.matches(listOf("other", RescueNames136.normalize("قناة 1")), target))
    }
}
