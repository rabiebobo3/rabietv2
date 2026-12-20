package com.rabie.tv2.domain.guide

import org.junit.Assert.assertEquals
import org.junit.Test

class MatchRowFormatter191Test {
    @Test
    fun splitsTeamsByVsAndDashPreservingPrecedence() {
        assertEquals(listOf("Team A", "Team B"), MatchRowFormatter191.splitTeams("Team A  vs  Team B"))
        assertEquals(listOf("Team A", "Team B"), MatchRowFormatter191.splitTeams("Team A vs Team B"))
        assertEquals(listOf("Team A", "Team B - C"), MatchRowFormatter191.splitTeams("Team A - Team B - C"))
        assertEquals(listOf("Single Event"), MatchRowFormatter191.splitTeams("Single Event"))
    }

    @Test
    fun formatsContentDescriptionOmittingBlankFields() {
        assertEquals(
            "Team A vs Team B، 20:00، مباشر",
            MatchRowFormatter191.formatContentDescription("Team A vs Team B", "20:00", "مباشر")
        )
        assertEquals(
            "Team A vs Team B، مباشر",
            MatchRowFormatter191.formatContentDescription("Team A vs Team B", "  ", "مباشر")
        )
    }
}
