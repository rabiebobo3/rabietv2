package com.rabie.tv2.domain.downloads

import com.rabie.tv2.domain.sources.StalkerEpisodeIdentityPolicy191
import com.rabie.tv2.domain.sources.StalkerPlaybackCommandPolicy191

/** Parameters for the legacy Stalker episode create_link request. */
data class StalkerEpisodeDownloadLinkRequest148(
    val seriesId: String,
    val seasonNumber: String,
    val streamId: String
)

/** Decides when an episode command needs a Stalker create_link lookup. */
object StalkerEpisodeDownloadLinkPolicy148 {
    fun request(
        streamType: String,
        command: String,
        movieId: String,
        seasonId: String,
        streamId: String
    ): StalkerEpisodeDownloadLinkRequest148? {
        if (streamType != "episode" || StalkerPlaybackCommandPolicy191.isDirectPlaybackCommand(command) ||
            movieId.isEmpty() || streamId.isEmpty()
        ) return null

        val identity = StalkerEpisodeIdentityPolicy191.parse(movieId, seasonId)
        return StalkerEpisodeDownloadLinkRequest148(
            seriesId = identity.seriesId,
            seasonNumber = identity.seasonNumber,
            streamId = streamId
        )
    }
}
