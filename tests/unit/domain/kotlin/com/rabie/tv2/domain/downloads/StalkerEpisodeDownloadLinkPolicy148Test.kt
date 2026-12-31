package com.rabie.tv2.domain.downloads

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class StalkerEpisodeDownloadLinkPolicy148Test {
    @Test fun buildsSeriesSeasonAndStreamRequestForUnresolvedEpisodeCommand() {
        val request = StalkerEpisodeDownloadLinkPolicy148.request(
            streamType = "episode",
            command = "episode://provider-command",
            movieId = "series: 701",
            seasonId = "season: 03",
            streamId = "episode/45?x=1"
        )
        assertNotNull(request)
        assertEquals("series", request!!.seriesId)
        assertEquals("03", request.seasonNumber)
        assertEquals("episode/45?x=1", request.streamId)
    }

    @Test fun defaultsBlankSeasonAndPreservesLegacyIdentifierParsing() {
        val request = StalkerEpisodeDownloadLinkPolicy148.request(
            streamType = "episode", command = "provider-id", movieId = " 812 ", seasonId = "season:", streamId = "82"
        )
        assertEquals("812", request!!.seriesId)
        assertEquals("1", request.seasonNumber)
    }

    @Test fun ignoresDirectOrUnsupportedCommandsAndIncompleteEpisodes() {
        for (command in listOf("http://host/file", "ffmpeg http://host/file", "rtmp://host/live", "mms://host/live")) {
            assertNull(StalkerEpisodeDownloadLinkPolicy148.request("episode", command, "1", "1", "2"))
        }
        assertNull(StalkerEpisodeDownloadLinkPolicy148.request("movie", "provider-id", "1", "1", "2"))
        assertNull(StalkerEpisodeDownloadLinkPolicy148.request("episode", "provider-id", "", "1", "2"))
        assertNull(StalkerEpisodeDownloadLinkPolicy148.request("episode", "provider-id", "1", "1", ""))
    }
}
