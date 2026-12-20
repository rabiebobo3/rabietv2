package com.rabie.tv2

import com.google.gson.Gson;
import com.rabie.tv2.data.sources.stalker.StalkerLiveRepository;
import com.rabie.tv2.domain.sources.TextRequestTransport;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.features.login.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.data.sources.*
import com.rabie.tv2.data.sources.CatalogueReplySource
import com.rabie.tv2.data.sources.stalker.StalkerResponseDecoder
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.features.sources.m3u.*
import com.rabie.tv2.data.sources.stalker.*
import com.rabie.tv2.data.repositories.*
class StalkerLiveRepositoryTest {

    @Test fun actual191LiveListenerMatchesFrozenFieldsPartialResultsAndFinally() {
        val rows="{\"id\":\"1\",\"name\":\"normal\",\"cmd\":\"ffmpeg http://fixture/live\",\"tv_genre_id\":\"1\"},"+
            "{\"id\":\"2\",\"name\":\"adult\",\"category_name\":\"Other\",\"logo\":\"\",\"logo_url\":\"backup\"},{\"id\":\"3\"}"
        val responses=listOf("bad","{}","[]","["+rows+"]","{\"js\":["+rows+"]}",
            "{\"js\":{\"data\":["+rows+"]}}","["+rows+",null]",
            "[{\"id\":\"object\",\"cmd\":{\"url\":\"http://fixture/object\"}}]")
        for(response in responses) for(kids in listOf(false,true)) for(failure in 0..3) {
            val old=LiveDecodeScreen191().apply {isKidsMode=kids;failureMode=failure}
            val now=LiveDecodeScreen191().apply {isKidsMode=kids;failureMode=failure}
            var beforeDone=0;var done=0
            old.frozenReply191(response,"http://fixture/",Runnable {beforeDone++})
            now.actualReply191(response,"http://fixture/",Runnable {done++})
            assertEquals(Gson().toJson(old.database),Gson().toJson(now.database))
            assertEquals(Gson().toJson(old.live),Gson().toJson(now.live))
            assertEquals(old.events,now.events);assertEquals(beforeDone,done);assertEquals(1,done)
        }
    }
    @Test fun live191ReaderRetainsTemporaryAndPersistentFileSemantics() {
        for(marker in listOf("@catalogue135:","@catalogue145:")) {
            val oldFile=java.io.File.createTempFile("live191-before-",".json")
            val file=java.io.File.createTempFile("live191-after-",".json")
            try {
                val json="{\"js\":{\"data\":[{\"id\":\"1\",\"cmd\":\"raw\"}]}}"
                oldFile.writeText(json);file.writeText(json)
                val before=LiveDecodeScreen191();val now=LiveDecodeScreen191();var done=0
                before.frozenReply191(marker+oldFile.absolutePath,"http://fixture",Runnable {})
                now.actualReply191(marker+file.absolutePath,"http://fixture",Runnable {done++})
                assertEquals(Gson().toJson(before.database),Gson().toJson(now.database))
                assertEquals(oldFile.exists(),file.exists());assertEquals(marker=="@catalogue145:",file.exists())
                assertEquals(1,done)
            } finally {oldFile.delete();file.delete()}
        }
    }
    @Test fun live191CompletionFailureStillEscapesFinally() {
        val before=LiveDecodeScreen191();val now=LiveDecodeScreen191()
        val a=runCatching {before.frozenReply191("bad","base",Runnable {throw IllegalStateException("done")})}
        val b=runCatching {now.actualReply191("bad","base",Runnable {throw IllegalStateException("done")})}
        assertEquals(a.exceptionOrNull()?.javaClass,b.exceptionOrNull()?.javaClass)
        assertTrue(b.exceptionOrNull() is IllegalStateException)
    }
    private class Transport : TextRequestTransport {
        var url = ""
        lateinit var success: (String) -> Unit
        lateinit var failure: (String?) -> Unit
        override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
            this.url = url; success = onSuccess; failure = onError
        }
    }
    private fun compare(json: String, kids: Boolean = false): List<com.rabie.tv2.domain.model.ChannelRecord> {
        val before = arrayListOf<com.rabie.tv2.domain.model.ChannelRecord>(); val after = arrayListOf<com.rabie.tv2.domain.model.ChannelRecord>()
        val genres = linkedMapOf("1" to "رياضة")
        val allow: (com.rabie.tv2.domain.model.ChannelRecord) -> Boolean = { !kids || !it.n.contains("adult") }
        val old = LegacyStalkerLive({ value -> CatalogueJson135.elements(value) }, { com.rabie.tv2.domain.model.ChannelRecord() })
        old.decode(json, "http://portal", { genres }, { before.size }, allow) { before.add(it) }
        val current = StalkerLiveRepository(Transport(), { value -> CatalogueJson135.elements(value) }, { com.rabie.tv2.domain.model.ChannelRecord() })
        current.decode(json, "http://portal", { genres }, { after.size }, allow) { after.add(it) }
        assertEquals(Gson().toJson(before), Gson().toJson(after))
        return after
    }
    @Test fun allFieldsAndGenreLookupMatchLegacy() {
        val c = compare("""[{"id":"a","name":"قناة","cmd":"ffmpeg http://fixture/live","tv_genre_id":"1","logo":"logo"}]""").single()
        assertEquals("http://fixture/live", c.u); assertEquals("ffmpeg http://fixture/live", c.cmd)
        assertEquals("رياضة", c.g); assertEquals("root", c.pid); assertEquals("0", c.isF)
        assertEquals("", c.streamType)
    }
    @Test fun defaultNameGenreAndLogoFallbackMatchLegacy() {
        val c = compare("""[{"id":"a","category_name":"Other","logo":"","logo_url":"backup"}]""").single()
        assertEquals("Unknown", c.n); assertEquals("Other", c.g); assertEquals("backup", c.l)
        assertEquals("a", c.u)
    }
    @Test fun kidsFilterPreservesFollowingOrder() {
        val c = compare("""[{"id":"1","name":"adult"},{"id":"2","name":"safe"}]""", true).single()
        assertEquals("safe", c.n); assertEquals(0, c.order)
    }
    @Test fun malformedItemKeepsEarlierResult() {
        assertEquals(1, compare("""[{"id":"1"},null,{"id":"3"}]""").size)
    }
    @Test fun wrappedResponsesAndDuplicateIdsKeepOriginalBehaviour() {
        assertEquals(2, compare("""{"js":{"data":[{"id":"1"},{"id":"1"}]}}""").size)
    }
    @Test fun requestActionAndCompletionTimingPreserved() {
        val t = Transport(); var completed = 0
        val repo = StalkerLiveRepository(t, { CatalogueJson135.elements(it) }, { com.rabie.tv2.domain.model.ChannelRecord() })
        repo.load("http://portal", { emptyMap() }, { 0 }, { true }, {}, { completed++ })
        assertEquals("http://portal/server/load.php?type=itv&action=get_all_channels&JsHttpRequest=1-xml", t.url)
        assertEquals(0, completed); t.success("bad"); assertEquals(1, completed)
    }
    @Test fun networkFailureCompletesWithoutParsing() {
        val t = Transport(); var completed = 0
        val repo = StalkerLiveRepository(t, { fail("No parse expected"); emptySequence() }, { com.rabie.tv2.domain.model.ChannelRecord() })
        repo.load("h", { emptyMap() }, { 0 }, { true }, {}, { completed++ })
        t.failure("error"); assertEquals(1, completed)
    }
    @Test fun latestGenreMapIsResolvedWhenResponseArrives() {
        val t = Transport(); var genres: Map<String,String> = mapOf("1" to "old"); val output = arrayListOf<com.rabie.tv2.domain.model.ChannelRecord>()
        val repo = StalkerLiveRepository(t, { CatalogueJson135.elements(it) }, { com.rabie.tv2.domain.model.ChannelRecord() })
        repo.load("h", { genres }, { output.size }, { true }, { output.add(it) }, {})
        genres = mapOf("1" to "new"); t.success("""[{"id":"1","tv_genre_id":"1"}]""")
        assertEquals("new", output.single().g)
    }
    @Test fun fatalConsumerErrorStillRunsCompletionFinally() {
        val t = Transport(); var completed = 0
        val repo = StalkerLiveRepository(t, { CatalogueJson135.elements(it) }, { com.rabie.tv2.domain.model.ChannelRecord() })
        repo.load("h", { emptyMap() }, { 0 }, { true }, { throw AssertionError("fixture") }, { completed++ })
        try { t.success("""[{"id":"1"}]"""); fail() } catch (_: AssertionError) {}
        assertEquals(1, completed)
    }
}

/** Test-only state ports; exact current/frozen listener bodies follow. */
internal class LiveDecodeScreen191 {
    val database=mutableListOf<com.rabie.tv2.domain.model.ChannelRecord>()
    var stalkerGenres:Map<String,String> = linkedMapOf("1" to "Group")
    var isKidsMode=false;var failureMode=0
    val events=mutableListOf<String>()
    val live=object:java.util.LinkedHashMap<String,MutableList<com.rabie.tv2.domain.model.ChannelRecord>>() {
        override fun put(key:String,value:MutableList<com.rabie.tv2.domain.model.ChannelRecord>):MutableList<com.rabie.tv2.domain.model.ChannelRecord>? {
            if(failureMode==3 && key=="Other") throw IllegalStateException("group")
            return super.put(key,value)
        }
    }
    fun extractStalkerUrl(cmd:String,base:String,id:String):String {
        events.add("url:$cmd:$base:$id")
        if(failureMode==1 && id=="2") throw IllegalStateException("resolve")
        return com.rabie.tv2.data.sources.stalker.StalkerResponseDecoder.extractStalkerUrl(cmd,base,id)
    }
    fun isAdultContent(ch:com.rabie.tv2.domain.model.ChannelRecord):Boolean {
        events.add("allow:"+ch.id)
        if(failureMode==2 && ch.id=="2") throw IllegalStateException("allow")
        return ch.n.contains("adult")
    }
}
private fun LiveDecodeScreen191.actualReply191(response:String,basePath:String,onComplete:Runnable) {  try { com.rabie.tv2.data.sources.stalker.StalkerLiveRepository.decode191(
        response, basePath, genres = { stalkerGenres }, createEntry = { com.rabie.tv2.domain.model.ChannelRecord() },
        resolveUrl = { cmd, base, id -> extractStalkerUrl(cmd, base, id) },
        nextOrder = { database.size },
        allow = { ch -> !(isKidsMode && isAdultContent(ch)) },
        emit = { ch ->
            synchronized(database) { database.add(ch) }
            synchronized(live) { live.getOrPut(ch.g) { java.util.Collections.synchronizedList(ArrayList<com.rabie.tv2.domain.model.ChannelRecord>()) }.add(ch) }
        }
    ) } catch (e: Exception) {} finally { onComplete.run(); }  }
private fun LiveDecodeScreen191.frozenReply191(response:String,basePath:String,onComplete:Runnable) {  try { for (element135 in com.rabie.tv2.data.sources.CatalogueReplySource.elements148(response)) { val item = org.json.JSONObject(element135.toString()); var ch: com.rabie.tv2.domain.model.ChannelRecord = com.rabie.tv2.domain.model.ChannelRecord(); ch.n = item.optString(      "name"      ,       "Unknown"      ); ch.u = extractStalkerUrl(item.optString(      "cmd"      ,       ""      ), basePath, item.optString(      "id"      ,       ""      )); ch.cmd = item.optString(      "cmd"      ,       ""      ); var genreId: String = item.optString(      "tv_genre_id"      ,       "0"      ); var genreName: String = stalkerGenres.getOrDefault(genreId, item.optString(      "category_name"      ,       "عام"      )); ch.g = genreName; ch.l = item.optString(      "logo"      ,       ""      ); if (ch.l.isEmpty()) ch.l = item.optString(      "logo_url"      ,       ""      ); ch.id = item.optString(      "id"      ,       ""      ); ch.pid =       "root"      ; ch.isF =       "0"      ; ch.order = database.size; if (isKidsMode && isAdultContent(ch)) continue; synchronized (database) { database.add(ch); }; synchronized (live) { live.getOrPut(ch.g) { java.util.Collections.synchronizedList(ArrayList<com.rabie.tv2.domain.model.ChannelRecord>()) } .add(ch); } } } catch (e: Exception) {} finally { onComplete.run(); }  }
