package com.rabie.tv2

import com.google.gson.Gson;
import com.rabie.tv2.data.sources.xtream.XtreamEpisodeParser;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.features.sources.m3u.*

class XtreamEpisodeParserTest {
    private class Output {
        val entries = arrayListOf<com.rabie.tv2.domain.model.ChannelRecord>()
        val seasons = arrayListOf<String>()
        val existing = hashSetOf<String>()
        fun folder(key: String): String { seasons.add(key); return "folder$key" }
        fun emit(ch: com.rabie.tv2.domain.model.ChannelRecord) { entries.add(ch); existing.add(ch.id) }
    }
    private fun parse(response: String?, kids: Boolean = false, seed: String? = null): Output {
        val before = Output(); val after = Output()
        if (seed != null) { before.existing.add(seed); after.existing.add(seed) }
        val allow: (com.rabie.tv2.domain.model.ChannelRecord) -> Boolean = { !kids || !it.n.contains("adult") }
        LegacyXtreamEpisodeParser({ com.rabie.tv2.domain.model.ChannelRecord() }, { "encoded($it)" }).read(
            response, "http://fixture", "user", "pass", "42", "Series", "cover",
            before::folder, { it in before.existing }, { before.entries.size }, allow, before::emit)
        XtreamEpisodeParser({ com.rabie.tv2.domain.model.ChannelRecord() }, { "encoded($it)" }).read(
            response, "http://fixture", "user", "pass", "42", "Series", "cover",
            after::folder, { it in after.existing }, { after.entries.size }, allow, after::emit)
        assertEquals(Gson().toJson(before.entries), Gson().toJson(after.entries))
        assertEquals(before.seasons, after.seasons)
        return after
    }
    @Test fun episodeFieldsAndDefaultExtension() {
        val result = parse("""{"episodes":{"1":[{"id":"9","title":"عربي"}]}}""")
        val c = result.entries.single()
        assertEquals("ep_42_1_9", c.id); assertEquals("folder1", c.pid)
        assertEquals("http://fixture/series/encoded(user)/encoded(pass)/9.mp4", c.u)
        assertEquals("42", c.movieId); assertEquals("1", c.seasonId)
        assertEquals("episode", c.streamType); assertEquals("Series", c.g); assertEquals("cover", c.l)
        assertEquals(0, c.order)
    }
    @Test fun episodeIdFallbackAndCustomExtension() {
        val c = parse("""{"episodes":{"2":[{"episode_id":"7","container_extension":"mkv"}]}}""").entries.single()
        assertEquals("الحلقة 1", c.n); assertTrue(c.u.endsWith("/7.mkv"))
    }
    @Test fun missingIdsAndNonArraySeasonsAreSkipped() {
        val result = parse("""{"episodes":{"ignored":{},"3":[{}, {"id":"1"}]}}""")
        assertEquals(listOf("3"), result.seasons); assertEquals(1, result.entries.size)
    }
    @Test fun duplicatesRetainExistingIdentity() {
        assertTrue(parse("""{"episodes":{"1":[{"id":"9"},{"id":"9"}]}}""", seed = "ep_42_1_9").entries.isEmpty())
    }
    @Test fun kidsRejectionDoesNotConsumeItemOrder() {
        val result = parse("""{"episodes":{"1":[{"id":"1","title":"adult"},{"id":"2","title":"safe"}]}}""", kids = true)
        assertEquals("safe", result.entries.single().n); assertEquals(0, result.entries.single().order)
    }
    @Test fun malformedItemDoesNotSuppressLaterValidEpisodes() {
        val result = Output()
        XtreamEpisodeParser({ ChannelRecord() }, { "encoded($it)" }).read(
            """{"episodes":{"1":[{"id":"1"},null,{"id":"3"}]}}""",
            "http://fixture", "user", "pass", "42", "Series", "cover",
            result::folder, { it in result.existing }, { result.entries.size }, { true }, result::emit)
        assertEquals(listOf("ep_42_1_1", "ep_42_1_3"), result.entries.map { it.id })
    }

    @Test fun malformedResponseIsNotSilentlyReportedAsEmptyCatalogue() {
        val parser = XtreamEpisodeParser({ ChannelRecord() }, { it })
        try {
            parser.read("{not-json", "http://fixture", "user", "pass", "42", "Series", "cover",
                { "folder" }, { false }, { 0 }, { true }, { })
            fail("malformed response must reach the request owner")
        } catch (_: com.google.gson.JsonParseException) {
            // Expected: the series coordinator owns failure presentation and terminal state.
        }
    }

    @Test fun catalogueMutationFailureIsNotSwallowedByEpisodeParser() {
        val parser = XtreamEpisodeParser({ ChannelRecord() }, { it })
        try {
            parser.read("""{"episodes":{"1":[{"id":"1"}]}}""", "http://fixture", "user", "pass", "42", "Series", "cover",
                { "folder" }, { false }, { 0 }, { true }, { throw IllegalStateException("storage") })
            fail("storage failure must reach the request owner")
        } catch (expected: IllegalStateException) {
            assertEquals("storage", expected.message)
        }
    }

    @Test fun absentEpisodesAndNullResponseKeepEmptyResults() {
        assertTrue(parse("{}").entries.isEmpty()); assertTrue(parse(null).entries.isEmpty())
    }
    @Test fun seasonsCreateIndependentFoldersAndOrders() {
        val result = parse("""{"episodes":{"1":[{"id":"1"}],"2":[{"id":"1"}]}}""")
        assertEquals(listOf("1", "2"), result.seasons)
        assertEquals(listOf("folder1", "folder2"), result.entries.map { it.pid })
        assertEquals(listOf(0, 1), result.entries.map { it.order })
    }
}
