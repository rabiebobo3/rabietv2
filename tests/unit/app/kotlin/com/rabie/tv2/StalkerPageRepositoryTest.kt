package com.rabie.tv2

import com.google.gson.Gson;
import com.rabie.tv2.data.sources.stalker.StalkerPageRepository.Kind;
import com.rabie.tv2.data.sources.stalker.StalkerPageRepository;
import com.rabie.tv2.domain.sources.TextRequestTransport;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.features.login.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.domain.catalogue.CataloguePageState
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.features.main.ui.MainUi.*

class StalkerPageRepositoryTest {

    @Test fun grouped191InsertionPreservesLockAndMutationOrder() {
        val events=mutableListOf<String>()
        lateinit var db:MutableList<com.rabie.tv2.domain.model.ChannelRecord>
        lateinit var groups:MutableMap<String,MutableList<com.rabie.tv2.domain.model.ChannelRecord>>
        db=object:java.util.ArrayList<com.rabie.tv2.domain.model.ChannelRecord>() {
            override fun add(value:com.rabie.tv2.domain.model.ChannelRecord):Boolean {
                assertTrue(Thread.holdsLock(this));assertFalse(Thread.holdsLock(groups))
                events.add("database:"+value.id);return super.add(value)
            }
        }
        groups=object:java.util.LinkedHashMap<String,MutableList<com.rabie.tv2.domain.model.ChannelRecord>>() {
            override fun get(key:String):MutableList<com.rabie.tv2.domain.model.ChannelRecord>? {
                assertTrue(Thread.holdsLock(this));events.add("get:"+key);return super.get(key)
            }
            override fun put(key:String,value:MutableList<com.rabie.tv2.domain.model.ChannelRecord>):MutableList<com.rabie.tv2.domain.model.ChannelRecord>? {
                assertTrue(Thread.holdsLock(this));assertFalse(Thread.holdsLock(db))
                events.add("put:"+key);return super.put(key,value)
            }
        }
        val entry=com.rabie.tv2.domain.model.ChannelRecord().apply {id="1";g="Group"}
        val accepted=StalkerPageRepository.accept191(entry,{db},{groups}) {
            assertEquals(0,it.order);assertFalse(Thread.holdsLock(db));assertFalse(Thread.holdsLock(groups))
            events.add("allow");true
        }
        assertTrue(accepted)
        assertEquals(listOf("allow","get:Group","database:1","get:Group","put:Group"),events)
        assertSame(entry,db.single());synchronized(groups) {assertSame(entry,groups["Group"]!!.single())}
        events.clear()
        val duplicate=com.rabie.tv2.domain.model.ChannelRecord().apply {id="1";g="Group"}
        assertFalse(StalkerPageRepository.accept191(duplicate,{db},{groups}) {events.add("allow");true})
        assertEquals(1,duplicate.order);assertEquals(listOf("allow","get:Group"),events)
        assertEquals(1,db.size)
        events.clear()
        assertFalse(StalkerPageRepository.accept191(com.rabie.tv2.domain.model.ChannelRecord(),{db},{groups}) {events.add("reject");false})
        assertEquals(listOf("reject"),events)
    }
    @Test fun grouped191InsertionRetainsPartialDatabaseWriteWhenGroupStorageThrows() {
        val db=mutableListOf<com.rabie.tv2.domain.model.ChannelRecord>()
        val groups=object:java.util.LinkedHashMap<String,MutableList<com.rabie.tv2.domain.model.ChannelRecord>>() {
            override fun put(key:String,value:MutableList<com.rabie.tv2.domain.model.ChannelRecord>):MutableList<com.rabie.tv2.domain.model.ChannelRecord>? {
                throw IllegalStateException("group-write")
            }
        }
        val entry=com.rabie.tv2.domain.model.ChannelRecord().apply {id="1";g="Group"}
        val outcome=runCatching {StalkerPageRepository.accept191(entry,{db},{groups}) {true}}
        assertTrue(outcome.exceptionOrNull() is IllegalStateException)
        assertSame(entry,db.single());assertTrue(groups.isEmpty())
    }
    private class Transport : TextRequestTransport {
        var url = ""
        lateinit var success: (String) -> Unit
        lateinit var failure: (String?) -> Unit
        override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
            this.url = url; success = onSuccess; failure = onError
        }
    }
    private fun compare(json: String, kind: Kind, kids: Boolean = false, preexisting: Boolean = false): LegacyStalkerPageHandler {
        val before = LegacyStalkerPageHandler().apply { isKidsMode = kids }
        val after = LegacyStalkerPageHandler().apply { isKidsMode = kids }
        if (preexisting) for (state in listOf(before, after)) {
            val ch = com.rabie.tv2.domain.model.ChannelRecord().apply { id = if (kind == Kind.MOVIE) "1" else "series_1"; g = "Group" }
            state.database.add(ch)
            (if (kind == Kind.MOVIE) state.movie else state.series)["Group"] = arrayListOf(ch)
        }
        if (kind == Kind.MOVIE) before.movie(json, "cat", "Group") else before.series(json, "cat", "Group")
        val target = if (kind == Kind.MOVIE) after.movie else after.series
        val transport = Transport()
        StalkerPageRepository(transport) { com.rabie.tv2.domain.model.ChannelRecord() }.load("http://portal", "cat", "Group", 3, kind,
            nextOrder = { after.database.size }, allow = { !kids || !after.isAdultContent(it) },
            exists = { ch -> target[ch.g]?.any { it.id != null && it.id == ch.id } ?: false },
            emit = { ch -> after.database.add(ch); target.getOrPut(ch.g) { arrayListOf() }.add(ch) },
            progress = { after.progress++ }, finish = { done ->
                if (kind == Kind.MOVIE) { if (done) after.stDoneM = true; after.stInFlightM-- }
                else { if (done) after.stDoneS = true; after.stInFlightS-- }
                after.pumps++
            })
        transport.success(json)
        val gson = Gson()
        assertEquals(gson.toJson(before.database), gson.toJson(after.database))
        assertEquals(gson.toJson(before.movie), gson.toJson(after.movie))
        assertEquals(gson.toJson(before.series), gson.toJson(after.series))
        assertEquals(before.stDoneM, after.stDoneM); assertEquals(before.stDoneS, after.stDoneS)
        assertEquals(before.stInFlightM, after.stInFlightM); assertEquals(before.stInFlightS, after.stInFlightS)
        assertEquals(before.progress, after.progress); assertEquals(before.pumps, after.pumps)
        return after
    }
    private fun list(count: Int) = "{\"js\":[" + (1..count).joinToString(",") { "{\"id\":\"$it\",\"name\":\"Item$it\"}" } + "]}"
    @Test fun movieFieldsAndLogoFallbackMatchLegacy() {
        val c = compare("""{"js":[{"id":"1","name":"فيلم","cmd":"ffmpeg abc","screenshot_uri":"","cover":"cover"}]}""", Kind.MOVIE).database.single()
        assertEquals("cover", c.l); assertEquals("ffmpeg abc", c.u); assertEquals("movie", c.streamType)
    }
    @Test fun seriesFieldsAndEmptyScreenshotRemainDifferentFromMovies() {
        val c = compare("""{"js":[{"id":"1","screenshot_uri":"","cover":"cover"}]}""", Kind.SERIES).database.single()
        assertEquals("", c.l); assertEquals("1", c.u); assertEquals("series_1", c.id)
        assertEquals("cat", c.categoryId); assertEquals("1", c.isF)
    }
    @Test fun pageLengthBoundaryKeepsOriginalStopPolicy() {
        for (kind in Kind.values()) for (size in listOf(0, 1, 13, 14, 15)) {
            val result = compare(list(size), kind)
            assertEquals(size < 14, if (kind == Kind.MOVIE) result.stDoneM else result.stDoneS)
        }
    }
    @Test fun priorDuplicateDoesNotConsumeOrderOrAppendAgain() {
        for (kind in Kind.values()) assertEquals(1, compare(list(1), kind, preexisting = true).database.size)
    }
    @Test fun duplicatesWithinPageRemainSingleEntry() {
        for (kind in Kind.values()) assertEquals(1, compare("""{"js":[{"id":"1"},{"id":"1"}]}""", kind).database.size)
    }
    @Test fun kidsRejectionRetainsFollowingOrder() {
        for (kind in Kind.values()) {
            val c = compare("""{"js":[{"id":"1","name":"adult"},{"id":"2","name":"safe"}]}""", kind, kids = true).database.single()
            assertEquals(0, c.order)
        }
    }
    @Test fun malformedItemPreservesEarlierResultsAndCompletesAsFailure() {
        for (kind in Kind.values()) assertEquals(1, compare("""{"js":[{"id":"1"},null,{"id":"3"}]}""", kind).database.size)
    }
    @Test fun unsupportedMissingAndBrokenEnvelopesMatchLegacyCompletion() {
        for (kind in Kind.values()) for (json in listOf("bad", "{}", "{\"js\":null}", "{\"js\":{}}")) compare(json, kind)
    }
    @Test fun dataEnvelopeAndFallbackNamesMatchLegacy() {
        assertEquals("فيلم", compare("""{"js":{"data":[{"id":"1"}]}}""", Kind.MOVIE).database.single().n)
        assertEquals("مسلسل", compare("""{"js":{"data":[{"id":"1"}]}}""", Kind.SERIES).database.single().n)
    }
    @Test fun urlEncodesCategoryAndKeepsRequestedPage() {
        for (kind in Kind.values()) {
            val t = Transport()
            StalkerPageRepository(t) { com.rabie.tv2.domain.model.ChannelRecord() }.load("h", "a:b", "g", 7, kind, { 0 }, { true }, { false }, {}, {}, {})
            assertEquals("h/server/load.php?type=${kind.type}&action=get_ordered_list&category=a%3Ab&genre=a%3Ab&p=7&JsHttpRequest=1-xml", t.url)
        }
    }
    @Test fun networkFailureMarksDoneWithoutProgressOrParsing() {
        val t = Transport(); val results = arrayListOf<Boolean>()
        StalkerPageRepository(t) { com.rabie.tv2.domain.model.ChannelRecord() }.load("h", "c", "g", 1, Kind.MOVIE,
            { fail(); 0 }, { fail(); true }, { fail(); false }, { fail() }, { fail() }, { results.add(it) })
        t.failure("error"); assertEquals(listOf(true), results)
    }
    @Test fun legacyLoadIgnoresDuplicateSuccessAndLateFailureCallbacks() {
        val transport = Transport()
        var emitted = 0
        var progress = 0
        var failures = 0
        val finishes = mutableListOf<Boolean>()
        StalkerPageRepository(transport, { ChannelRecord() }, { true }, onFailure = { failures++ }).load(
            "h", "c", "g", 1, Kind.MOVIE, { emitted }, { true }, { false },
            { emitted++ }, { progress++ }, { finishes.add(it) })
        transport.success("""{"js":[{"id":"1"}]}""")
        transport.success("""{"js":[{"id":"2"}]}""")
        transport.failure("late")
        assertEquals(1, emitted)
        assertEquals(1, progress)
        assertEquals(0, failures)
        assertEquals(1, finishes.size)
    }

    @Test fun legacyLoadCompletionConsumerExceptionIsNotRetried() {
        val transport = Transport()
        var finishes = 0
        val repository = StalkerPageRepository(transport, { ChannelRecord() })
        repository.load("h", "c", "g", 1, Kind.MOVIE, { 0 }, { true }, { false }, {}, {}, {
            finishes++
            throw IllegalStateException("consumer")
        })
        val outcome = runCatching { transport.success("""{"js":[]}""") }
        assertTrue(outcome.exceptionOrNull() is IllegalStateException)
        transport.failure("late")
        assertEquals(1, finishes)
    }

    @Test fun legacyLoadSynchronousDispatchFailureCompletesOnlyOnce() {
        var failures = 0
        var finishes = 0
        val transport = object : TextRequestTransport {
            override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
                throw IllegalStateException("dispatch")
            }
        }
        StalkerPageRepository(transport, { ChannelRecord() }, { true }, onFailure = { failures++ }).load(
            "h", "c", "g", 1, Kind.MOVIE, { 0 }, { true }, { false }, {}, {}, { finishes++ })
        assertEquals(1, failures)
        assertEquals(1, finishes)
    }

    @Test fun actual191PageAdaptersRetainRowsCountersAndQueuedUi() {
        val rows=listOf("{\"id\":\"1\",\"name\":\"normal\",\"cmd\":\"raw\",\"cover\":\"fallback\",\"is_series\":1}",
            "{\"id\":\"1\",\"name\":\"duplicate\"}",
            "{\"id\":\"2\",\"name\":\"adult\",\"screenshot_uri\":\"\",\"cover\":\"fallback\"}","{}")
        val replies=listOf<String?>(null,"bad","{}","{\"js\":[]}","{\"js\":{\"data\":[]}}",
            "{\"js\":["+rows.joinToString(",")+"]}",
            "{\"js\":{\"data\":["+rows.joinToString(",")+"],\"total_items\":400,\"max_page_items\":1}}",
            "{\"js\":["+rows[0]+",null]}",
            "{\"js\":["+List(14){rows[0].replace("\"1\"","\"$it\"")}.joinToString(",")+"]}")
        for(isMovie in listOf(false,true)) for(kids in listOf(false,true))
            for(seed in listOf(false,true)) for(reply in replies) {
                val before=PageEntryScreen191().apply {isKidsMode=kids}
                val after=PageEntryScreen191().apply {isKidsMode=kids}
                if(seed) for(screen in listOf(before,after)) {
                    val ch=com.rabie.tv2.domain.model.ChannelRecord().apply {id=if(isMovie) "1" else "series_1";g="Group"}
                    screen.database.add(ch)
                    (if(isMovie)screen.movie else screen.series)["Group"]=mutableListOf(ch)
                }
                if(isMovie) {
                    before.frozenloadStalkerMoviesPage("cat&x=1","Group",3)
                    after.loadStalkerMoviesPage("cat&x=1","Group",3)
                } else {
                    before.frozenloadStalkerSeriesPage("cat&x=1","Group",3)
                    after.loadStalkerSeriesPage("cat&x=1","Group",3)
                }
                if(reply==null) {before.failure("error");after.failure("error")}
                else {before.success(reply);after.success(reply)}
                assertEquals(before.urls,after.urls)
                assertEquals(Gson().toJson(before.database),Gson().toJson(after.database))
                assertEquals(Gson().toJson(before.movie),Gson().toJson(after.movie))
                assertEquals(Gson().toJson(before.series),Gson().toJson(after.series))
                assertEquals(before.stDoneM,after.stDoneM);assertEquals(before.stDoneS,after.stDoneS)
                assertEquals(before.stInFlightM,after.stInFlightM);assertEquals(before.stInFlightS,after.stInFlightS)
                assertEquals(before.progress,after.progress);assertEquals(before.events,after.events)
                assertEquals(before.ui.size,after.ui.size)
                before.ui.forEach {it()};after.ui.forEach {it()}
                assertEquals(before.events,after.events)
            }
    }
    @Test fun pageEntryFactoriesRetain191OrderAndMovieSeriesDistinction() {
        val movie=StalkerPageRepository.mapMovie191(org.json.JSONObject("{\"id\":\"9\",\"is_series\":1,\"screenshot_uri\":\"\",\"cover\":\"fallback\"}"),"Group") {com.rabie.tv2.domain.model.ChannelRecord()}
        assertEquals("movie",movie.streamType);assertEquals("0",movie.isF);assertEquals("fallback",movie.l)
        val series=StalkerPageRepository.mapSeries191(org.json.JSONObject("{\"id\":\"9\",\"cmd\":\"\",\"screenshot_uri\":\"\",\"cover\":\"fallback\"}"),"cat","Group") {com.rabie.tv2.domain.model.ChannelRecord()}
        assertEquals("series_9",series.id);assertEquals("9",series.u);assertEquals("",series.l)
        var creates=0
        StalkerPageRepository.mapSeries191(org.json.JSONObject(),"cat","Group") {creates++;com.rabie.tv2.domain.model.ChannelRecord()}
        assertEquals(1,creates)
    }

    @Test fun actualPageResponseKeepsExceptionBoundaryAndLateSharedCounters() {
        for(movie in listOf(false,true)) for(throwProgress in listOf(false,true))
            for(empty in listOf(false,true)) {
                val before=PageEntryScreen191().apply {this.throwProgress=throwProgress}
                val after=PageEntryScreen191().apply {this.throwProgress=throwProgress}
                if(movie) {before.frozenloadStalkerMoviesPage("cat","Group",1);after.loadStalkerMoviesPage("cat","Group",1)}
                else {before.frozenloadStalkerSeriesPage("cat","Group",1);after.loadStalkerSeriesPage("cat","Group",1)}
                // A refresh may change fields while response is pending: do not capture a counter snapshot.
                for(screen in listOf(before,after)) {screen.stInFlightM=7;screen.stInFlightS=8;screen.stDoneM=true;screen.stDoneS=true}
                val response=if(empty) "{\"js\":[]}" else "{\"js\":["+List(14){"{\"id\":\"$it\"}"}.joinToString(",")+"]}"
                val a=runCatching {before.success(response)};val b=runCatching {after.success(response)}
                assertEquals(a.exceptionOrNull()?.javaClass,b.exceptionOrNull()?.javaClass)
                assertEquals(before.stInFlightM,after.stInFlightM);assertEquals(before.stInFlightS,after.stInFlightS)
                assertEquals(before.stDoneM,after.stDoneM);assertEquals(before.stDoneS,after.stDoneS)
                assertEquals(before.events,after.events);assertEquals(before.ui.size,after.ui.size)
                assertEquals(Gson().toJson(before.database),Gson().toJson(after.database))
            }
    }
    @Test fun shared191PageHandlerDeliversOneCompletionForSuccessAndNetworkError() {
        val screen=PageEntryScreen191();val transport=screen.legacyStalkerText191()
        var finishes=0
        StalkerPageRepository.loadPage191("exact",transport,{true},{},{finishes++;throw IllegalStateException("finish")})
        val response=runCatching {screen.success("{\"js\":[]}")}
        assertTrue(response.exceptionOrNull() is IllegalStateException);assertEquals(1,finishes)
        finishes=0
        val errorScreen=PageEntryScreen191()
        val errorTransport=errorScreen.legacyStalkerText191()
        StalkerPageRepository.loadPage191("exact",errorTransport,{true},{},{finishes++;throw IllegalStateException("finish")})
        val error=runCatching {errorScreen.failure("network")}
        assertTrue(error.exceptionOrNull() is IllegalStateException);assertEquals(1,finishes)
    }

    @Test fun shared191PageHandlerConsumesOnlyFirstTerminalTransportCallback() {
        val screen = PageEntryScreen191()
        val transport = screen.legacyStalkerText191()
        var accepted = 0
        var progress = 0
        var finishes = 0
        StalkerPageRepository.loadPage191("exact", transport,
            { accepted++; true }, { progress++ }, { finishes++ })
        val response = "{\"js\":[{\"id\":\"1\"}]}"
        screen.success(response)
        screen.success(response)
        screen.failure("late-error")
        assertEquals(1, accepted)
        assertEquals(1, progress)
        assertEquals(1, finishes)
    }

    @Test fun shared191PageHandlerCompletesSynchronousDispatchFailureOnce() {
        var finishes = 0
        val transport = object : TextRequestTransport {
            override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
                throw IllegalStateException("dispatch")
            }
        }
        StalkerPageRepository.loadPage191("exact", transport, { true }, {}, { stop ->
            assertTrue(stop)
            finishes++
        })
        assertEquals(1, finishes)
    }

    @Test fun shared191PageHandlerPreservesCompletionExceptionWithoutRetry() {
        val screen = PageEntryScreen191()
        val transport = screen.legacyStalkerText191()
        var finishes = 0
        StalkerPageRepository.loadPage191("exact", transport, { true }, {}, {
            finishes++
            throw IllegalStateException("finish")
        })
        val result = runCatching { screen.success("{\"js\":[]}") }
        assertTrue(result.exceptionOrNull() is IllegalStateException)
        assertEquals(1, finishes)
        screen.success("{\"js\":[]}")
        screen.failure("late")
        assertEquals(1, finishes)
    }

}

internal fun PageEntryScreen191.loadStalkerMoviesPage(categoryId: String, categoryName: String, page: Int) { var url: String = stalkerBasePath +       "/server/load.php?type=vod&action=get_ordered_list&genre="       + categoryId +       "&p="       + page +       "&JsHttpRequest=1-xml"      ; com.rabie.tv2.data.sources.stalker.StalkerPageRepository.loadPage191(
        url, legacyStalkerText191(),
        accept = accept@{ item -> var ch: com.rabie.tv2.domain.model.ChannelRecord = com.rabie.tv2.data.sources.stalker.StalkerPageRepository.mapMovie191(item, categoryName) { com.rabie.tv2.domain.model.ChannelRecord() }; com.rabie.tv2.data.sources.stalker.StalkerPageRepository.accept191(
            ch, database = { database }, groups = { movie },
            allow = { entry -> !(isKidsMode && isAdultContent(entry)) }
        ) },
        progress = { bumpCatLoading() },
        finish = { stop -> stalkerMoviePageState.complete191(stop); runOnUiThread({ ->  pumpStalkerMovies(categoryId, categoryName) }); }
    ) }
internal fun PageEntryScreen191.frozenloadStalkerMoviesPage(categoryId: String, categoryName: String, page: Int) { var url: String = stalkerBasePath +       "/server/load.php?type=vod&action=get_ordered_list&genre="       + categoryId +       "&p="       + page +       "&JsHttpRequest=1-xml"      ; legacyStalkerText191().get(url, success@{ response ->  try { var items: org.json.JSONArray? = null; var obj: org.json.JSONObject = org.json.JSONObject(response); var js: Any = obj.get(      "js"      ); if (js is org.json.JSONArray) items = js as org.json.JSONArray; else if (js is org.json.JSONObject) { var j: org.json.JSONObject = js as org.json.JSONObject; if (j!!.has(      "data"      )) items = j!!.getJSONArray(      "data"      ); }; if (items == null || items!!.length() == 0) { stDoneM = true; stInFlightM--; runOnUiThread({ ->  pumpStalkerMovies(categoryId, categoryName) }); return@success; }; var addedM: Int = 0; for (i in 0 until items!!.length()) { var item: org.json.JSONObject = items!!.getJSONObject(i); var ch: com.rabie.tv2.domain.model.ChannelRecord = com.rabie.tv2.domain.model.ChannelRecord(); ch.n = item.optString(      "name"      ,       "\u0641\u064a\u0644\u0645"      ); ch.u = item.optString(      "cmd"      ,       ""      ); ch.g = categoryName; ch.l = item.optString(      "screenshot_uri"      ,       ""      ); if (ch.l.isEmpty()) ch.l = item.optString(      "cover"      ,       ""      ); ch.id = item.optString(      "id"      ,       ""      ); ch.pid =       "root"      ; ch.isF =       "0"      ; ch.streamType =       "movie"      ; ch.order = database.size; if (isKidsMode && isAdultContent(ch)) continue; var dupM: Boolean = false; synchronized (movie) { var exM: MutableList<com.rabie.tv2.domain.model.ChannelRecord>? = movie.get(ch.g); if (exM != null) for (xM in exM) if (xM.id != null && xM.id.equals(ch.id)) { dupM = true; break; } }; if (!dupM) { synchronized (database) { database.add(ch); }; synchronized (movie) { movie.getOrPut(ch.g) { java.util.Collections.synchronizedList(ArrayList<com.rabie.tv2.domain.model.ChannelRecord>()) } .add(ch); }; addedM++; } }; bumpCatLoading(); if (addedM == 0 || items!!.length() < 14) stDoneM = true; stInFlightM--; runOnUiThread({ ->  pumpStalkerMovies(categoryId, categoryName) }); } catch (e: Exception) { stDoneM = true; stInFlightM--; runOnUiThread({ ->  pumpStalkerMovies(categoryId, categoryName) }); } }, { error ->  stDoneM = true; stInFlightM--; runOnUiThread({ ->  pumpStalkerMovies(categoryId, categoryName) }); }) }

internal fun PageEntryScreen191.loadStalkerSeriesPage(categoryId: String, categoryName: String, page: Int) { var url: String = stalkerBasePath +       "/server/load.php?type=series&action=get_ordered_list&genre="       + categoryId +       "&p="       + page +       "&JsHttpRequest=1-xml"      ; com.rabie.tv2.data.sources.stalker.StalkerPageRepository.loadPage191(
        url, legacyStalkerText191(),
        accept = accept@{ item -> var sCh: com.rabie.tv2.domain.model.ChannelRecord = com.rabie.tv2.data.sources.stalker.StalkerPageRepository.mapSeries191(item, categoryId, categoryName) { com.rabie.tv2.domain.model.ChannelRecord() }; com.rabie.tv2.data.sources.stalker.StalkerPageRepository.accept191(
            sCh, database = { database }, groups = { series },
            allow = { entry -> !(isKidsMode && isAdultContent(entry)) }
        ) },
        progress = { bumpCatLoading() },
        finish = { stop -> stalkerSeriesPageState.complete191(stop); runOnUiThread({ ->  pumpStalkerSeries(categoryId, categoryName) }); }
    ) }
internal fun PageEntryScreen191.frozenloadStalkerSeriesPage(categoryId: String, categoryName: String, page: Int) { var url: String = stalkerBasePath +       "/server/load.php?type=series&action=get_ordered_list&genre="       + categoryId +       "&p="       + page +       "&JsHttpRequest=1-xml"      ; legacyStalkerText191().get(url, success@{ response ->  try { var items: org.json.JSONArray? = null; var obj: org.json.JSONObject = org.json.JSONObject(response); var js: Any = obj.get(      "js"      ); if (js is org.json.JSONArray) items = js as org.json.JSONArray; else if (js is org.json.JSONObject) { var j: org.json.JSONObject = js as org.json.JSONObject; if (j!!.has(      "data"      )) items = j!!.getJSONArray(      "data"      ); }; if (items == null || items!!.length() == 0) { stDoneS = true; stInFlightS--; runOnUiThread({ ->  pumpStalkerSeries(categoryId, categoryName) }); return@success; }; var addedS: Int = 0; for (i in 0 until items!!.length()) { var item: org.json.JSONObject = items!!.getJSONObject(i); var seriesId: String = item.optString(      "id"      ,       ""      ); var seriesName: String = item.optString(      "name"      ,       "\u0645\u0633\u0644\u0633\u0644"      ); var seriesLogo: String = item.optString(      "screenshot_uri"      , item.optString(      "cover"      ,       ""      )); var cmd: String = item.optString(      "cmd"      ,       ""      ); if (cmd == null || cmd.isEmpty()) cmd = seriesId; var sCh: com.rabie.tv2.domain.model.ChannelRecord = com.rabie.tv2.domain.model.ChannelRecord(); sCh.n = seriesName; sCh.u = cmd; sCh.g = categoryName; sCh.l = seriesLogo; sCh.id =       "series_"       + seriesId; sCh.pid =       "root"      ; sCh.isF =       "1"      ; sCh.streamType =       "series"      ; sCh.streamId = seriesId; sCh.categoryId = categoryId; sCh.order = database.size; if (isKidsMode && isAdultContent(sCh)) continue; var dupS1: Boolean = false; synchronized (series) { var exS1: MutableList<com.rabie.tv2.domain.model.ChannelRecord>? = series.get(sCh.g); if (exS1 != null) for (xS1 in exS1) if (xS1.id != null && xS1.id.equals(sCh.id)) { dupS1 = true; break; } }; if (!dupS1) { synchronized (database) { database.add(sCh); }; synchronized (series) { series.getOrPut(sCh.g) { java.util.Collections.synchronizedList(ArrayList<com.rabie.tv2.domain.model.ChannelRecord>()) } .add(sCh); }; addedS++; } }; bumpCatLoading(); if (addedS == 0 || items!!.length() < 14) stDoneS = true; stInFlightS--; runOnUiThread({ ->  pumpStalkerSeries(categoryId, categoryName) }); } catch (e: Exception) { stDoneS = true; stInFlightS--; runOnUiThread({ ->  pumpStalkerSeries(categoryId, categoryName) }); } }, { error ->  stDoneS = true; stInFlightS--; runOnUiThread({ ->  pumpStalkerSeries(categoryId, categoryName) }); }) }

internal class PageEntryScreen191 {
    val database=mutableListOf<com.rabie.tv2.domain.model.ChannelRecord>()
    val movie=mutableMapOf<String,MutableList<com.rabie.tv2.domain.model.ChannelRecord>>()
    val series=mutableMapOf<String,MutableList<com.rabie.tv2.domain.model.ChannelRecord>>()
    var isKidsMode=false;var stalkerBasePath="http://fixture/"
    val stalkerMoviePageState=com.rabie.tv2.domain.catalogue.CataloguePageState().apply {inFlight=3}
    val stalkerSeriesPageState=com.rabie.tv2.domain.catalogue.CataloguePageState().apply {inFlight=3}
    var stDoneM:Boolean
        get()=stalkerMoviePageState.done
        set(value) {stalkerMoviePageState.done=value}
    var stDoneS:Boolean
        get()=stalkerSeriesPageState.done
        set(value) {stalkerSeriesPageState.done=value}
    var stInFlightM:Int
        get()=stalkerMoviePageState.inFlight
        set(value) {stalkerMoviePageState.inFlight=value}
    var stInFlightS:Int
        get()=stalkerSeriesPageState.inFlight
        set(value) {stalkerSeriesPageState.inFlight=value}
    var throwProgress=false;var throwQueueOnce=false
    var progress=0;val events=mutableListOf<String>();val ui=mutableListOf<()->Unit>()
    val urls=mutableListOf<String>();lateinit var success:(String)->Unit;lateinit var failure:(String?)->Unit
    fun isAdultContent(ch:com.rabie.tv2.domain.model.ChannelRecord):Boolean {events.add("allow:"+ch.id);return ch.n.contains("adult")}
    fun bumpCatLoading() {progress++;events.add("progress");if(throwProgress) throw IllegalStateException("progress")}
    fun runOnUiThread(work:()->Unit) {events.add("queue");if(throwQueueOnce) {throwQueueOnce=false;throw IllegalStateException("queue")};ui.add(work)}
    fun pumpStalkerMovies(id:String,name:String) {events.add("pumpM:$id:$name:$stInFlightM:$stDoneM")}
    fun pumpStalkerSeries(id:String,name:String) {events.add("pumpS:$id:$name:$stInFlightS:$stDoneS")}
}
private fun PageEntryScreen191.legacyStalkerText191():TextRequestTransport = object:TextRequestTransport {
    override fun get(url:String,onSuccess:(String)->Unit,onError:(String?)->Unit) {
        urls.add(url);success=onSuccess;failure=onError
    }
}
