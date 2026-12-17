package com.rabie.tv2

import com.google.gson.Gson;
import com.rabie.tv2.data.sources.StalkerEpisodesRepository;
import com.rabie.tv2.data.sources.StalkerSeriesTreeRepository;
import com.rabie.tv2.domain.sources.TextRequestTransport;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.core.memory.*
import com.rabie.tv2.features.login.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.data.sources.StalkerResponseDecoder
import com.rabie.tv2.data.sources.VolleyStalkerTransport
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.sources.*
import com.rabie.tv2.domain.sources.StalkerSeasonIdentity
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.presentation.home.*
class StalkerTreeRequestsTest {
    private class Transport : TextRequestTransport {
        val urls = arrayListOf<String>()
        lateinit var success: (String) -> Unit
        lateinit var failure: (String?) -> Unit
        override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
            urls.add(url); success = onSuccess; failure = onError
        }
    }
    private data class Result(val entries: List<com.rabie.tv2.domain.model.ChannelRecord>, val urls: List<String>, val completions: Int)
    private fun compare(responses: List<String?>, seasonId: String = "2", kids: Boolean = false, existing: Boolean = false): Result {
        val oldTransport = Transport(); val transport = Transport()
        val old = LegacyStalkerEpisodesRequest(oldTransport).apply { isKidsMode = kids }
        val entries = arrayListOf<com.rabie.tv2.domain.model.ChannelRecord>(); var beforeDone = 0; var done = 0
        if (existing) {
            fun seed() = com.rabie.tv2.domain.model.ChannelRecord().apply { id = "ep_42_folder_1"; pid = "folder"; streamType = "episode" }
            old.database.add(seed()); entries.add(seed())
        }
        val urls = arrayListOf("first", "second")
        old.fetchStalkerEpisodesRequest(urls, 0, "42", seasonId, "folder", "Genre", "Cover", "Season", Runnable { beforeDone++ })
        StalkerEpisodesRepository(transport) { com.rabie.tv2.domain.model.ChannelRecord() }.load(urls, 0, "42", seasonId, "folder", "Genre", "Cover",
            exists = { id -> entries.any { it.id == id } },
            allow = { !kids || !it.n.contains("adult") },
            emit = { it.order = entries.size; entries.add(it) },
            hasEpisodes = { entries.any { it.pid == "folder" && it.streamType == "episode" && !it.isDeleted } },
            onDone = { done++ })
        for (response in responses) {
            if (response == null) { oldTransport.failure("error"); transport.failure("error") }
            else { oldTransport.success(response); transport.success(response) }
            assertEquals(oldTransport.urls, transport.urls)
            assertEquals(Gson().toJson(old.database), Gson().toJson(entries))
            assertEquals(beforeDone, done)
        }
        return Result(entries, transport.urls, done)
    }
    @Test fun scalarAndObjectEpisodeFieldsMatchFrozenHandler() {
        val result = compare(listOf("""{"js":{"data":[{"id":"series:2","season_number":"2","series":["1",2,null,{"id":"3","name":"عربي","cmd":"cmd3"}]}]}}"""))
        assertEquals(3, result.entries.size); assertEquals(1, result.completions)
        assertEquals("cmd3", result.entries.last().cmd); assertEquals("", result.entries.last().u)
        assertEquals("series:2", result.entries.last().seasonId)
    }
    @Test fun wrongSeasonFallsBackToNextCandidate() {
        val result = compare(listOf("""{"js":[{"id":"1","series":[1]}]}""", """{"js":[{"id":"2","series":[2]}]}"""))
        assertEquals(listOf("first", "second"), result.urls); assertEquals("2", result.entries.single().streamId)
    }
    @Test fun invalidAndEmptyRepliesExhaustCandidates() {
        for (first in listOf("", "not-json", "{}", "{\"js\":null}", "{\"js\":{}}")) {
            val result = compare(listOf(first, "{\"js\":[]}"))
            assertEquals(1, result.completions); assertTrue(result.entries.isEmpty())
        }
    }
    @Test fun networkFailureFallsBackAndCompletesOnFinalFailure() {
        val result = compare(listOf(null, null)); assertEquals(1, result.completions)
        assertEquals(listOf("first", "second"), result.urls)
    }
    @Test fun duplicatesKeepExistingEpisodeAndAllowCompletion() {
        val result = compare(listOf("""{"js":[{"id":"2","series":[1,1]}]}"""), existing = true)
        assertEquals(1, result.entries.size); assertEquals(1, result.completions)
    }
    @Test fun matchingSeasonCanCompleteUsingCachedEpisodes() {
        val result = compare(listOf("""{"js":[{"id":"2","series":[]}]}"""), existing = true)
        assertEquals(listOf("first"), result.urls); assertEquals(1, result.completions)
    }
    @Test fun kidsFilterKeepsAllowedEpisodeOrder() {
        val result = compare(listOf("""{"js":[{"id":"2","series":[{"id":"1","name":"adult"},{"id":"2","title":"safe"}]}]}"""), kids = true)
        assertEquals("safe", result.entries.single().n); assertEquals(0, result.entries.single().order)
    }
    @Test fun blankWantedSeasonRetainsAllSeasonMatching() {
        val result = compare(listOf("""{"js":[{"id":"1","series":[1]},{"id":"2","series":[2]}]}"""), seasonId = "")
        assertEquals(2, result.entries.size); assertEquals(1, result.completions)
    }
    @Test fun missingReturnedIdUsesWantedSeasonAndDefaultName() {
        val c = compare(listOf("""{"js":[{"season_number":"2","series":[{"id":"9"}]}]}""")).entries.single()
        assertEquals("2", c.seasonId); assertEquals("الحلقة 9", c.n); assertEquals("9", c.cmd)
    }
    @Test fun noCandidateCompletesWithoutNetwork() {
        val t = Transport(); var done = 0
        StalkerEpisodesRepository(t) { com.rabie.tv2.domain.model.ChannelRecord() }.load(emptyList(), 0, "42", "2", "p", "g", "l", { false }, { true }, {}, { false }, { done++ })
        assertEquals(1, done); assertTrue(t.urls.isEmpty())
    }
    @Test fun seriesExpiredTokenRenewsThenRetriesOriginalCandidate() {
        val t = Transport(); var renews = 0; var loaded = 0
        val upstream = com.rabie.tv2.data.sources.StalkerRenewOnceTransport(t, { true }, { done -> renews++; done(true) })
        StalkerSeriesTreeRepository(upstream).load(listOf("series-a", "series-b"), 0,
            { _, done -> done(); 1 }, { loaded++ }, { fail() })
        t.success("""{"js":{"error":"token expired"}}""")
        assertEquals(listOf("series-a", "series-a"), t.urls); assertEquals(1, renews)
        t.success("""{"js":[{"id":"season"}]}""")
        assertEquals(1, loaded)
    }
    @Test fun seriesCandidateCannotRenewOrFallbackAfterSourceRevoked() {
        val t = Transport(); var valid = true; var renews = 0
        val scoped = ScopedTextTransport191(t) { valid }
        val renewable = com.rabie.tv2.data.sources.StalkerRenewOnceTransport(scoped, { valid }, { renews++ })
        StalkerSeriesTreeRepository(renewable).load(listOf("old-source-a", "old-source-b"), 0,
            { _, _ -> fail(); 0 }, { fail() }, { fail() })
        valid = false; t.failure("disconnected")
        assertEquals(listOf("old-source-a"), t.urls); assertEquals(0, renews)
    }
    @Test fun episodeCandidateRenewalKeepsOriginalRequest() {
        val t = Transport(); var loaded = 0; var renews = 0
        val transport = com.rabie.tv2.data.sources.StalkerRenewOnceTransport(t, { true }, { done -> renews++; done(true) })
        StalkerEpisodesRepository.loadCandidates191(listOf("episode-a", "episode-b"), 0, transport,
            { it.contains("season") }, { loaded++ }, { fail() })
        t.success("""{"js":{"error":"invalid_token"}}""")
        assertEquals(listOf("episode-a", "episode-a"), t.urls); assertEquals(1, renews)
        t.success("season"); assertEquals(1, loaded)
    }
    @Test fun treeMalformedReplyFallsBackThenProcesses() {
        val t = Transport(); var loaded = 0; var exhausted = 0
        StalkerSeriesTreeRepository(t).load(listOf("a", "b"), 0,
            { items, complete -> assertEquals(1, items.length()); complete(); 1 }, { loaded++ }, { exhausted++ })
        t.success("bad"); assertEquals(listOf("a", "b"), t.urls)
        t.success("""{"js":[{"id":"season"}]}""")
        assertEquals(1, loaded); assertEquals(0, exhausted)
    }
    @Test fun treeEmptyAndNetworkFailureExhaustCandidates() {
        val t = Transport(); var exhausted = 0
        StalkerSeriesTreeRepository(t).load(listOf("a", "b"), 0, { _, _ -> fail(); 0 }, { fail() }, { exhausted++ })
        t.success("{\"js\":[]}"); t.failure("error"); assertEquals(1, exhausted)
    }
    @Test fun treeZeroCreatedIgnoresCompletionAndFallsBack() {
        val t = Transport(); val events = arrayListOf<String>()
        StalkerSeriesTreeRepository(t).load(listOf("a", "b"), 0,
            { _, complete -> complete(); 0 }, { events.add("loaded") }, { events.add("exhausted") })
        t.success("""{"js":[{"id":1}]}""")
        assertTrue(events.isEmpty()); assertEquals(listOf("a", "b"), t.urls)
    }
    @Test fun treeAsyncProcessorOwnsCompletionTiming() {
        val t = Transport(); var complete: (() -> Unit)? = null; var loaded = 0
        StalkerSeriesTreeRepository(t).load(listOf("a"), 0,
            { _, done -> complete = done; 1 }, { loaded++ }, { fail() })
        t.success("""{"js":[{"id":1}]}"""); assertEquals(0, loaded)
        complete!!(); assertEquals(1, loaded)
    }
    @Test fun treeRejectsDuplicateTransportAndProcessorCompletions() {
        val t = Transport(); var complete: (() -> Unit)? = null; var processed = 0; var loaded = 0
        StalkerSeriesTreeRepository(t).load(listOf("a", "b"), 0,
            { _, done -> processed++; complete = done; 1 }, { loaded++ }, { fail() })
        val oldSuccess = t.success
        oldSuccess("""{"js":[{"id":1}]}""")
        oldSuccess("""{"js":[{"id":1}]}""")
        t.failure("late")
        complete!!(); complete!!()
        assertEquals(1, processed); assertEquals(1, loaded); assertEquals(listOf("a"), t.urls)
    }
    @Test fun staleTreeCompletionAfterRejectedCandidateIsIgnored() {
        val t = Transport(); var stale: (() -> Unit)? = null; var loaded = 0
        StalkerSeriesTreeRepository(t).load(listOf("a", "b"), 0,
            { _, done -> stale = done; 0 }, { loaded++ }, { fail() })
        t.success("""{"js":[{"id":1}]}""")
        stale!!()
        assertEquals(0, loaded); assertEquals(listOf("a", "b"), t.urls)
    }

    @Test fun treeProcessorFailureIsNotSilentlyRetried() {
        val t = Transport()
        StalkerSeriesTreeRepository(t).load(listOf("a", "b"), 0,
            { _, _ -> throw IllegalStateException("fixture") }, { fail() }, { fail() })
        val failure = runCatching { t.success("""{"js":[{"id":1}]}""") }.exceptionOrNull()
        assertTrue(failure is IllegalStateException); assertEquals(listOf("a"), t.urls)
    }
    @Test fun treeStartingIndexIsRespected() {
        val t = Transport()
        StalkerSeriesTreeRepository(t).load(listOf("a", "b", "c"), 1, { _, _ -> 1 }, {}, {})
        assertEquals(listOf("b"), t.urls)
    }
    @Test fun treeNoCandidatesNotifiesWithoutRequest() {
        val t = Transport(); var exhausted = 0
        StalkerSeriesTreeRepository(t).load(emptyList(), 0, { _, _ -> fail(); 0 }, { fail() }, { exhausted++ })
        assertEquals(1, exhausted); assertTrue(t.urls.isEmpty())
    }

    @Test fun actual191SeriesAdapterMatchesFrozenFlowAcrossResponses() {
        val scenarios=listOf(
            listOf<String?>(null,null),listOf("bad-json","{\"js\":[]}"),
            listOf("{\"js\":[]}","{\"js\":[{\"id\":\"s\"}]}"),
            listOf("{\"js\":{\"data\":[{\"id\":\"s\"}],\"total_items\":200,\"max_page_items\":1}}")
        )
        // Zero-created callback is intentionally no longer a successful completion;
        // its new fallback behavior is exercised by dedicated tests above.
        for (responses in scenarios) for (created in listOf(1)) for (defer in listOf(false,true)) {
            val before=TreeScreen191().apply { this.created=created;this.defer=defer }
            val after=TreeScreen191().apply { this.created=created;this.defer=defer }
            val urls= mutableListOf("http://fixture/server/load.php?action=get_ordered_list&type=series&movie_id=42&p=1", "second")
            before.frozenTryStalkerSeriesUrl191(urls,0,"42","parent","Genre","Cover","Title")
            after.tryStalkerSeriesUrl(urls,0,"42","parent","Genre","Cover","Title")
            assertEquals(before.snapshot(),after.snapshot())
            for (response in responses) {
                if (response==null) { before.wire.failure("failed");after.wire.failure("failed") }
                else { before.wire.success(response);after.wire.success(response) }
                assertEquals(before.snapshot(),after.snapshot())
            }
            assertEquals(after.wire.urls.size,after.factoryCalls)
            before.completeAll();after.completeAll();before.flushUi();after.flushUi()
            assertEquals(before.snapshot(),after.snapshot())
        }
    }
    @Test fun singleResponseRepositoryMustNotAddMetadataPageRequests() {
        val t=Transport();var processed=0
        val url="http://fixture/server/load.php?action=get_ordered_list&type=series&movie_id=42&p=1"
        StalkerSeriesTreeRepository(t).load(listOf(url),0,
            { items,done -> processed=items.length();done();1 }, {}, { fail() })
        t.success("""{"js":{"data":[{"id":"s"}],"total_items":20,"max_page_items":1}}""")
        assertEquals(listOf(url),t.urls);assertEquals(1,processed)
    }
    @Test fun seriesAdapterPreservesStartIndexExhaustionAndProcessorExceptions() {
        for (index in listOf(0,1,2,3)) {
            val before=TreeScreen191();val after=TreeScreen191()
            val urls=mutableListOf("a","b")
            before.frozenTryStalkerSeriesUrl191(urls,index,"42","p","g","c","t")
            after.tryStalkerSeriesUrl(urls,index,"42","p","g","c","t")
            assertEquals(before.snapshot(),after.snapshot())
            if(index<2) {
                before.throwOnProcess=true;after.throwOnProcess=true
                val body="""{"js":[{"id":"1"}]}"""
                val old=runCatching { before.wire.success(body) }.exceptionOrNull()
                val now=runCatching { after.wire.success(body) }.exceptionOrNull()
                assertEquals(old?.javaClass,now?.javaClass)
                assertTrue(now is IllegalStateException)
                assertEquals(before.snapshot(),after.snapshot())
            }
        }
    }
    @Test fun episodeSenderAdapterMatchesFrozen191Handler() {
        val scenarios=listOf(
            listOf<String?>(null,null),listOf("bad","{\"js\":[]}"),
            listOf("{\"js\":[{\"id\":\"1\",\"series\":[1]}]}","{\"js\":[{\"id\":\"2\",\"series\":[2]}]}"),
            listOf("{\"js\":{\"data\":[{\"id\":\"2\",\"series\":[1,1,null,{\"id\":\"3\",\"name\":\"adult\",\"cmd\":\"raw\"}]}],\"total_items\":100,\"max_page_items\":1}}"),
            listOf("{\"js\":[{\"id\":\"2\",\"cmd\":\"no-nested-series\"}]}","{\"js\":[]}")
        )
        for (responses in scenarios) for (kids in listOf(false,true)) for (seeded in listOf(false,true)) {
            val oldWire=Transport();val wire=TreeWire191()
            val before=LegacyStalkerEpisodesRequest(oldWire).apply { isKidsMode=kids }
            val after=EpisodeScreen191(wire).apply { isKidsMode=kids }
            if(seeded) {
                fun entry()=com.rabie.tv2.domain.model.ChannelRecord().apply {id="ep_42_folder_1";pid="folder";streamType="episode"}
                before.database.add(entry());after.database.add(entry())
            }
            val urls=mutableListOf("http://fixture/server/load.php?action=get_ordered_list&season_id=2&p=1","second")
            var oldDone=0;var done=0
            before.fetchStalkerEpisodesRequest(urls,0,"42","2","folder","Genre","Cover","Season",Runnable { oldDone++ })
            after.fetchStalkerEpisodesRequest(urls,0,"42","2","folder","Genre","Cover","Season",Runnable { done++ })
            for(response in responses) {
                if(response==null) {oldWire.failure("error");wire.failure("error")}
                else {oldWire.success(response);wire.success(response)}
                assertEquals(oldWire.urls,wire.urls)
                assertEquals(Gson().toJson(before.database),Gson().toJson(after.database))
                assertEquals(oldDone,done)
            }
        }
    }
    @Test fun episodeHeadersPreserve191OverridesAndDoNotMutateSessionMap() {
        for(token in listOf("", "renewed")) for(cookie in listOf("", "mac=value"))
            for(base in listOf("http://fixture", "http://fixture/")) {
                val source=linkedMapOf("Authorization" to "old", "Cookie" to "old-cookie", "X-Custom" to "keep")
                val snapshot=source.toMap()
                val expected=frozenEpisodeHeaders191(source,token,cookie,base)
                val actual=com.rabie.tv2.data.sources.VolleyStalkerTransport.episodeHeaders191(source,token,cookie,base)
                assertEquals(expected,actual);assertEquals(snapshot,source)
            }
    }

    @Test fun episodeResponseEnvelopeMatchesFrozen191() {
        val values=listOf("null","0","true","\"text\"","[]","{}","[1,null,{\"id\":\"2\",\"series\":[1]}]")
        for (js in values) for (text in listOf("{\"js\":"+js+"}","{\"js\":{\"data\":"+js+"}}")) {
            val before=runCatching { frozenSeasonRows191(text)?.toString() }
            val after=runCatching { com.rabie.tv2.data.sources.StalkerEpisodesRepository.decodeSeasonRows191(text)?.toString() }
            assertEquals(before.isFailure,after.isFailure)
            assertEquals(before.getOrNull(),after.getOrNull())
        }
        for (text in listOf("", "bad", "[]", "null")) {
            assertEquals(runCatching { frozenSeasonRows191(text) }.isFailure,
                runCatching { com.rabie.tv2.data.sources.StalkerEpisodesRepository.decodeSeasonRows191(text) }.isFailure)
        }
    }

    @Test fun episodeRowsMapperMatchesFrozen191AcrossSeasonAndEntryShapes() {
        val episodes=listOf("null", "[]", "[1,1,null,\"2\",{},false]",
            "[{\"id\":\"9\",\"title\":\"adult\",\"cmd\":\"raw\"},{\"id\":\"10\",\"name\":\"\"}]")
        for (returned in listOf("2","wrong","")) for(sid in listOf("2",""))
            for(number in listOf("2","wrong")) for(nested in episodes)
            for(kids in listOf(false,true)) for(seeded in listOf(false,true)) {
                val data=JSONArray().put(JSONObject().put("id",returned).put("season_id",sid)
                    .put("season_number",number).put("series",org.json.JSONTokener(nested).nextValue()))
                val before=EpisodeScreen191(TreeWire191()).apply {isKidsMode=kids}
                val after=EpisodeScreen191(TreeWire191()).apply {isKidsMode=kids}
                if(seeded) {
                    fun entry()=com.rabie.tv2.domain.model.ChannelRecord().apply {id="ep_42_folder_1";pid="folder";streamType="episode"}
                    before.database.add(entry());after.database.add(entry())
                }
                val expected=runCatching { before.frozenMapRows191(data,"42","2","folder","Genre","Cover") }
                val actual=runCatching { com.rabie.tv2.data.sources.StalkerEpisodesRepository.mapSeasonRows191(
                    data,"42","2","folder","Genre","Cover",
                    { w,i,s,n -> after.isSameMacPortalSeason(w,i,s,n) },
                    { id -> after.findChById(id)!=null },{ com.rabie.tv2.domain.model.ChannelRecord() },
                    { ep -> !(after.isKidsMode && after.isAdultContent(ep)) },
                    { ep -> synchronized(after.database) {ep.order=after.database.size;after.database.add(ep)} }) }
                assertEquals(expected.isFailure,actual.isFailure)
                assertEquals(expected.exceptionOrNull()?.javaClass,actual.exceptionOrNull()?.javaClass)
                assertEquals(expected.getOrNull(),actual.getOrNull())
                assertEquals(Gson().toJson(before.database),Gson().toJson(after.database))
            }
    }

    @Test fun episodeRowPortsKeepOrderAndPropagateFailureToRequestCatch() {
        val data=JSONArray("[{\"id\":\"2\",\"series\":[1,2,3]}]")
        val events=mutableListOf<String>();var next=0
        val found=com.rabie.tv2.data.sources.StalkerEpisodesRepository.mapSeasonRows191(
            data,"42","2","folder","g","l",
            { _,_,_,_ -> events.add("season");true },
            { id -> events.add("exists:"+id.takeLast(1));id.endsWith("_2") },
            { events.add("create");com.rabie.tv2.domain.model.ChannelRecord() },
            { ep -> events.add("allow:"+ep.streamId);ep.streamId!="3" },
            { ep -> events.add("emit:"+ep.streamId);ep.order=next++ })
        assertTrue(found)
        assertEquals(listOf("season","exists:1","create","allow:1","emit:1",
            "exists:2","exists:3","create","allow:3"),events)
        var emitted=0
        val failed=runCatching {
            com.rabie.tv2.data.sources.StalkerEpisodesRepository.mapSeasonRows191(
                data,"42","2","folder","g","l",{ _,_,_,_ -> true },{ false },
                { com.rabie.tv2.domain.model.ChannelRecord() },{ true },{ emitted++;throw IllegalStateException("storage") })
        }
        assertTrue(failed.exceptionOrNull() is IllegalStateException);assertEquals(1,emitted)
    }

    @Test fun episodeCandidateTraversalMatchesFrozen191WithQueuedCompletion() {
        for(start in listOf(0,1,2)) for(defer in listOf(false,true)) for(throwDone in listOf(false)) {
            val old=EpisodeScreen191(TreeWire191()).apply {deferUi=defer}
            val now=EpisodeScreen191(TreeWire191()).apply {deferUi=defer}
            val urls=mutableListOf("first?season_id=2&p=1","second")
            var beforeDone=0;var done=0
            val beforeCallback=Runnable {beforeDone++;if(throwDone && beforeDone==1) throw IllegalStateException("ui")}
            val callback=Runnable {done++;if(throwDone && done==1) throw IllegalStateException("ui")}
            val beforeStart=runCatching {old.frozenEpisodeRequest191(urls,start,"42","2","folder","g","l","s",beforeCallback)}
            val afterStart=runCatching {now.fetchStalkerEpisodesRequest(urls,start,"42","2","folder","g","l","s",callback)}
            assertEquals(beforeStart.exceptionOrNull()?.javaClass,afterStart.exceptionOrNull()?.javaClass)
            if(start<2) {
                val reply="{\"js\":{\"data\":[{\"id\":\"2\",\"series\":[1]}],\"total_items\":50,\"max_page_items\":1}}"
                val a=runCatching {old.wire.success(reply)};val b=runCatching {now.wire.success(reply)}
                assertEquals(a.exceptionOrNull()?.javaClass,b.exceptionOrNull()?.javaClass)
            }
            assertEquals(old.wire.urls,now.wire.urls)
            assertEquals(old.wire.urls.size,old.factoryCalls);assertEquals(now.wire.urls.size,now.factoryCalls)
            assertEquals(Gson().toJson(old.database),Gson().toJson(now.database))
            assertEquals(beforeDone,done);assertEquals(old.ui.size,now.ui.size)
            if(defer) {
                val a=runCatching {old.ui.toList().forEach {it.run()}}
                val b=runCatching {now.ui.toList().forEach {it.run()}}
                assertEquals(a.exceptionOrNull()?.javaClass,b.exceptionOrNull()?.javaClass)
                assertEquals(beforeDone,done)
            }
        }
    }
    @Test fun episodeCompletionFailureDoesNotRetryAnotherCandidate() {
        val transport = Transport()
        StalkerEpisodesRepository.loadCandidates191(listOf("first", "second"), 0, transport,
            { true }, { throw IllegalStateException("consumer") }, { fail("exhausted") })
        val failure = runCatching { transport.success("ok") }.exceptionOrNull()
        assertTrue(failure is IllegalStateException)
        assertEquals(listOf("first"), transport.urls)
    }

    @Test fun episodeFallbackIgnoresDuplicateOldCandidateCallbacks() {
        val transport = Transport()
        var loaded = 0
        var exhausted = 0
        StalkerEpisodesRepository.loadCandidates191(listOf("first", "second"), 0, transport,
            { it == "ok" }, { loaded++ }, { exhausted++ })
        val firstSuccess = transport.success
        firstSuccess("bad")
        assertEquals(listOf("first", "second"), transport.urls)
        firstSuccess("ok")
        assertEquals(0, loaded)
        transport.success("ok")
        transport.failure("late")
        assertEquals(1, loaded)
        assertEquals(0, exhausted)
    }

    @Test fun episodeCandidatesKeepSynchronousExhaustionAndNegativeIndexBoundary() {
        var exhausted=0
        val wire=TreeWire191()
        StalkerEpisodesRepository.loadCandidates191(null,0,wire,{true},{fail("loaded")},{exhausted++})
        StalkerEpisodesRepository.loadCandidates191(emptyList(),0,wire,{true},{fail("loaded")},{exhausted++})
        assertEquals(2,exhausted);assertTrue(wire.urls.isEmpty())
        val failure=runCatching {StalkerEpisodesRepository.loadCandidates191(listOf("first"),-1,wire,{true},{},{})}
        assertTrue(failure.exceptionOrNull() is IndexOutOfBoundsException)
        assertTrue(wire.urls.isEmpty())
    }

}

internal class TreeWire191 : TextRequestTransport {
    val urls=mutableListOf<String>()
    lateinit var success:(String)->Unit
    lateinit var failure:(String?)->Unit
    override fun get(url:String,onSuccess:(String)->Unit,onError:(String?)->Unit) { urls.add(url);success=onSuccess;failure=onError }
}
internal class TreeScreen191 {
    val wire=TreeWire191();val events=mutableListOf<String>()
    val pending=mutableListOf<Runnable>();private val ui=mutableListOf<Runnable>()
    var factoryCalls=0
    var currentMode="series";var currentPid="parent";var created=1;var defer=false;var throwOnProcess=false
    fun runOnUiThread(work:Runnable) { ui.add(work) }
    fun showLoading(visible:Boolean) { events.add("loading:$visible") }
    fun renderGallery(parent:String) { events.add("render:$parent") }
    fun extractStalkerArray(response:String)=com.rabie.tv2.data.sources.StalkerResponseDecoder.extractStalkerArray(response)
    fun processStalkerSeriesItems(items:org.json.JSONArray,series:String,parent:String,genre:String,cover:String,title:String,done:Runnable):Int {
        events.add("process:$series:$parent:$genre:$cover:$title:$items")
        if(throwOnProcess) throw IllegalStateException("fixture")
        if(defer) pending.add(done) else done.run()
        return created
    }
    fun completeAll() {val work=pending.toList();pending.clear();work.forEach { it.run() }}
    fun flushUi() {val work=ui.toList();ui.clear();work.forEach { it.run() }}
    fun snapshot()=listOf(wire.urls.toList(),events.toList(),pending.size,ui.size)
}
private fun TreeScreen191.legacyStalkerText191():TextRequestTransport { factoryCalls++; return wire }

internal fun TreeScreen191.frozenTryStalkerSeriesUrl191(urls: MutableList<String>?, index: Int, seriesId: String, parentId: String, genreName: String, coverImage: String, seriesName: String) { if (index >= urls!!.size) { runOnUiThread({ ->  showLoading(false); events.add("exhausted"); }); return; }; wire.get(urls[index], success@{ response ->  var items: JSONArray? = null; try { items = extractStalkerArray(response); } catch (e: Exception) {}; if (items == null || items!!.length() == 0) { frozenTryStalkerSeriesUrl191(urls, index + 1, seriesId, parentId, genreName, coverImage, seriesName); return@success; }; var created: Int = processStalkerSeriesItems(items, seriesId, parentId, genreName, coverImage, seriesName, { ->  runOnUiThread({ ->  showLoading(false); if (currentMode.equals(      "series"      )) renderGallery(currentPid); }) }); if (created == 0) frozenTryStalkerSeriesUrl191(urls, index + 1, seriesId, parentId, genreName, coverImage, seriesName); }, { error ->  frozenTryStalkerSeriesUrl191(urls, index + 1, seriesId, parentId, genreName, coverImage, seriesName); }) }

internal fun TreeScreen191.tryStalkerSeriesUrl(urls: MutableList<String>?, index: Int,
    seriesId: String, parentId: String, genreName: String, coverImage: String, seriesName: String) {
    // Resolve queue/tag configuration per candidate, as recursive191 calls did.
    val transport = object : com.rabie.tv2.domain.sources.TextRequestTransport {
        override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
            legacyStalkerText191().get(url, onSuccess, onError)
        }
    }
    com.rabie.tv2.data.sources.StalkerSeriesTreeRepository(transport).load(
        urls, index,
        process = { items, done ->
            processStalkerSeriesItems(items, seriesId, parentId, genreName, coverImage, seriesName,
                Runnable { done() })
        },
        onLoaded = { runOnUiThread {
            showLoading(false)
            if (currentMode.equals("series")) renderGallery(currentPid)
        } },
        onExhausted = { runOnUiThread {
            showLoading(false)
            events.add("exhausted")
        } }
    )
}

internal class EpisodeScreen191(val wire:TreeWire191) {
    val database=arrayListOf<com.rabie.tv2.domain.model.ChannelRecord>();var isKidsMode=false
    var factoryCalls=0;var deferUi=false;val ui=mutableListOf<Runnable>()
    fun runOnUiThread(work:Runnable) { if(deferUi) ui.add(work) else work.run() }
    fun isSameMacPortalSeason(w:String,i:String,s:String,n:String)=com.rabie.tv2.domain.sources.StalkerSeasonIdentity.matches(w,i,s,n)
    fun findChById(id:String)=database.firstOrNull {it.id==id}
    fun isAdultContent(c:com.rabie.tv2.domain.model.ChannelRecord)=c.n.contains("adult")
    fun getEpisodesForParent(id:String)=database.filter {it.pid==id && it.streamType=="episode" && !it.isDeleted}.toMutableList()
    fun finishEpisodesLoad(parent:String,done:Runnable)=runOnUiThread(done)
}
private fun EpisodeScreen191.legacyEpisodeText191():TextRequestTransport { factoryCalls++;return wire }

internal fun EpisodeScreen191.fetchStalkerEpisodesRequest(urls: MutableList<String>, index: Int, seriesId: String, seasonId: String, parentFolderId: String, genre: String, cover: String, seasonName: String, onDone: Runnable) {
    val transport = object : com.rabie.tv2.domain.sources.TextRequestTransport {
        override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
            legacyEpisodeText191().get(url, onSuccess, onError)
        }
    }
    com.rabie.tv2.data.sources.StalkerEpisodesRepository.loadCandidates191(
        urls, index, transport,
        process = process@{ response -> var data: JSONArray? = com.rabie.tv2.data.sources.StalkerEpisodesRepository.decodeSeasonRows191(response); if (data == null) { return@process false; }; val foundSeason = com.rabie.tv2.data.sources.StalkerEpisodesRepository.mapSeasonRows191(
                data, seriesId, seasonId, parentFolderId, genre, cover,
                sameSeason = { wanted, id, sid, number -> isSameMacPortalSeason(wanted, id, sid, number) },
                exists = { id -> findChById(id) != null },
                createEntry = { com.rabie.tv2.domain.model.ChannelRecord() },
                allow = { episode -> !(isKidsMode && isAdultContent(episode)) },
                emit = { episode -> synchronized(database) { episode.order = database.size; database.add(episode) } }
            ); 
            val checkEpisodes = getEpisodesForParent(parentFolderId)
            foundSeason && !checkEpisodes.isEmpty()
        },
        onLoaded = { finishEpisodesLoad(parentFolderId, onDone) },
        onExhausted = { runOnUiThread(onDone) }
    )
}

private fun frozenEpisodeHeaders191(baseHeaders: Map<String, String>, token: String, cookie: String,
                              basePath: String): Map<String, String> { var headers: MutableMap<String, String> = HashMap(baseHeaders); if (token != null && !token.isEmpty()) headers.put(      "Authorization"      ,       "Bearer "       + token); if (cookie != null && !cookie.isEmpty()) headers.put(      "Cookie"      , cookie); headers.put(      "Referer"      , basePath +       "/c/"      ); headers.put(      "X-User-Agent"      ,       "Model: MAG322; Link: Ethernet"      ); headers.put(      "User-Agent"      ,       "Mozilla/5.0 (QtEmbedded; Linux; C)"      ); headers.put(      "Accept"      ,       "*/*"      ); return headers; }

private fun frozenSeasonRows191(response: String): JSONArray? { var root: JSONObject = JSONObject(response); var jsObject: Any = root.opt(      "js"      ); if (jsObject == null) { return null; }; var data: JSONArray? = null; if (jsObject is JSONObject) { var js: JSONObject = jsObject as JSONObject; var dataObject: Any = js.opt(      "data"      ); if (dataObject is JSONArray) data = dataObject as JSONArray; } else if (jsObject is JSONArray) data = jsObject as JSONArray; if (data == null) { return null; }; return data; }

private fun EpisodeScreen191.frozenMapRows191(data: JSONArray, seriesId: String, seasonId: String,
    parentFolderId: String, genre: String, cover: String): Boolean { var foundSeason: Boolean = false; for (i in 0 until data!!.length()) { var season: JSONObject = data!!.optJSONObject(i); if (season == null) continue; var returnedId: String = season.optString(      "id"      ,       ""      ).trim(); var returnedSeasonId: String = season.optString(      "season_id"      ,       ""      ).trim(); var returnedSeasonNumber: String = season.optString(      "season_number"      ,       ""      ).trim(); var series: JSONArray = season.optJSONArray(      "series"      ); var sameSeason: Boolean = isSameMacPortalSeason(seasonId, returnedId, returnedSeasonId, returnedSeasonNumber); if (!sameSeason) continue; foundSeason = true; if (series == null || series.length() == 0) continue; for (e in 0 until series.length()) { var value: Any = series.opt(e); if (value == null || value == JSONObject.NULL) continue; var episodeId: String =  ""      ; var episodeCmd: String =  ""      ; var episodeName: String =  ""      ; if (value is JSONObject) { var epObj: JSONObject = value as JSONObject; episodeId = epObj.optString(      "id"      ,       ""      ); episodeCmd = epObj.optString(      "cmd"      ,       ""      ); episodeName = epObj.optString(      "name"      , epObj.optString(      "title"      ,       ""      )); } else { episodeId = java.util.Objects.toString(value).trim(); episodeName =       "الحلقة "       + episodeId; }; if (episodeId.isEmpty()) continue; var fullEpId: String =  "ep_"       + seriesId +       "_"       + parentFolderId +       "_"       + episodeId; if (findChById(fullEpId) != null) continue; var episode: com.rabie.tv2.domain.model.ChannelRecord = com.rabie.tv2.domain.model.ChannelRecord(); episode.n =(if (episodeName.isEmpty())     "الحلقة "       + episodeId else episodeName); episode.u =       ""      ; episode.cmd =(if (episodeCmd.isEmpty()) episodeId else episodeCmd); episode.g =(if (genre == null)     ""     else genre); episode.l =(if (cover == null)     ""     else cover); episode.id = fullEpId; episode.pid = parentFolderId; episode.isF =       "0"      ; episode.streamType =       "episode"      ; episode.movieId = seriesId; episode.seasonId =(if (!returnedId.isEmpty()) returnedId else seasonId); episode.streamId = episodeId; if (isKidsMode && isAdultContent(episode)) continue; synchronized (database) { episode.order = database.size; database.add(episode); } } }; return foundSeason; }

internal fun EpisodeScreen191.frozenEpisodeRequest191(urls: MutableList<String>, index: Int, seriesId: String, seasonId: String, parentFolderId: String, genre: String, cover: String, seasonName: String, onDone: Runnable) { if (urls == null || index >= urls!!.size) { if (onDone != null) runOnUiThread(onDone); return; }; var url: String? = urls!!.get(index); legacyEpisodeText191().get(url!!, success@{ response ->  try { if (response == null || response.trim().isEmpty()) { frozenEpisodeRequest191(urls, index + 1, seriesId, seasonId, parentFolderId, genre, cover, seasonName, onDone); return@success; }; var data: JSONArray? = com.rabie.tv2.data.sources.StalkerEpisodesRepository.decodeSeasonRows191(response); if (data == null) { frozenEpisodeRequest191(urls, index + 1, seriesId, seasonId, parentFolderId, genre, cover, seasonName, onDone); return@success; }; val foundSeason = com.rabie.tv2.data.sources.StalkerEpisodesRepository.mapSeasonRows191(
                data, seriesId, seasonId, parentFolderId, genre, cover,
                sameSeason = { wanted, id, sid, number -> isSameMacPortalSeason(wanted, id, sid, number) },
                exists = { id -> findChById(id) != null },
                createEntry = { com.rabie.tv2.domain.model.ChannelRecord() },
                allow = { episode -> !(isKidsMode && isAdultContent(episode)) },
                emit = { episode -> synchronized(database) { episode.order = database.size; database.add(episode) } }
            ); var checkEpisodes: MutableList<com.rabie.tv2.domain.model.ChannelRecord>? = getEpisodesForParent(parentFolderId); if (foundSeason && !checkEpisodes!!.isEmpty()) finishEpisodesLoad(parentFolderId, onDone); else frozenEpisodeRequest191(urls, index + 1, seriesId, seasonId, parentFolderId, genre, cover, seasonName, onDone); } catch (e: Exception) { frozenEpisodeRequest191(urls, index + 1, seriesId, seasonId, parentFolderId, genre, cover, seasonName, onDone); } }, { error ->  frozenEpisodeRequest191(urls, index + 1, seriesId, seasonId, parentFolderId, genre, cover, seasonName, onDone) }) }
