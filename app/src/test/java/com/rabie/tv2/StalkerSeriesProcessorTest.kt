package com.rabie.tv2

import com.google.gson.Gson;
import com.rabie.tv2.data.sources.StalkerSeasonFolderMapper;
import com.rabie.tv2.data.sources.StalkerSeriesProcessor;
import com.rabie.tv2.features.main.navigation.findChById
import com.rabie.tv2.features.sources.stalker.createStalkerEpisode
import com.rabie.tv2.features.sources.stalker.fetchStalkerEpisodes
import com.rabie.tv2.features.sources.stalker.findOrCreateStalkerSeasonFolder
import java.util.concurrent.atomic.AtomicInteger;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Assert.*;
import org.junit.Test;

class StalkerSeriesProcessorTest {

    @Test fun actualSeriesProcessorAdapterMatchesFrozen191ClassificationAndDeferredCompletion() {
        val primary=listOf("",",\"series\":null",",\"series\":false",",\"series\":[]",",\"series\":[{\"id\":\"e1\"},null,3,{\"id\":\"e2\"}]")
        val markers=listOf("",",\"is_season\":true",",\"season_id\":\"explicit\"",",\"episode_number\":\"1\"")
        val alternates=listOf("",",\"episodes\":[{\"id\":\"alternate\"}]",",\"seasons\":[{\"id\":\"alternate\"}]")
        for(nested in primary) for(marker in markers) for(alternate in alternates) for(twice in listOf(false,true)) {
            val text="[{\"id\":\"s1\",\"name\":\"Season 1\",\"cmd\":\"play\""+nested+marker+alternate+"},{\"id\":\"s2\",\"series\":[]}]"
            val before=SeriesScreen191();val after=SeriesScreen191();var beforeDone=0;var done=0
            repeat(if(twice)2 else 1) {
                val a=before.frozenProcess191(JSONArray(text),"42","parent","Genre","Cover","Title",Runnable {beforeDone++})
                val b=after.processStalkerSeriesItems(JSONArray(text),"42","parent","Genre","Cover","Title",Runnable {done++})
                assertEquals(a,b)
                assertEquals(Gson().toJson(before.store.database),Gson().toJson(after.store.database))
                assertEquals(before.store.requested,after.store.requested)
                assertEquals(before.store.pending.size,after.store.pending.size)
                assertEquals(beforeDone,done)
            }
            for(i in before.store.pending.indices.reversed()) {
                before.store.pending[i].run();after.store.pending[i].run();assertEquals(beforeDone,done)
            }
        }
    }
    @Test fun seriesProcessorKeepsPerItemRecoveryAndFetchCompletionExceptionBoundaries() {
        for(folder in listOf(false,true)) for(fetch in listOf(false,true)) for(throwDone in listOf(false,true)) {
            val before=SeriesScreen191().apply {throwFolder=folder;throwFetch=fetch}
            val after=SeriesScreen191().apply {throwFolder=folder;throwFetch=fetch}
            val text="[{\"id\":\"s\",\"series\":[]}]"
            var beforeDone=0;var done=0
            val a=runCatching { before.frozenProcess191(JSONArray(text),"42","p","g","c","t",Runnable {
                beforeDone++;if(throwDone) throw IllegalStateException("done")}) }
            val b=runCatching { after.processStalkerSeriesItems(JSONArray(text),"42","p","g","c","t",Runnable {
                done++;if(throwDone) throw IllegalStateException("done")}) }
            assertEquals(a.getOrNull(),b.getOrNull());assertEquals(a.exceptionOrNull()?.javaClass,b.exceptionOrNull()?.javaClass)
            assertEquals(before.store.requested,after.store.requested);assertEquals(beforeDone,done)
            for(i in before.store.pending.indices.reversed()) {
                val x=runCatching {before.store.pending[i].run()};val y=runCatching {after.store.pending[i].run()}
                assertEquals(x.exceptionOrNull()?.javaClass,y.exceptionOrNull()?.javaClass);assertEquals(beforeDone,done)
            }
        }
    }
    private data class Result(val state: LegacyStalkerSeriesProcessor, val created: Int)
    private fun compare(json: String, callbacks: Boolean = true, twice: Boolean = false): Result {
        val before = LegacyStalkerSeriesProcessor(); val after = LegacyStalkerSeriesProcessor()
        val mapper = StalkerSeasonFolderMapper { com.rabie.tv2.domain.model.ChannelRecord() }
        val processor = StalkerSeriesProcessor<com.rabie.tv2.domain.model.ChannelRecord>(
            resolveFolder = { id, name, number, explicit, index -> mapper.resolve(
                "42", "root-series", "Genre", "Cover", id, name, number, explicit, index,
                { after.findChById(it) }, { after.database.size }, { after.database.add(it) }) },
            addNested = { nested, folder -> StalkerSeriesProcessor.addEpisodes(nested) { item, index ->
                after.createStalkerEpisode(item,"42",folder.id,"Genre","Cover",folder.streamId,index)
            } },
            addEpisode = { item, season, index -> after.createStalkerEpisode(item,"42","root-series","Genre","Cover",season,index) },
            fetchSeason = { folder, done -> after.fetchStalkerEpisodes("42",folder.streamId,folder.id,"Genre","Cover",folder.n,Runnable { done() }) }
        )
        var oldDone = 0; var done = 0; var created = 0
        repeat(if (twice) 2 else 1) {
            val oldCount = before.processStalkerSeriesItems(JSONArray(json),"42","root-series","Genre","Cover","Series",Runnable { oldDone++ })
            created = processor.process(JSONArray(json)) { done++ }
            assertEquals(oldCount, created)
            assertEquals(Gson().toJson(before.database), Gson().toJson(after.database))
            assertEquals(before.requested, after.requested)
            assertEquals(before.pending.size, after.pending.size)
            assertEquals(oldDone, done)
        }
        if (callbacks) {
            for (index in before.pending.indices.reversed()) {
                before.pending[index].run(); after.pending[index].run()
                assertEquals(oldDone, done)
            }
        }
        return Result(after, created)
    }
    @Test fun nestedArraysProduceFoldersAndEpisodes() {
        val result = compare("""[{"id":"s1","name":"موسم 1","series":[{"id":"e1","name":"حلقة"}]}]""")
        assertEquals(2, result.created); assertEquals(2, result.state.database.size)
        assertEquals("season_42_s1", result.state.database.last().pid)
    }
    @Test fun nestedArrayPrecedenceMatchesLegacy() {
        val result = compare("""[{"id":"s","series":[{"id":"first"}],"episodes":[{"id":"second"}],"seasons":[{"id":"third"}]}]""")
        assertTrue(result.state.database.last().id.endsWith("_first"))
    }
    @Test fun alternateNestedFieldsWithoutPrimaryArrayMatchActual191Skip() {
        for (field in listOf("episodes", "seasons")) {
            var count = 0
            val processor = StalkerSeriesProcessor<com.rabie.tv2.domain.model.ChannelRecord>(
                { _,_,_,_,_ -> com.rabie.tv2.domain.model.ChannelRecord() }, { a,_ -> count += a.length(); a.length() },
                { _,_,_ -> false }, { _,done -> done() })
            assertEquals(0, processor.process(JSONArray("[{\"id\":\"s\",\"$field\":[{\"id\":\"e\"}]}]")) {})
            assertEquals(0, count)
        }
    }
    @Test fun seasonMarkerVariantsQueueRequests() {
        for (marker in listOf("\"is_season\":true", "\"is_season\":1", "\"is_season\":\"TRUE\"", "\"season_id\":\"s\"", "\"season_num\":\"2\"", "\"name\":\"Season 2\"", "\"name\":\"موسم 2\"")) {
            assertEquals(1, compare("[{\"id\":\"s\",\"series\":[],$marker}]").state.requested.size)
        }
    }
    @Test fun episodeMarkersOverrideSeasonClassification() {
        val result = compare("""[{"id":"e","name":"Season 1","is_season":true,"episode_number":"1","series":[],"cmd":"play"}]""")
        assertEquals("episode", result.state.database.single().streamType)
        assertTrue(result.state.requested.isEmpty())
    }
    @Test fun nonemptyNestedArrayStillTakesPriorityOverEpisodeMarker() {
        val result = compare("""[{"id":"s","episode_number":"1","series":[{"id":"e"}]}]""")
        assertEquals("season", result.state.database.first().streamType)
    }
    @Test fun emptyPrimaryNestedArrayQueuesSeasonInsteadOfAddingEpisodes() {
        assertEquals(1, compare("""[{"id":"s","series":[]}]""").state.requested.size)
    }
    @Test fun malformedAndUnclassifiedItemsDoNotBlockLaterEntries() {
        val result = compare("""[null,17,{}, {"id":"e","episode_number":"1","series":[],"cmd":"play"}]""")
        assertEquals(1, result.state.database.size)
    }
    @Test fun repeatedFolderIdentityReusesExistingEntry() {
        val result = compare("""[{"id":"s","season_number":"1","series":[]}]""", twice = true)
        assertEquals(1, result.state.database.size)
        assertEquals(1, result.created) // Legacy count increments even when folder already existed.
    }
    @Test fun completionFanInMatchesLegacyWithReverseCallbackOrder() {
        val result = compare("""[{"id":"s1","is_season":true,"series":[]},{"id":"s2","is_season":true,"series":[]},{"id":"s3","is_season":true,"series":[]}]""")
        assertEquals(3, result.state.pending.size)
    }
    @Test fun emptyTreeCompletesSynchronouslyWithoutRequests() {
        val result = compare("[]"); assertEquals(0, result.created); assertTrue(result.state.requested.isEmpty())
    }
    @Test fun folderKeyNameAndStreamFallbackMatrixMatchesLegacy() {
        val cases = listOf(
            listOf("id","Name","2","explicit"), listOf("","Name","2",""),
            listOf("","Name","",""), listOf("","","",""), listOf("id","","","explicit")
        )
        for ((id,name,number,explicit) in cases) {
            val old = LegacyStalkerSeriesProcessor(); val current = LegacyStalkerSeriesProcessor()
            val a = old.findOrCreateStalkerSeasonFolder("42","parent","","",id,name,number,explicit,5)
            val b = StalkerSeasonFolderMapper { com.rabie.tv2.domain.model.ChannelRecord() }.resolve("42","parent","","",id,name,number,explicit,5,
                { current.findChById(it) }, { current.database.size }, { current.database.add(it) })
            assertEquals(Gson().toJson(a), Gson().toJson(b)); assertEquals("عام", b.g)
            val again = StalkerSeasonFolderMapper { com.rabie.tv2.domain.model.ChannelRecord() }.resolve("42","parent","other","new",id,name,number,explicit,5,
                { current.findChById(it) }, { fail("Existing folder must not request order"); 0 }, { fail("No duplicate insertion") })
            assertSame(b, again)
        }
    }

    @Test fun seasonMapperMatchesDelivered191FieldMatrixAndReuse() {
        val values = listOf("", "1", "series:2", "موسم", "  ")
        val gson = Gson()
        for (id in values) for (name in values) for (number in values) for (explicit in values) {
            val before = LegacyStalkerSeriesProcessor()
            val after = arrayListOf<com.rabie.tv2.domain.model.ChannelRecord>()
            // Pre-existing unrelated entry must affect order in exactly the same way.
            before.database.add(com.rabie.tv2.domain.model.ChannelRecord().apply { this.id = "unrelated" })
            after.add(com.rabie.tv2.domain.model.ChannelRecord().apply { this.id = "unrelated" })
            val mapper = StalkerSeasonFolderMapper { com.rabie.tv2.domain.model.ChannelRecord() }
            repeat(2) { call ->
                val old = before.findOrCreateStalkerSeasonFolder("42", "parent", "", "cover", id, name, number, explicit, 7)
                val mapped = mapper.resolve("42", "parent", "", "cover", id, name, number, explicit, 7,
                    { key -> after.firstOrNull { it.id == key } }, { after.size },
                    { entry -> synchronized(after) { after.add(entry) } })
                assertEquals(gson.toJson(old), gson.toJson(mapped))
                assertEquals(gson.toJson(before.database), gson.toJson(after))
                if (call == 1) assertSame(after.last(), mapped)
            }
        }
    }
}

/** Test-only storage/IO ports; exact production processor adapters are copied below. */
internal class SeriesScreen191 {
    val store=LegacyStalkerSeriesProcessor()
    var throwFolder=false;var throwFetch=false
    fun findOrCreateStalkerSeasonFolder(seriesId:String,parentId:String,genre:String,cover:String,
        id:String,name:String,number:String,explicit:String,index:Int):com.rabie.tv2.domain.model.ChannelRecord {
        if(throwFolder) throw IllegalStateException("folder")
        return store.findOrCreateStalkerSeasonFolder(seriesId,parentId,genre,cover,id,name,number,explicit,index)
    }
    fun createStalkerEpisode(item:org.json.JSONObject,series:String,parent:String,genre:String,cover:String,
        season:String,index:Int)=store.createStalkerEpisode(item,series,parent,genre,cover,season,index)
    fun fetchStalkerEpisodes(series:String,season:String,parent:String,genre:String,cover:String,name:String,done:Runnable) {
        if(throwFetch) throw IllegalStateException("fetch")
        store.fetchStalkerEpisodes(series,season,parent,genre,cover,name,done)
    }
}
internal fun SeriesScreen191.processStalkerSeriesItems(items: JSONArray, seriesId: String, parentId: String, genreName: String, coverImage: String, seriesName: String, onDone: Runnable): Int =
    com.rabie.tv2.data.sources.StalkerSeriesProcessor<com.rabie.tv2.domain.model.ChannelRecord>(
        resolveFolder = { id, name, number, explicit, index ->
            findOrCreateStalkerSeasonFolder(seriesId, parentId, genreName, coverImage, id, name, number, explicit, index)
        },
        addNested = { nested, folder ->
            addStalkerEpisodesFromArray(nested, seriesId, folder.id, genreName, coverImage, folder.streamId)
        },
        addEpisode = { item, season, index ->
            createStalkerEpisode(item, seriesId, parentId, genreName, coverImage, season, index)
        },
        fetchSeason = { season, done ->
            fetchStalkerEpisodes(seriesId, season.streamId, season.id, genreName, coverImage, season.n, Runnable { done() })
        }
    ).process(items) { onDone.run() }
internal fun SeriesScreen191.addStalkerEpisodesFromArray(arr: JSONArray, seriesId: String, parentFolderId: String, genre: String, cover: String, seasonId: String): Int =
    com.rabie.tv2.data.sources.StalkerSeriesProcessor.addEpisodes(arr) { item, index ->
        createStalkerEpisode(item, seriesId, parentFolderId, genre, cover, seasonId, index)
    }
internal fun SeriesScreen191.frozenProcess191(items: JSONArray, seriesId: String, parentId: String, genreName: String, coverImage: String, seriesName: String, onDone: Runnable): Int { var created: Int = 0; var seasonsToFetch: MutableList<com.rabie.tv2.domain.model.ChannelRecord> = ArrayList(); for (i in 0 until items!!.length()) { try { var item: JSONObject = items!!.optJSONObject(i); if (item == null) continue; var id: String = item.optString(      "id"      ,       ""      ); var name: String = item.optString(      "name"      ,       ""      ); var cmd: String = item.optString(      "cmd"      ,       ""      ); var explicitSeasonId: String = item.optString(      "season_id"      ,       ""      ); var seasonNumber: String = item.optString(      "season_number"      , item.optString(      "season_num"      ,       ""      )); var episodeNumber: String = item.optString(      "episode_number"      , item.optString(      "series_number"      ,       ""      )); var nested: JSONArray = item.optJSONArray(      "series"      ); if (nested == null) nested = item.optJSONArray(      "episodes"      ); if (nested == null) nested = item.optJSONArray(      "seasons"      ); var isSeasonStr: String = item.optString(      "is_season"      ,       ""      ); var hasEpisodeMarkers: Boolean = !episodeNumber.isEmpty() || item.has(      "episode_id"      ) || item.has(      "series_number"      ) || item.has(      "episode_number"      ); var isSeason: Boolean = !hasEpisodeMarkers && (item.optBoolean(      "is_season"      , false) || isSeasonStr.equals(      "1"      ) || isSeasonStr.equals(      "true"      , ignoreCase = true) || !explicitSeasonId.isEmpty() || !seasonNumber.isEmpty() || nested != null || (cmd.isEmpty() && (name!!.contains(      "موسم"      ) || name!!.toLowerCase()!!.contains(      "season"      )))); if (nested != null && nested.length() > 0) { var seasonFolder: com.rabie.tv2.domain.model.ChannelRecord = findOrCreateStalkerSeasonFolder(seriesId, parentId, genreName, coverImage, id, name, seasonNumber, explicitSeasonId, i); created++; created += frozenAddNested191(nested, seriesId, seasonFolder.id, genreName, coverImage, seasonFolder.streamId); } else if (isSeason) { var seasonFolder: com.rabie.tv2.domain.model.ChannelRecord = findOrCreateStalkerSeasonFolder(seriesId, parentId, genreName, coverImage, id, name, seasonNumber, explicitSeasonId, i); created++; seasonsToFetch.add(seasonFolder); } else if (!cmd.isEmpty()) { var seasonIdForEpisode: String = (if (!explicitSeasonId.isEmpty()) explicitSeasonId else seasonNumber); if (createStalkerEpisode(item, seriesId, parentId, genreName, coverImage, seasonIdForEpisode, i)) created++; } } catch (e: Exception) {} }; if (!seasonsToFetch.isEmpty()) { var remaining: AtomicInteger = AtomicInteger(seasonsToFetch.size); for (season in seasonsToFetch) fetchStalkerEpisodes(seriesId, season.streamId, season.id, genreName, coverImage, season.n, { ->  if (remaining.decrementAndGet() == 0) onDone.run(); }); } else onDone.run(); return created; }
internal fun SeriesScreen191.frozenAddNested191(arr: JSONArray, seriesId: String, parentFolderId: String, genre: String, cover: String, seasonId: String): Int { if (arr == null) return 0; var count: Int = 0; for (i in 0 until arr!!.length()) { try { var ep: JSONObject = arr!!.optJSONObject(i); if (ep == null) continue; if (createStalkerEpisode(ep, seriesId, parentFolderId, genre, cover, seasonId, i)) count++; } catch (e: Exception) {} }; return count; }
