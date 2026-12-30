package com.rabie.tv2

import com.rabie.tv2.data.repositories.catalogue.FileSmartCacheRepository;
import com.rabie.tv2.domain.catalogue.SmartCacheCodec;
import com.rabie.tv2.domain.catalogue.SmartCacheSnapshot;
import java.io.*;
import java.nio.file.Files;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.features.login.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.data.sources.*
import com.rabie.tv2.domain.catalogue.SmartCacheRepository
import com.rabie.tv2.presentation.adapters.*
import com.rabie.tv2.data.sources.stalker.*
import com.rabie.tv2.data.repositories.*
class SmartCacheRepositoryTest {
    private data class RestoredEntry191(val id:String,val group:String,val kind:String,
        val removed:Boolean=false,val adult:Boolean=false)
    private class RestoreFixture191(val mask:Int,val empty:Boolean,val kids:Boolean,val fault:Int=0,val liveReads:Boolean=false)
        :SmartCacheSnapshot.RestorePort<RestoredEntry191> {
        val cache=SmartCacheSnapshot<RestoredEntry191>()
        val database=mutableListOf(RestoredEntry191("previous","previous","live"))
        val live=mutableListOf("old-live");val movies=mutableListOf("old-movie");val series=mutableListOf("old-series")
        val categories=MutableList<MutableMap<String,String>>(6){hashMapOf("old" to "$it")}
        val events=mutableListOf<String>();var steps=0;var currentKids=kids
        val originals:List<MutableMap<String,String>>
        init {
            if(!empty)cache.entries.addAll(listOf(
                RestoredEntry191("removed","g","movie",removed=true),
                RestoredEntry191("adult","g","series",adult=true),
                RestoredEntry191("hidden","hidden","live"),
                RestoredEntry191("film","g","movie"),RestoredEntry191("show","g","series"),
                RestoredEntry191("channel","g","live"),RestoredEntry191("unknown","g","other")))
            originals=listOf(cache.stalkerMovieCategories,cache.stalkerSeriesCategories,cache.stalkerGenres,
                cache.xtLiveCats,cache.xtVodCats,cache.xtSeriesCats)
            for(i in 0..5)if(mask and (1 shl i)!=0)originals[i]["new"]="$i"
        }
        fun step(event:String){events.add(event);steps++;if(steps==fault)throw IllegalStateException(event)}
        override fun clearDatabase(){step("clearDatabase");database.clear()
            if(liveReads)cache.stalkerMovieCategories=hashMapOf("replacement" to "late")}
        override fun appendDatabase(entries:MutableList<RestoredEntry191>){step("append");assertSame(cache.entries,entries);database.addAll(entries)}
        override fun clearLive(){step("clearLive");live.clear()}
        override fun clearMovies(){step("clearMovies");movies.clear()}
        override fun clearSeries(){step("clearSeries");series.clear()}
        override fun databaseSnapshot():Iterable<RestoredEntry191>{step("snapshot");return database.toList()}
        override fun deleted(entry:RestoredEntry191):Boolean {step("deleted:"+entry.id);if(liveReads)currentKids=entry.id!="adult";return entry.removed}
        override val kidsMode:Boolean get(){step("kids");return currentKids}
        override fun adult(entry:RestoredEntry191):Boolean{step("adult:"+entry.id);return entry.adult}
        override fun deletedGroup(entry:RestoredEntry191):Boolean{step("group:"+entry.id);return entry.group=="hidden"}
        override fun type(entry:RestoredEntry191):String{step("type:"+entry.id);return entry.kind}
        override fun addMovie(entry:RestoredEntry191){step("movie:"+entry.id);movies.add(entry.id)}
        override fun addSeries(entry:RestoredEntry191){step("series:"+entry.id);series.add(entry.id)}
        override fun addLive(entry:RestoredEntry191){step("live:"+entry.id);live.add(entry.id)}
        fun category(index:Int,value:MutableMap<String,String>){step("category:$index");assertSame(originals[index],value);categories[index]=value}
        override fun movieCategories(value:MutableMap<String,String>)=category(0,value)
        override fun seriesCategories(value:MutableMap<String,String>)=category(1,value)
        override fun genres(value:MutableMap<String,String>)=category(2,value)
        override fun xtLive(value:MutableMap<String,String>)=category(3,value)
        override fun xtVod(value:MutableMap<String,String>)=category(4,value)
        override fun xtSeries(value:MutableMap<String,String>)=category(5,value)
        override fun hasDatabaseEntries():Boolean{step("hasDatabaseEntries");return database.isNotEmpty()}
        fun frozen191():Boolean {
            val restored=cache.entries
            val stm=cache.stalkerMovieCategories;val sse=cache.stalkerSeriesCategories
            val sgn=cache.stalkerGenres;val xlc=cache.xtLiveCats;val xvc=cache.xtVodCats;val xsc=cache.xtSeriesCats
            if(!restored.isEmpty()) {
                clearDatabase();appendDatabase(restored);clearLive();clearMovies();clearSeries()
                for(c in databaseSnapshot()) {
                    if(deleted(c))continue
                    if(kidsMode && adult(c))continue
                    if(deletedGroup(c))continue
                    val t=type(c)
                    if(t.equals("movie"))addMovie(c)else if(t.equals("series"))addSeries(c)else addLive(c)
                }
            }
            if(!stm.isEmpty())movieCategories(stm)
            if(!sse.isEmpty())seriesCategories(sse)
            if(!sgn.isEmpty())genres(sgn)
            if(!xlc.isEmpty())xtLive(xlc)
            if(!xvc.isEmpty())xtVod(xvc)
            if(!xsc.isEmpty())xtSeries(xsc)
            return hasDatabaseEntries()
        }
        fun result(actual:Boolean):List<Any?> {
            val result=runCatching{if(actual)cache.restore191(this)else frozen191()}
            return listOf(events.toList(),database.toList(),live.toList(),movies.toList(),series.toList(),
                categories.map{it.toMap()},categories.mapIndexed{i,map->map===originals[i]},
                result.getOrNull(),result.exceptionOrNull()?.javaClass?.name,result.exceptionOrNull()?.message)
        }
    }
    @Test fun cacheRestorationPolicyMatchesFrozen191FiltersEmptySectionsAndReferenceIdentity() {
        for(mask in 0..63)for(empty in listOf(false,true))for(kids in listOf(false,true)) {
            assertEquals(RestoreFixture191(mask,empty,kids).result(false),RestoreFixture191(mask,empty,kids).result(true))
        }
    }
    @Test fun cacheRestorationFailuresKeepEveryOriginalPartialWriteWithoutRollback() {
        for(fault in 1..60)for(empty in listOf(false,true))for(kids in listOf(false,true)) {
            assertEquals(RestoreFixture191(63,empty,kids,fault).result(false),RestoreFixture191(63,empty,kids,fault).result(true))
        }
    }
    @Test fun cacheRestorationCapturesCategoryReferencesButReadsKidsModePerEntry() {
        val old=RestoreFixture191(63,false,true,liveReads=true);val now=RestoreFixture191(63,false,true,liveReads=true)
        assertEquals(old.result(false),now.result(true))
        assertTrue(now.series.contains("adult"))
        assertSame(now.originals[0],now.categories[0])
        assertNotSame(now.cache.stalkerMovieCategories,now.categories[0])
        assertFalse(now.movies.contains("removed"));assertFalse(now.live.contains("hidden"))
    }
    private class SaveFixture191(val refreshingValue:Boolean=false,val ready:Boolean=true,
        val blank:Boolean=false,val fault:Int=0,val fatal:Boolean=false,val deferred:Boolean=false,
        val badErrorLogger:Boolean=false) : com.rabie.tv2.domain.catalogue.SmartCacheRepository.SavePort<String> {
        val events=mutableListOf<String>();var steps=0;var reads=0
        val data=mutableListOf("first","second");val category=hashMapOf("cat" to "before")
        var later:((Int,Int)->MutableList<String>)?=null
        fun step(name:String) {events.add(name);steps++;if(steps==fault){
            if(fatal)throw AssertionError(name)else throw IllegalStateException(name)}}
        override val refreshing:Boolean get(){step("refresh");return refreshingValue}
        override val serverId:String get(){reads++;step("server:$reads");return if(blank)"" else "source-$reads"}
        override fun categories():SmartCacheSnapshot<String>{step("categories");return SmartCacheSnapshot<String>().also {it.stalkerGenres=category}}
        override fun repository():com.rabie.tv2.domain.catalogue.SmartCacheRepository<String> {
            step("repository")
            return object:com.rabie.tv2.domain.catalogue.SmartCacheRepository<String> {
                override fun load(serverId:String,ttlMillis:Long,onReadError:(Throwable)->Unit,onOversized:()->Unit):SmartCacheSnapshot<String>?=error("unexpected load")
                override fun delete(serverId:String){error("unexpected delete")}
                override fun isValid(serverId:String,ttlMillis:Long):Boolean=error("unexpected validation")
                override fun save(serverId:String,nextChunk:(Int,Int)->MutableList<String>,categories:SmartCacheSnapshot<String>) {
                    step("write:$serverId");assertSame(category,categories.stalkerGenres)
                    category["cat"]="during-write"
                    if(deferred)later=nextChunk
                    else {
                        events.add("chunk0:"+nextChunk(0,1));data.add("third")
                        events.add("chunk1:"+nextChunk(1,8));step("write-complete")
                    }
                }
            }
        }
        override fun chunk(start:Int,count:Int):MutableList<String> {step("read:$start:$count");return data.drop(start).take(count).toMutableList()}
        override val preferencesReady:Boolean get(){step("preferencesReady");return ready}
        override fun markSaved(cacheId:String){step("mark:$cacheId")}
        override fun saved(){step("saved:"+data.size)}
        override fun failed(error:Throwable){events.add("error:"+error.javaClass.name+":"+error.message);if(badErrorLogger)throw IllegalArgumentException("error logger")}
        fun frozen191() {
            if(refreshing)return
            try {
                val cacheId=if(serverId.isEmpty())"default" else serverId
                val categories=categories()
                repository().save(serverId,{start,count->chunk(start,count)},categories)
                if(preferencesReady)markSaved(cacheId)
                saved()
            }catch(error:Throwable){failed(error)}
        }
        fun result(actual:Boolean):List<Any?> {
            val result=runCatching{if(actual)com.rabie.tv2.domain.catalogue.SmartCacheRepository.save191(this)else frozen191()}
            return listOf(events.toList(),reads,data.toList(),category.toMap(),result.exceptionOrNull()?.javaClass?.name,result.exceptionOrNull()?.message)
        }
    }
    @Test fun cacheSaveSequencingMatchesFrozenGuardsLiveReadsAndEveryFailureBoundary() {
        for(refreshing in listOf(false,true))for(ready in listOf(false,true))for(blank in listOf(false,true))
        for(fatal in listOf(false,true))for(fault in 0..18) {
            assertEquals(SaveFixture191(refreshing,ready,blank,fault,fatal).result(false),
                SaveFixture191(refreshing,ready,blank,fault,fatal).result(true))
        }
        val f=SaveFixture191();f.result(true)
        assertTrue(f.events.contains("write:source-3"));assertTrue(f.events.contains("mark:source-2"))
        assertTrue(f.events.indexOf("repository")<f.events.indexOf("server:3"))
        val empty=SaveFixture191(blank=true);empty.result(true)
        assertTrue(empty.events.contains("mark:default"));assertEquals(2,empty.reads)
    }
    @Test fun cacheSaveKeepsDeferredChunkReadsLiveAndOutsideOriginalCatch() {
        val old=SaveFixture191(deferred=true);val now=SaveFixture191(deferred=true)
        assertEquals(old.result(false),now.result(true))
        old.data.add("late");now.data.add("late")
        assertEquals(old.later!!(0,10),now.later!!(0,10));assertEquals(listOf("first","second","late"),now.later!!(0,10))
        val a=SaveFixture191(fault=11,deferred=true);val b=SaveFixture191(fault=11,deferred=true)
        assertEquals(a.result(false),b.result(true))
        // Deferred chunk supplier errors propagate to its caller, not to the completed save catch.
        val before=b.events.count{it.startsWith("error:")}
        assertEquals(runCatching {a.later!!(0,10)}.exceptionOrNull()?.javaClass,
            runCatching {b.later!!(0,10)}.exceptionOrNull()?.javaClass)
        assertEquals(before,b.events.count{it.startsWith("error:")})
    }
    @Test fun cacheSaveFailureLoggerAndPreGuardErrorsAreNotSwallowed() {
        val f=SaveFixture191(fault=1)
        val before=f.result(true);assertEquals(1,f.steps);assertTrue(before.toString().contains("IllegalStateException"))
        assertFalse(f.events.any{it.startsWith("error:")})
        val old=SaveFixture191(fault=7,badErrorLogger=true);val now=SaveFixture191(fault=7,badErrorLogger=true)
        assertEquals(old.result(false),now.result(true))
        assertTrue(now.events.last().startsWith("error:"))
    }
    private class LifecycleFixture191(val freshValue:Boolean=true,val ready:Boolean=true,
        val missing:Boolean=false,val fault:Int=0,val fatal:Boolean=false,val badLogger:Boolean=false,
        val blankAfterDelete:Boolean=false) :com.rabie.tv2.domain.catalogue.SmartCacheRepository<String> {
        val events=mutableListOf<String>();var steps=0;var source="initial";var timestamp=true
        val cache=SmartCacheSnapshot<String>().apply{entries.add("restored")}
        fun step(name:String){events.add(name);steps++;if(steps==fault){if(fatal)throw AssertionError(name)else throw IllegalStateException(name)}}
        fun fresh():Boolean{step("fresh");return freshValue}
        fun repository():com.rabie.tv2.domain.catalogue.SmartCacheRepository<String>{step("repository");source="resolved";return this}
        fun serverId():String{step("server:$source");return source}
        fun ttl():Long{step("ttl");return 100L}
        fun preferencesReady():Boolean{step("preferences");return ready}
        fun removeTimestamp(id:String){step("remove:$id");timestamp=false}
        fun readError(error:Throwable){step("readError:"+error.message)}
        fun oversized(){step("oversized")}
        fun restore(value:SmartCacheSnapshot<String>):Boolean {step("restore");assertSame(cache,value);return value.entries.isNotEmpty()}
        fun failed(error:Throwable){events.add("failed:"+error.javaClass.name+":"+error.message);if(badLogger)throw IllegalArgumentException("logger")}
        override fun load(serverId:String,ttlMillis:Long,onReadError:(Throwable)->Unit,onOversized:()->Unit):SmartCacheSnapshot<String>? {
            step("load:$serverId:$ttlMillis");onReadError(IOException("stream"));onOversized();return if(missing)null else cache
        }
        override fun isValid(serverId:String,ttlMillis:Long):Boolean {step("valid:$serverId:$ttlMillis");return !missing}
        override fun delete(serverId:String){step("delete:$serverId");source=if(blankAfterDelete)"" else "changed-by-delete"}
        override fun save(serverId:String,nextChunk:(Int,Int)->MutableList<String>,categories:SmartCacheSnapshot<String>){error("unexpected save")}
        fun frozenLoad():Boolean {try {
            if(!fresh())return false
            val restoredCache=repository().load(serverId(),ttl(),::readError,::oversized)?:return false
            return restore(restoredCache)
        }catch(error:Throwable){failed(error);return false}}
        fun frozenValid():Boolean=try{fresh() && repository().isValid(serverId(),ttl())}catch(e:Exception){false}
        fun frozenDelete(){try{repository().delete(serverId());val id=serverId().ifEmpty{"default"};if(preferencesReady())removeTimestamp(id)}catch(e:Exception){}}
        fun result(actual:Boolean,operation:Int):List<Any?> {
            val result=runCatching<Any> {
                if(actual)when(operation) {
                    0->com.rabie.tv2.domain.catalogue.SmartCacheRepository.load191(::fresh,::repository,::serverId,::ttl,::readError,::oversized,::restore,::failed)
                    1->com.rabie.tv2.domain.catalogue.SmartCacheRepository.valid191(::fresh,::repository,::serverId,::ttl)
                    else->com.rabie.tv2.domain.catalogue.SmartCacheRepository.delete191(::repository,::serverId,::preferencesReady,::removeTimestamp)
                } else when(operation){0->frozenLoad();1->frozenValid();else->frozenDelete()}
            }
            return listOf(events.toList(),source,timestamp,result.getOrNull(),result.exceptionOrNull()?.javaClass?.name,result.exceptionOrNull()?.message)
        }
    }
    @Test fun cacheReadValidityAndDeletionKeepAllOriginalOrderingAndFailureBoundaries() {
        for(operation in 0..2)for(fresh in listOf(false,true))for(ready in listOf(false,true))
        for(missing in listOf(false,true))for(fatal in listOf(false,true))for(fault in 0..12) {
            assertEquals(LifecycleFixture191(fresh,ready,missing,fault,fatal).result(false,operation),
                LifecycleFixture191(fresh,ready,missing,fault,fatal).result(true,operation))
        }
    }
    @Test fun cacheLifecycleKeepsDistinctThrowableCatchesAndCurrentSourceAfterDelete() {
        for(operation in 0..2) {
            val f=LifecycleFixture191(fault=1,fatal=true)
            val result=f.result(true,operation)
            if(operation==0){assertEquals(false,result[3]);assertNull(result[4]);assertTrue(f.events.last().startsWith("failed:"))}
            else {assertEquals(AssertionError::class.java.name,result[4]);assertFalse(f.events.any{it.startsWith("failed:")})}
        }
        val current=LifecycleFixture191();current.result(true,2)
        assertTrue(current.events.contains("remove:changed-by-delete"));assertFalse(current.timestamp)
        val blank=LifecycleFixture191(blankAfterDelete=true);blank.result(true,2);assertTrue(blank.events.contains("remove:default"))
        val failedDelete=LifecycleFixture191(fault=3);failedDelete.result(true,2);assertTrue(failedDelete.timestamp)
        val errorLogger=LifecycleFixture191(fault=2,badLogger=true)
        assertEquals(IllegalArgumentException::class.java.name,errorLogger.result(true,0)[4])
        val missing=LifecycleFixture191(missing=true);missing.result(true,0);assertFalse(missing.events.contains("restore"))
    }
    @Test fun cacheIndexFreshnessKeepsMissingTimestampClockRollbackOverflowAndLazyTtlReads() {
        for(stalker in listOf(false,true))for(fetched in listOf(-1L,0L,1L,100L,Long.MAX_VALUE))
        for(now in listOf(0L,99L,100L,101L,200L,Long.MIN_VALUE,Long.MAX_VALUE))for(fault in 0..4) {
            fun run(actual:Boolean):List<Any?> {
                val events=mutableListOf<String>();var steps=0
                fun step(name:String){events.add(name);steps++;if(steps==fault)throw IllegalStateException(name)}
                val isStalker={step("stalker");stalker};val read={step("timestamp");fetched}
                val clock={step("clock");now};val ttl={step("ttl");100L}
                fun frozen():Boolean{if(!isStalker())return true;val timestamp=read();if(timestamp<=0L)return true
                    val age=clock()-timestamp;return age>=0 && age<ttl()}
                val result=runCatching{if(actual)com.rabie.tv2.domain.catalogue.SmartCacheRepository.indexFresh191(isStalker,read,clock,ttl)else frozen()}
                return listOf(events,result.getOrNull(),result.exceptionOrNull()?.javaClass?.name,result.exceptionOrNull()?.message)
            }
            assertEquals(run(false),run(true))
        }
    }
    private class Codec : SmartCacheCodec<String> {
        var reads = 0
        var readError = false
        var throwRead = false
        var writtenServer: String? = null
        var writtenTime = 0L
        override fun read(source: Reader, onReadError: (Throwable) -> Unit): SmartCacheSnapshot<String> {
            reads++
            return source.use {
                if (throwRead) throw IOException("fixture")
                if (readError) onReadError(IOException("partial"))
                SmartCacheSnapshot<String>().apply { entries.add(it.readText()) }
            }
        }
        override fun write(target: Writer, nextChunk: (Int, Int) -> MutableList<String>, categories: SmartCacheSnapshot<String>, timestamp: Long, serverId: String) {
            writtenServer = serverId; writtenTime = timestamp
            target.use { it.write(nextChunk(0, 1200).joinToString("|")) }
        }
    }
    private class Fixture {
        val directory = Files.createTempDirectory("cache-repository-test").toFile()
        val codec = Codec()
        var now = 1000000L
        val repository = FileSmartCacheRepository(directory, codec) { now }
        fun file(id: String = "s") = File(directory, "smart_cache_${id.ifEmpty { "default" }}.json")
        fun seed(id: String = "s", age: Long = 0L): File = file(id).apply {
            writeText("old-data"); check(setLastModified(now - age))
        }
        fun load(id: String = "s", ttl: Long = 100L) = repository.load(id, ttl, { fail("Unexpected read error") }, { fail("Unexpected oversized file") })
    }
    private fun withFixture(test: (Fixture) -> Unit) {
        val f = Fixture(); try { test(f) } finally { f.directory.deleteRecursively() }
    }
    @Test fun missingFileDoesNotInvokeCodec() = withFixture { f ->
        assertNull(f.load()); assertFalse(f.repository.isValid("s", 100)); assertEquals(0, f.codec.reads)
    }
    @Test fun emptyServerUsesExistingDefaultFilename() = withFixture { f ->
        f.seed(""); assertEquals(listOf("old-data"), f.load("")!!.entries)
        assertEquals("smart_cache_default.json", f.file("").name)
    }
    @Test fun freshFileIsReadWithoutRewriting() = withFixture { f ->
        val file = f.seed(age = 99); val modified = file.lastModified()
        assertEquals(listOf("old-data"), f.load()!!.entries)
        assertEquals(modified, file.lastModified()); assertTrue(f.repository.isValid("s", 100))
    }
    @Test fun exactTtlBoundaryRejectsBothLoadAndValidity() = withFixture { f ->
        f.seed(age = 100); assertNull(f.load()); assertFalse(f.repository.isValid("s", 100))
    }
    @Test fun expiredFileIsNotReadOrDeleted() = withFixture { f ->
        val file = f.seed(age = 101); assertNull(f.load()); assertTrue(file.exists()); assertEquals(0, f.codec.reads)
    }
    @Test fun oversizedFreshFileFollowsExistingDeletePolicy() = withFixture { f ->
        val file = f.seed(); RandomAccessFile(file, "rw").use { it.setLength(45000001L) }; check(file.setLastModified(f.now))
        var oversized = 0
        assertNull(f.repository.load("s", 100, { fail() }, { oversized++ }))
        assertEquals(1, oversized); assertFalse(file.exists()); assertEquals(0, f.codec.reads)
    }
    @Test fun expiryIsCheckedBeforeOversizeAsBefore() = withFixture { f ->
        val file = f.seed(); RandomAccessFile(file, "rw").use { it.setLength(45000001L) }; check(file.setLastModified(f.now - 101))
        assertNull(f.load()); assertTrue(file.exists())
    }
    @Test fun deleteAffectsOnlySelectedServer() = withFixture { f ->
        f.seed("one"); f.seed("two"); f.repository.delete("one")
        assertFalse(f.file("one").exists()); assertTrue(f.file("two").exists())
    }
    @Test fun partialReadDiagnosticStillReachesCaller() = withFixture { f ->
        f.seed(); f.codec.readError = true; var errors = 0
        val result = f.repository.load("s", 100, { errors++ }, { fail() })
        assertEquals(1, errors); assertNull(result)
    }
    @Test fun decoderFailurePropagatesWithoutDeletingFile() = withFixture { f ->
        f.seed(); f.codec.throwRead = true
        try { f.load(); fail() } catch (_: IOException) {}
        assertTrue(f.file().exists())
    }
    @Test fun saveUsesInjectedTimeServerAndChunkSupplier() = withFixture { f ->
        f.repository.save("s", { start, count -> assertEquals(0, start); assertEquals(1200, count); arrayListOf("a", "b") }, SmartCacheSnapshot())
        assertEquals("a|b", f.file().readText()); assertEquals("s", f.codec.writtenServer)
        assertEquals(f.now, f.codec.writtenTime)
    }
    @Test fun savingOneSourceDoesNotReplaceAnother() = withFixture { f ->
        f.seed("other"); f.repository.save("s", { _, _ -> arrayListOf("new") }, SmartCacheSnapshot())
        assertEquals("old-data", f.file("other").readText()); assertEquals("new", f.file().readText())
    }
    @Test fun failedWriteKeepsPreviousSnapshotAndRemovesTemporaryFile() = withFixture { f ->
        f.seed()
        val bad = object : SmartCacheCodec<String> {
            override fun read(source: Reader, onReadError: (Throwable) -> Unit): SmartCacheSnapshot<String> = throw IOException()
            override fun write(target: Writer, nextChunk: (Int, Int) -> MutableList<String>, categories: SmartCacheSnapshot<String>, timestamp: Long, serverId: String) {
                target.use { it.write("partial"); throw IOException("disk/codec failure") }
            }
        }
        try { FileSmartCacheRepository(f.directory, bad) { f.now }.save("s", { _, _ -> arrayListOf() }, SmartCacheSnapshot()); fail() }
        catch (_: IOException) {}
        assertEquals("old-data", f.file().readText())
        assertEquals(1, f.directory.listFiles()!!.size)
    }

}
