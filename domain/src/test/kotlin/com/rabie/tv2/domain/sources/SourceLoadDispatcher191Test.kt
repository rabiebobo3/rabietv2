package com.rabie.tv2.domain.sources

import org.junit.Assert.assertEquals
import org.junit.Test

class SourceLoadDispatcher191Test {
    @Test fun eachProtocolCommandReachesOnlyItsOwnHandler() {
        val calls = mutableListOf<String>()
        val dispatcher = SourceLoadDispatcher191(
            playlist = { calls += "m3u:${it.url}" },
            localFile = { calls += "local:${it.path}" },
            xtream = { calls += "xtream:${it.username}:${it.password}" },
            stalker = { calls += "stalker:${it.portalUrl}" }
        )
        dispatcher.dispatch(SourceLoadCommand191.Playlist("m3u-url"))
        dispatcher.dispatch(SourceLoadCommand191.LocalFile("content://file"))
        dispatcher.dispatch(SourceLoadCommand191.Xtream("xtream-url", "user", "pass"))
        dispatcher.dispatch(SourceLoadCommand191.Stalker("portal?mac=raw"))
        assertEquals(listOf("m3u:m3u-url", "local:content://file", "xtream:user:pass", "stalker:portal?mac=raw"), calls)
    }
}
