package com.rabie.tv2

import com.google.gson.Gson;
import com.google.gson.JsonParser;
import com.rabie.tv2.data.repositories.catalogue.GsonSmartCacheCodec;
import com.rabie.tv2.domain.catalogue.SmartCacheSnapshot;
import java.io.StringReader;
import java.io.StringWriter;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.features.login.*
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.data.sources.*
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.data.sources.stalker.*
import com.rabie.tv2.data.repositories.*

class SmartCacheCodecTest {
    private val codec = GsonSmartCacheCodec(com.rabie.tv2.domain.model.ChannelRecord::class.java)
    private fun channel(id: Int) = com.rabie.tv2.domain.model.ChannelRecord().apply {
        this.id = "$id"; n = "قناة$id"; u = "http://fixture/$id?a=1&b=2"; g = "مجموعة"
        l = "http://fixture/logo"; pid = "root"; isF = "0"; streamType = "live"
        streamId = "$id"; added = "100"; desc = "وصف"; rating = "5"; year = "2026"
        categoryId = "cat"; movieId = "film"; seasonId = "season"; cmd = "ffmpeg $u"
        order = id; isDeleted = false; watchedAt = 123L; resumePos = 456L
    }
    private fun categories() = SmartCacheSnapshot<com.rabie.tv2.domain.model.ChannelRecord>().apply {
        stalkerMovieCategories["m"] = "أفلام"; stalkerSeriesCategories["s"] = "مسلسلات"
        stalkerGenres["g"] = "قنوات"; xtLiveCats["l"] = "Live"
        xtVodCats["v"] = "VOD"; xtSeriesCats["x"] = "Series"
    }
    private fun encode(entries: List<com.rabie.tv2.domain.model.ChannelRecord>, meta: SmartCacheSnapshot<com.rabie.tv2.domain.model.ChannelRecord> = categories()): String {
        val writer = StringWriter()
        codec.write(writer, { start, count -> entries.drop(start).take(count).toMutableList() }, meta, 177L, "server1")
        return writer.toString()
    }
    private fun decode(text: String) = codec.read(StringReader(text)) { fail("Unexpected read error: $it") }

    @Test fun writerMatchesLegacyByteForByte() {
        val entries = (0 until 2501).map(::channel); val metadata = categories(); val old = StringWriter()
        LegacySmartCacheWriter.write(old, { start, count -> entries.drop(start).take(count).toMutableList() }, metadata, 177L, "server1")
        assertEquals(old.toString(), encode(entries, metadata))
    }
    @Test fun everyPersistedChannelFieldRoundTrips() {
        val entries = listOf(channel(1), channel(2).apply { isDeleted = true })
        assertEquals(Gson().toJson(entries), Gson().toJson(decode(encode(entries)).entries))
    }
    @Test fun allSixCategoryMapsRoundTrip() {
        val expected = categories(); val actual = decode(encode(emptyList(), expected))
        assertEquals(expected.stalkerMovieCategories, actual.stalkerMovieCategories)
        assertEquals(expected.stalkerSeriesCategories, actual.stalkerSeriesCategories)
        assertEquals(expected.stalkerGenres, actual.stalkerGenres)
        assertEquals(expected.xtLiveCats, actual.xtLiveCats)
        assertEquals(expected.xtVodCats, actual.xtVodCats)
        assertEquals(expected.xtSeriesCats, actual.xtSeriesCats)
    }
    @Test fun categoryOrderRetainedForStalkerMoviesAndSeries() {
        val metadata = categories(); metadata.stalkerMovieCategories["a"] = "second"
        metadata.stalkerSeriesCategories["a"] = "second"
        val result = decode(encode(emptyList(), metadata))
        assertEquals(listOf("m", "a"), result.stalkerMovieCategories.keys.toList())
        assertEquals(listOf("s", "a"), result.stalkerSeriesCategories.keys.toList())
    }
    @Test fun oldMinimalCacheRemainsReadable() {
        assertEquals("old", decode("{\"database\":[{\"id\":\"old\",\"n\":\"Old channel\"}]}").entries.single().id)
    }
    @Test fun unknownEnvelopeFieldsAreIgnored() {
        assertEquals(1, decode("{\"future\":{\"nested\":[1,2]},\"database\":[{\"id\":\"1\"}]}").entries.size)
    }
    @Test fun timestampAndServerIdFieldNamesStayUnchanged() {
        val json = JsonParser.parseString(encode(emptyList())).asJsonObject
        assertEquals(177L, json["timestamp"].asLong); assertEquals("server1", json["serverId"].asString)
        assertEquals(9, json.size())
    }
    @Test fun malformedEnvelopeReturnsPartialResultAndReportsError() {
        var error: Throwable? = null
        val result = codec.read(StringReader("{\"database\":[{\"id\":\"first\"}],\"broken\":")) { error = it }
        assertEquals("first", result.entries.single().id); assertNotNull(error)
    }
    @Test fun nullEntriesRetainLegacySkipBehaviour() {
        assertEquals("1", decode("{\"database\":[null,{\"id\":\"1\"}]}").entries.single().id)
    }
    @Test fun readerClosedOnSuccessfulRead() {
        var closed = false
        val reader = object : StringReader("{\"database\":[]}") { override fun close() { closed = true; super.close() } }
        codec.read(reader) { fail() }; assertTrue(closed)
    }
    @Test fun readerClosedOnFailure() {
        var closed = false
        val reader = object : StringReader("not-json") { override fun close() { closed = true; super.close() } }
        codec.read(reader) {}; assertTrue(closed)
    }
    @Test fun writerClosedOnSerializationFailure() {
        var closed = false
        val writer = object : java.io.Writer() {
            override fun write(buffer: CharArray, offset: Int, length: Int) { throw java.io.IOException("disk failed") }
            override fun flush() {}
            override fun close() { closed = true }
        }
        try { codec.write(writer, { _, _ -> mutableListOf() }, categories(), 0L, "s"); fail() }
        catch (_: java.io.IOException) {}
        assertTrue(closed)
    }
}
