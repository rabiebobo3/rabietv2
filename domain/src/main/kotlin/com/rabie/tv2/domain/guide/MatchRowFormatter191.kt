package com.rabie.tv2.domain.guide

/**
 * Pure-JVM match row team-name splitting and accessibility content-description formatting
 * extracted from PremiumMatchRow152 (continuation 104).
 */
object MatchRowFormatter191 {
    fun splitTeams(name: String): List<String> = when {
        name.contains("  vs  ") -> name.split("  vs  ", limit = 2)
        name.contains(" vs ") -> name.split(" vs ", limit = 2)
        name.contains(" - ") -> name.split(" - ", limit = 2)
        else -> listOf(name)
    }

    fun formatContentDescription(name: String, time: String, status: String): String =
        listOf(name, time, status).filter { it.isNotBlank() }.joinToString("، ")
}
