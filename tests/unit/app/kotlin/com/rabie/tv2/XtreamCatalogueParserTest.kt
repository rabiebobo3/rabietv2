package com.rabie.tv2

import com.google.gson.Gson;
import com.rabie.tv2.data.sources.xtream.XtreamCatalogueParser;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.data.sources.*
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.data.sources.stalker.*
import com.rabie.tv2.data.repositories.*

class XtreamCatalogueParserTest {
    private fun compare(kind: String, json: String?, kids: Boolean = false, repeatLoad: Boolean = false): LegacyXtreamParser {
        val old = LegacyXtreamParser().apply { isKidsMode = kids }
        val actual = LegacyXtreamParser().apply { isKidsMode = kids }
        for (state in listOf(old, actual)) {
            state.xtLiveCats["c"] = "Live"; state.xtVodCats["c"] = "Movies"; state.xtSeriesCats["c"] = "Series"
        }
        val parser = XtreamCatalogueParser({ com.rabie.tv2.domain.model.ChannelRecord() }, { CatalogueJson135.elements(it) }, { it })
        repeat(if (repeatLoad) 2 else 1) {
            when (kind) {
                "live" -> old.parseXtreamLiveStreams(json)
                "movie" -> old.parseXtreamVodStreams(json)
                else -> old.parseXtreamSeriesList(json)
            }
            val target = when(kind) { "live" -> actual.live; "movie" -> actual.movie; else -> actual.series }
            val cats = when(kind) { "live" -> actual.xtLiveCats; "movie" -> actual.xtVodCats; else -> actual.xtSeriesCats }
            val emit: (com.rabie.tv2.domain.model.ChannelRecord) -> Unit = { ch -> actual.database.add(ch); target.getOrPut(ch.g) { arrayListOf() }.add(ch) }
            val allow: (com.rabie.tv2.domain.model.ChannelRecord) -> Boolean = { !kids || !actual.isAdultContent(it) }
            val seen = target.flatMap { (group, entries) -> entries.map { group + "\u0000" + it.id } }.toSet()
            when (kind) {
                "live" -> parser.live(json, "http://fixture", "user", "pass", cats, { actual.database.size }, allow, emit)
                "movie" -> parser.movies(json, "http://fixture", "user", "pass", cats, { actual.database.size }, allow, emit, seen)
                else -> parser.series(json, "http://fixture", "user", "pass", cats, { actual.database.size }, allow, emit, seen)
            }
        }
        val gson = Gson()
        assertEquals(gson.toJson(old.database), gson.toJson(actual.database))
        assertEquals(gson.toJson(old.live), gson.toJson(actual.live))
        assertEquals(gson.toJson(old.movie), gson.toJson(actual.movie))
        assertEquals(gson.toJson(old.series), gson.toJson(actual.series))
        return actual
    }
    @Test fun liveFieldsAndDefaultExtension() {
        val state = compare("live", """[{"stream_id":1,"name":"قناة","category_id":"c","stream_icon":"logo"}]""")
        assertEquals("http://fixture/live/user/pass/1.ts", state.database.single().u)
    }
    @Test fun movieFieldsAndExplicitExtension() {
        val state = compare("movie", """[{"stream_id":1,"category_id":"c","container_extension":"mkv"}]""")
        assertEquals("http://fixture/movie/user/pass/1.mkv", state.database.single().u)
    }
    @Test fun seriesFolderFieldsAndFallbackGroup() {
        val state = compare("series", """[{"series_id":42,"cover":"cover"}]""")
        assertEquals("xseries_42", state.database.single().id)
        assertEquals("مسلسلات", state.database.single().g)
    }
    @Test fun missingIdsAreSkipped() {
        for (kind in listOf("live", "movie", "series")) assertTrue(compare(kind, """[{"name":"no id"}]""").database.isEmpty())
    }
    @Test fun kidsFilterRetainsLegacyOrdering() {
        val state = compare("live", """[{"stream_id":1,"name":"adult"},{"stream_id":2,"name":"safe"}]""", kids = true)
        assertEquals(0, state.database.single().order)
    }
    @Test fun repeatMovieLoadDoesNotDuplicate() {
        assertEquals(1, compare("movie", """[{"stream_id":1}]""", repeatLoad = true).database.size)
    }
    @Test fun repeatSeriesLoadDoesNotDuplicate() {
        assertEquals(1, compare("series", """[{"series_id":1}]""", repeatLoad = true).database.size)
    }
    @Test fun repeatedLiveLoadRetainsExistingAppendBehaviour() {
        assertEquals(2, compare("live", """[{"stream_id":1}]""", repeatLoad = true).database.size)
    }
    @Test fun malformedItemKeepsPreviouslyParsedEntries() {
        assertEquals(1, compare("movie", """[{"stream_id":1},{"stream_id":null},{"stream_id":3}]""").database.size)
    }
    @Test fun wrappedCatalogueAndNullInput() {
        assertEquals(1, compare("live", """{"js":{"data":[{"stream_id":1}]}}""").database.size)
        assertTrue(compare("series", null).database.isEmpty())
    }
    @Test fun categoryParsingMatchesLegacyUpdates() {
        val json = """[{"category_id":"1","category_name":"عربي"},{"category_id":"","category_name":"ignored"},{"category_id":"1","category_name":"updated"}]"""
        val old = LegacyXtreamParser(); old.parseXtreamCategories(json, old.xtLiveCats)
        val actual = linkedMapOf<String,String>()
        XtreamCatalogueParser({ com.rabie.tv2.domain.model.ChannelRecord() }, { CatalogueJson135.elements(it) }, { it }).categories(json, actual)
        assertEquals(old.xtLiveCats, actual); assertEquals("updated", actual["1"])
    }
}
