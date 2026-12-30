package com.rabie.tv2.domain.sources

/** Normalized provider identity shared by Stalker playback and offline-link requests. */
data class StalkerEpisodeIdentity191(
    val seriesId: String,
    val seasonNumber: String
)

object StalkerEpisodeIdentityPolicy191 {
    fun parse(movieId: String, seasonId: String): StalkerEpisodeIdentity191 = StalkerEpisodeIdentity191(
        seriesId = movieId.substringBefore(':').trim(),
        seasonNumber = seasonId.substringAfterLast(':').trim().ifEmpty { "1" }
    )
}
