package com.rabie.tv2

import com.google.gson.Gson;
import com.rabie.tv2.data.sources.stalker.StalkerEpisodeMapper;
import com.rabie.tv2.data.sources.stalker.StalkerResponseDecoder;
import com.rabie.tv2.domain.sources.StalkerSeasonIdentity;
import org.json.JSONObject;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.core.common.ui.*
import com.rabie.tv2.features.login.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.data.sources.*
import com.rabie.tv2.data.sources.CatalogueReplySource
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.sources.*
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.data.sources.stalker.*
import com.rabie.tv2.data.repositories.*

class StalkerExtractionTest {
    private val legacy = LegacyStalkerDecoder()
    private fun compareArray(json: String) {
        val before = runCatching { legacy.extractStalkerArray(json)?.toString() }
        val after = runCatching { StalkerResponseDecoder.extractStalkerArray(json)?.toString() }
        assertEquals(before.exceptionOrNull()?.javaClass, after.exceptionOrNull()?.javaClass)
        if (before.isSuccess) assertEquals(before.getOrNull(), after.getOrNull())
    }
    private fun compareEpisode(json: String, kids: Boolean = false, duplicate: Boolean = false): com.rabie.tv2.domain.model.ChannelRecord? {
        val old = LegacyStalkerDecoder().apply { isKidsMode = kids }
        val actual = LegacyStalkerDecoder().apply { isKidsMode = kids }
        if (duplicate) for (state in listOf(old, actual))
            state.database.add(com.rabie.tv2.domain.model.ChannelRecord().apply { id = "ep_series_parent_1" })
        val oldResult = old.createStalkerEpisode(JSONObject(json), "series", "parent", "", "cover", "season:2", 4)
        val result = StalkerEpisodeMapper { com.rabie.tv2.domain.model.ChannelRecord() }.add(
            JSONObject(json), "series", "parent", "", "cover", "season:2", 4,
            exists = { actual.findChById(it) != null }, nextOrder = { actual.database.size },
            allow = { !kids || !actual.isAdultContent(it) }, emit = { actual.database.add(it) }
        )
        assertEquals(oldResult, result)
        assertEquals(Gson().toJson(old.database), Gson().toJson(actual.database))
        return if (result) actual.database.last() else null
    }
    @Test fun directArrayEnvelope() { compareArray("""{"js":[{"id":1}]}""") }
    @Test fun namedArraysRetainPrecedence() {
        for (key in listOf("data", "series", "episodes", "channels"))
            compareArray("""{"js":{"$key":[{"id":"1"}]}}""")
        compareArray("""{"js":{"data":[1],"series":[2],"episodes":[3]}}""")
    }
    @Test fun numericAndNamedSeasonMapsPreserved() {
        compareArray("""{"js":{"1":[{"id":"a"}],"season2":[{"id":"b"}]}}""")
    }
    @Test fun nestedCollectionsFlattenAsBefore() {
        compareArray("""{"js":{"a":{"episodes":[{"id":1}]},"b":{"series":[{"id":2}]},"c":{"id":3}}}""")
    }
    @Test fun emptyAndUnsupportedEnvelopesMatchLegacyOutcome() {
        for (json in listOf("{}", "{\"js\":{}}", "{\"js\":null}", "{\"js\":42}")) compareArray(json)
    }
    @Test fun malformedArrayEnvelopeStillThrows() {
        try { StalkerResponseDecoder.extractStalkerArray("not-json"); fail() } catch (_: org.json.JSONException) {}
    }
    @Test fun responseUrlPrecedenceAndRawFallbackUnchanged() {
        val fixtures = listOf(
            """{"js":"ffmpeg http://fixture/a"}""",
            """{"js":{"cmd":"ffmpeg http://fixture/cmd","url":"http://fixture/url"}}""",
            """{"js":{"url":"http://fixture/url","link":"http://fixture/link"}}""",
            """{"js":{"link":"rtmp://fixture/live"}}""",
            "ffmpeg http://fixture/raw", "rtmp://fixture/raw", "bad", "{}", "{\"js\":{}}"
        )
        for (json in fixtures) assertEquals(json, legacy.extractUrlFromResponse(json), StalkerResponseDecoder.extractUrlFromResponse(json))
    }
    @Test fun commandExtractionRetainsNonHttpCommands() {
        for (cmd in listOf("", "ffmpeg http://fixture/a", "http://fixture/a", "ffmpeg rtmp://fixture/a", "custom-command"))
            assertEquals(legacy.extractStalkerUrl(cmd, "unused", "fallback"), StalkerResponseDecoder.extractStalkerUrl(cmd, "unused", "fallback"))
    }
    @Test fun seasonMatchingCrossProductMatchesFrozenPolicy() {
        val ids = listOf("", "1", "2", "series:1", "series:2", " 1 ", "season2")
        for (wanted in ids) for (id in ids) for (season in ids) for (number in ids)
            assertEquals(legacy.isSameMacPortalSeason(wanted, id, season, number), StalkerSeasonIdentity.matches(wanted, id, season, number))
    }
    @Test fun episodeFieldsMatchLegacyAndUrlRemainsDeferred() {
        val episode = compareEpisode("""{"id":"1","name":"عربي","cmd":"http://fixture/ep","screenshot_uri":"logo"}""")!!
        assertEquals("", episode.u); assertEquals("", episode.cmd); assertEquals("logo", episode.l)
        assertEquals("عام", episode.g); assertEquals("season:2", episode.seasonId)
    }
    @Test fun episodeFallbacksAndMissingIdsMatchLegacy() {
        compareEpisode("{}"); compareEpisode("""{"id":"1","title":"Title","url":"http://fixture/url"}""")
        compareEpisode("""{"id":"","link":"http://fixture/link"}""")
        assertNull(compareEpisode("""{"id":""}"""))
    }
    @Test fun duplicateEpisodeIsNotAdded() { assertNull(compareEpisode("""{"id":"1"}""", duplicate = true)) }
    @Test fun kidsFilterRejectsBeforeInsertion() { assertNull(compareEpisode("""{"id":"1","name":"adult"}""", kids = true)) }

    @Test fun episodeMapperKeepsDelivered191DefaultsAndDuplicatePolicyAcrossMatrix() {
        val values = listOf("", "1", "series:2", "عربي", "  ")
        for (id in values) for (name in values) for (cmd in values) {
            val item = JSONObject().put("id", id).put("name", name).put("cmd", cmd)
            compareEpisode(item.toString())
            compareEpisode(item.toString(), duplicate = true)
        }
    }
    @Test fun relocatedMacReaderMatchesFrozen191Envelopes() {
        val inputs = listOf(
            """[{"id":"1"},{"id":"2"}]""",
            """{"js":[{"id":"عربي","cmd":"ffmpeg http://fixture/a"}]}""",
            """{"js":{"data":[{"id":3}],"total_items":1}}""",
            """{"js":{"channels":[]}}""",
            "{}", "not-json", "{\"js\":42}"
        )
        for (body in inputs) {
            val before = runCatching { FrozenMacReader191.elements(body).map { it.toString() }.toList() }
            val after = runCatching { com.rabie.tv2.data.sources.CatalogueReplySource.elements148(body).map { it.toString() }.toList() }
            assertEquals(before.exceptionOrNull()?.javaClass, after.exceptionOrNull()?.javaClass)
            if (before.isSuccess) assertEquals(before.getOrNull(), after.getOrNull())
        }
    }
    @Test fun relocatedMacReaderRetainsFileOwnership() {
        for (prefix in listOf("@catalogue135:", "@catalogue145:")) {
            val file = java.io.File.createTempFile("mac191", ".json")
            try {
                file.writeText("""{"js":[{"id":"1"}]}""")
                assertEquals(1, com.rabie.tv2.data.sources.CatalogueReplySource.elements148(prefix + file.path).count())
                assertEquals(prefix == "@catalogue145:", file.exists())
            } finally { file.delete() }
        }
    }
}

private object FrozenMacReader191 {
fun elements(json: String?): Sequence<com.google.gson.JsonElement> = sequence {
    if (json == null) return@sequence
    val persistent = json.startsWith("@catalogue145:")
    val file = if (persistent) java.io.File(json.removePrefix("@catalogue145:")) else if (json.startsWith("@catalogue135:")) java.io.File(json.removePrefix("@catalogue135:")) else null
    val source: java.io.Reader = if (file != null) file.reader(Charsets.UTF_8) else java.io.StringReader(json)
    try {
        com.google.gson.stream.JsonReader(source).use { reader ->
            var depth = 0
            while (reader.peek() == com.google.gson.stream.JsonToken.BEGIN_OBJECT && depth < 6) {
                reader.beginObject(); depth++
                var found = false
                while (reader.hasNext()) {
                    val name = reader.nextName()
                    if ((name == "js" || name == "data" || name == "channels") &&
                        (reader.peek() == com.google.gson.stream.JsonToken.BEGIN_ARRAY || reader.peek() == com.google.gson.stream.JsonToken.BEGIN_OBJECT)) { found = true; break }
                    reader.skipValue()
                }
                if (!found) throw java.io.IOException("Invalid catalogue envelope")
            }
            if (reader.peek() != com.google.gson.stream.JsonToken.BEGIN_ARRAY) throw java.io.IOException("Expected catalogue array")
            reader.beginArray()
            while (reader.hasNext()) yield(com.google.gson.JsonParser.parseReader(reader))
            reader.endArray()
        }
    } finally { source.close(); if (!persistent) file?.delete() }
}
}
