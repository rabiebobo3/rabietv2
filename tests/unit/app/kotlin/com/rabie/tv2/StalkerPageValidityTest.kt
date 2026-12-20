package com.rabie.tv2

import com.rabie.tv2.data.sources.stalker.StalkerPageRepository.Kind;
import com.rabie.tv2.data.sources.stalker.StalkerPageRepository;
import com.rabie.tv2.domain.sources.TextRequestTransport;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.domain.model.ChannelRecord

class StalkerPageValidityTest {
    private class Fixture {
        var valid=true; var requests=0; var creates=0; var progress=0
        val emitted=mutableListOf<com.rabie.tv2.domain.model.ChannelRecord>(); val finishes=mutableListOf<Boolean>()
        var onCreate:()->Unit={}; var onOrder:()->Unit={}; var onAllow:()->Unit={}
        var onExists:()->Unit={}; var onEmit:()->Unit={}; var onProgress:()->Unit={}
        lateinit var success:(String)->Unit; lateinit var failure:(String?)->Unit
        val transport=object:TextRequestTransport {
            override fun get(url:String,onSuccess:(String)->Unit,onError:(String?)->Unit) {
                requests++;success=onSuccess;failure=onError
            }
        }
        fun start(kind:Kind=Kind.MOVIE) {
            StalkerPageRepository(transport,{creates++;onCreate();com.rabie.tv2.domain.model.ChannelRecord()},{valid})
                .load("portal","category","Group",1,kind,
                    nextOrder={onOrder();emitted.size},allow={onAllow();true},exists={onExists();false},
                    emit={emitted.add(it);onEmit()},progress={progress++;onProgress()},finish={finishes.add(it)})
        }
    }
    private val json="""{"js":[{"id":"1","name":"One"},{"id":"2","name":"Two"}]}"""
    @Test fun invalidStartDoesNotRequestOrFinish() {
        val f=Fixture();f.valid=false;f.start();assertEquals(0,f.requests);assertTrue(f.finishes.isEmpty())
    }
    @Test fun oldMoviePageDoesNotParseEmitOrComplete() {
        val f=Fixture();f.start();f.valid=false;f.success(json)
        assertEquals(0,f.creates);assertTrue(f.emitted.isEmpty());assertTrue(f.finishes.isEmpty());assertEquals(0,f.progress)
    }
    @Test fun oldSeriesPageDoesNotParseEmitOrComplete() {
        val f=Fixture();f.start(Kind.SERIES);f.valid=false;f.success(json)
        assertEquals(0,f.creates);assertTrue(f.emitted.isEmpty());assertTrue(f.finishes.isEmpty())
    }
    @Test fun oldNetworkErrorDoesNotTouchNewCounters() {
        val f=Fixture();f.start();f.valid=false;f.failure(null);assertTrue(f.finishes.isEmpty())
    }
    @Test fun oldEmptyAndMalformedPagesDoNotMarkDone() {
        for (body in listOf("bad","{\"js\":[]}")) {
            val f=Fixture();f.start();f.valid=false;f.success(body);assertTrue(f.finishes.isEmpty())
        }
    }
    @Test fun entryFactoryReentryPreventsEmission() {
        val f=Fixture();f.onCreate={f.valid=false};f.start();f.success(json)
        assertTrue(f.emitted.isEmpty());assertTrue(f.finishes.isEmpty())
    }
    @Test fun orderSupplierReentryPreventsEmission() {
        val f=Fixture();f.onOrder={f.valid=false};f.start();f.success(json)
        assertTrue(f.emitted.isEmpty());assertTrue(f.finishes.isEmpty())
    }
    @Test fun filterReentryPreventsDuplicateLookupAndEmission() {
        val f=Fixture();var lookups=0;f.onExists={lookups++};f.onAllow={f.valid=false}
        f.start();f.success(json);assertEquals(0,lookups);assertTrue(f.emitted.isEmpty())
    }
    @Test fun duplicateLookupReentryPreventsEmission() {
        val f=Fixture();f.onExists={f.valid=false};f.start();f.success(json)
        assertTrue(f.emitted.isEmpty());assertTrue(f.finishes.isEmpty())
    }
    @Test fun revocationAfterFirstEmissionStopsRemainingItemsAndProgress() {
        val f=Fixture();f.onEmit={f.valid=false};f.start();f.success(json)
        assertEquals(1,f.emitted.size);assertEquals(0,f.progress);assertTrue(f.finishes.isEmpty())
    }
    @Test fun progressReentryCannotFinishAgainstNewCounters() {
        val f=Fixture();f.onProgress={f.valid=false};f.start();f.success(json)
        assertEquals(2,f.emitted.size);assertEquals(1,f.progress);assertTrue(f.finishes.isEmpty())
    }
    @Test fun currentPageRetainsMappingOrderAndStopPolicy() {
        for (kind in Kind.values()) {
            val f=Fixture();f.start(kind);f.success(json)
            assertEquals(listOf(0,1),f.emitted.map {it.order});assertEquals(1,f.progress)
            assertEquals(listOf(true),f.finishes)
            assertEquals(if(kind==Kind.MOVIE) "1" else "series_1",f.emitted.first().id)
        }
    }
}
