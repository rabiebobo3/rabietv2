package com.rabie.tv2

import com.rabie.tv2.domain.catalogue.M3uPlaylistParser;
import com.rabie.tv2.domain.catalogue.M3uRecord;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.features.sources.m3u.parseReader135

class M3uArchitectureTest {
    private fun snapshot(c: M3uRecord) = listOf(c.n, c.u, c.g, c.l, c.id, c.pid,
        c.isF, c.streamType, c.movieId, c.seasonId, c.order.toString())

    private fun verify(text: String): List<M3uRecord> {
        val legacy = LegacyM3uOracle()
        legacy.parseReader135(text.reader().buffered())
        val actual = ArrayList<M3uRecord>()
        M3uPlaylistParser().read(text.reader().buffered(), { actual.size }) { actual.add(it) }
        assertEquals(legacy.database.map(::snapshot), actual.map(::snapshot))
        return actual
    }

    @Test fun standardChannel() {
        val result = verify("#EXTM3U\n#EXTINF:-1 tvg-id=\"a\" group-title=\"Sports\",Channel\nhttps://host/live.ts")
        assertEquals("a", result.single().id)
        assertEquals("Sports", result.single().g)
    }
    @Test fun arabicAndBom() {
        assertEquals("قناة", verify("\uFEFF#EXTINF:-1,قناة\nhttp://host/live").single().n)
    }
    @Test fun unquotedAttributes() {
        assertEquals("Sports,One", verify("#EXTINF:-1 group-title=Sports,One\nhttp://host/a").single().g)
    }
    @Test fun explicitMovie() {
        assertEquals("movie", verify("#EXTINF:-1 r-type=\"MOVIE\",Film\nhttp://host/movie").single().streamType)
    }
    @Test fun episodeMetadata() {
        val c = verify("#EXTINF:-1 series-id=\"series1\" season-number=\"2\",Episode\nhttp://host/ep").single()
        assertEquals("series1", c.movieId)
        assertEquals("2", c.seasonId)
        assertEquals("episode", c.streamType)
    }
    @Test fun parentAndFolder() {
        val c = verify("#EXTINF:-1 parent-id=\"folder1\" is-folder=\"1\",Season\nhttp://host/folder").single()
        assertEquals("folder1", c.pid)
        assertEquals("1", c.isF)
    }
    @Test fun commentsAndBlankLines() {
        assertEquals(1, verify("#EXTINF:-1,One\n\n#EXTVLCOPT:http-referrer=x\nhttp://host/a\n").size)
    }
    @Test fun incompleteEntry() { assertTrue(verify("#EXTINF:-1,Missing").isEmpty()) }
    @Test fun nextMetadataReplacesPending() {
        assertEquals("Two", verify("#EXTINF:-1,One\n#EXTINF:-1,Two\nhttp://host/a").single().n)
    }
    @Test fun invalidLineBeforeValidUrl() {
        assertEquals(1, verify("#EXTINF:-1,One\nnot-a-url\nrtsp://host/live").size)
    }
    @Test fun supportedProtocolsPreserved() {
        for (protocol in listOf("http", "https", "rtmp", "rtsp", "mms", "magnet", "file", "custom"))
            assertEquals("$protocol://host/a", verify("#EXTINF:-1,One\n$protocol://host/a").single().u)
    }
    @Test fun legacyLastCommaNamePreserved() {
        assertEquals("Part2", verify("#EXTINF:-1,Part1,Part2\nhttp://host/a").single().n)
    }
    @Test fun orderComesFromCaller() {
        val result = ArrayList<M3uRecord>()
        M3uPlaylistParser().read("#EXTINF:-1,A\nhttp://host/a".reader().buffered(), { 42 }) { result.add(it) }
        assertEquals(42, result.single().order)
    }
    @Test fun largePlaylistStreamsInOrder() {
        val text = buildString { repeat(3000) { append("#EXTINF:-1 tvg-id=\"$it\",Channel$it\nhttp://host/$it\n") } }
        val result = verify(text)
        assertEquals(3000, result.size)
        assertEquals(2999, result.last().order)
    }
    @Test fun parserDoesNotCloseCallerReader() {
        var closed = false
        val reader = object : java.io.BufferedReader(java.io.StringReader("")) {
            override fun close() { closed = true; super.close() }
        }
        M3uPlaylistParser().read(reader, { 0 }) {}
        assertFalse(closed)
    }
}
