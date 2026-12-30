package com.rabie.tv2.domain.catalogue

/** Pure M3U title-to-series policy extracted from the screen adapter.
 * The matching order and fallback semantics intentionally mirror the legacy parser.
 */
object M3uEpisodeClassifier191 {
    data class EpisodeIdentity(val seriesName: String, val seasonNumber: Int)

    private val patterns = listOf(
        Regex("(?i)\\bS\\s*(\\d+)\\s*E\\s*\\d+\\b"),
        Regex("(?i)\\b(\\d{1,2})x\\d{1,3}\\b"),
        Regex("الموسم\\s*(\\d+)"),
        Regex("(?i)Episode\\s*\\d+"),
        Regex("الحلقة\\s*(\\d+)")
    )

    fun classify(title: String?, fallbackGroup: String?): EpisodeIdentity? {
        val value = title ?: ""
        var season = -1
        var series = ""
        for ((index, pattern) in patterns.withIndex()) {
            val match = pattern.find(value) ?: continue
            season = when (index) {
                0, 1, 2, 4 -> match.groupValues[1].toIntOrNull() ?: -1
                3 -> 1
                else -> -1
            }
            if (season > 0) series = value.substring(0, match.range.first).trim()
            break
        }
        if (season <= 0) return null
        series = series.trimEnd('-', '_').trim()
        if (series.isEmpty()) series = fallbackGroup ?: ""
        return EpisodeIdentity(series, season)
    }
}
