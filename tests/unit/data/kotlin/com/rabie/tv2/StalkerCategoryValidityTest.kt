package com.rabie.tv2

import com.rabie.tv2.data.sources.stalker.StalkerCategoryRepository.Kind;
import com.rabie.tv2.data.sources.stalker.StalkerCategoryRepository;
import com.rabie.tv2.domain.sources.TextRequestTransport;
import org.junit.Assert.*;
import org.junit.Test;

class StalkerCategoryValidityTest {
    private class Fixture {
        var valid=true
        var requests=0
        var completed=0
        var accesses=0
        var current=linkedMapOf<String,String>()
        var afterTarget:()->Unit={}
        lateinit var success:(String)->Unit
        lateinit var failure:(String?)->Unit
        val transport=object:TextRequestTransport {
            override fun get(url:String,onSuccess:(String)->Unit,onError:(String?)->Unit) {
                requests++;success=onSuccess;failure=onError
            }
        }
        val repository=StalkerCategoryRepository(transport) {valid}
        fun target():MutableMap<String,String> {accesses++;afterTarget();return current}
        fun load(kind:Kind=Kind.LIVE) {repository.load("portal",kind,::target) {completed++}}
    }
    private val json="""{"js":[{"id":"1","title":"One"},{"id":"2","title":"Two"}]}"""
    @Test fun invalidStartDoesNotSendOrComplete() {
        val f=Fixture();f.valid=false;f.load();assertEquals(0,f.requests);assertEquals(0,f.completed)
    }
    @Test fun oldLiveReplyDoesNotWriteReplacementMap() {
        val f=Fixture();f.load();f.valid=false;f.current=linkedMapOf("new" to "kept");f.success(json)
        assertEquals(mapOf("new" to "kept"),f.current);assertEquals(0,f.accesses);assertEquals(0,f.completed)
    }
    @Test fun oldMovieReplyDoesNotWriteOrContinue() {
        val f=Fixture();f.load(Kind.MOVIE);f.valid=false;f.success(json)
        assertTrue(f.current.isEmpty());assertEquals(0,f.completed)
    }
    @Test fun oldSeriesReplyDoesNotWriteOrContinue() {
        val f=Fixture();f.load(Kind.SERIES);f.valid=false;f.success(json)
        assertTrue(f.current.isEmpty());assertEquals(0,f.completed)
    }
    @Test fun staleFailureCannotAdvanceNextLoadStage() {
        val f=Fixture();f.load();f.valid=false;f.failure("error")
        assertEquals(0,f.completed);assertEquals(0,f.accesses)
    }
    @Test fun staleMalformedReplyDoesNotComplete() {
        val f=Fixture();f.load();f.valid=false;f.success("bad");assertEquals(0,f.completed)
    }
    @Test fun directDecodeChecksValidityBeforeTargetAccess() {
        val f=Fixture();f.valid=false;f.repository.decode(json,Kind.LIVE,f::target)
        assertEquals(0,f.accesses);assertTrue(f.current.isEmpty())
    }
    @Test fun targetReentryCannotWriteToNewMapOrComplete() {
        val f=Fixture();f.afterTarget={f.valid=false;f.current=linkedMapOf("new" to "kept")}
        f.load();f.success(json);assertEquals(mapOf("new" to "kept"),f.current)
        assertEquals(1,f.accesses);assertEquals(0,f.completed)
    }
    @Test fun currentReplyStillMapsAllItemsAndCompletes() {
        val f=Fixture();f.load();f.success(json)
        assertEquals(mapOf("1" to "One","2" to "Two"),f.current);assertEquals(1,f.completed)
    }
    @Test fun currentMalformedReplyRetainsCompletionPolicy() {
        val f=Fixture();f.load();f.success("bad");assertEquals(1,f.completed);assertTrue(f.current.isEmpty())
    }
    @Test fun currentFailureRetainsCompletionPolicyWithoutMapAccess() {
        val f=Fixture();f.load();f.failure(null);assertEquals(1,f.completed);assertEquals(0,f.accesses)
    }
    @Test fun validityRecheckedBetweenItemsStopsFurtherWrites() {
        val f=Fixture()
        f.current=object:LinkedHashMap<String,String>() {
            override fun put(key:String,value:String):String? {
                val result=super.put(key,value);f.valid=false;return result
            }
        }
        f.load();f.success(json)
        assertEquals(mapOf("1" to "One"),f.current);assertEquals(1,f.accesses);assertEquals(0,f.completed)
    }
}
