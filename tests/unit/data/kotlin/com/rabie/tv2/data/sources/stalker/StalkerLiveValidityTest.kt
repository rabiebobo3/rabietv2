package com.rabie.tv2.data.sources.stalker

import com.rabie.tv2.data.sources.CatalogueJson135
import com.rabie.tv2.data.sources.stalker.StalkerLiveRepository;
import com.rabie.tv2.domain.sources.TextRequestTransport;
import java.io.File;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.domain.model.ChannelRecord

class StalkerLiveValidityTest {
    private class Fixture {
        var valid=true;var requests=0;var completed=0;var creates=0
        var onCreate:()->Unit={};var onGenres:()->Unit={};var onOrder:()->Unit={}
        var onAllow:()->Unit={};var onEmit:()->Unit={}
        val emitted=mutableListOf<com.rabie.tv2.domain.model.ChannelRecord>()
        lateinit var success:(String)->Unit;lateinit var failure:(String?)->Unit
        val transport=object:TextRequestTransport {
            override fun get(url:String,onSuccess:(String)->Unit,onError:(String?)->Unit) {
                requests++;success=onSuccess;failure=onError
            }
        }
        val repository=StalkerLiveRepository(transport,
            { CatalogueJson135.elements(it) { valid } },
            { creates++;onCreate();com.rabie.tv2.domain.model.ChannelRecord() },{valid})
        fun start() { repository.load("portal",{onGenres();mapOf("0" to "Group")},
            {onOrder();emitted.size},{onAllow();true},{emitted.add(it);onEmit()},{completed++}) }
    }
    private val json="""{"js":[{"id":"1","name":"One","cmd":"http://one"},{"id":"2","name":"Two","cmd":"http://two"}]}"""
    @Test fun invalidStartDoesNotRequest() {
        val f=Fixture();f.valid=false;f.start();assertEquals(0,f.requests);assertEquals(0,f.completed)
    }
    @Test fun staleResponseDoesNotCreateEmitOrComplete() {
        val f=Fixture();f.start();f.valid=false;f.success(json)
        assertEquals(0,f.creates);assertTrue(f.emitted.isEmpty());assertEquals(0,f.completed)
    }
    @Test fun staleNetworkErrorDoesNotComplete() {
        val f=Fixture();f.start();f.valid=false;f.failure(null);assertEquals(0,f.completed)
    }
    @Test fun factoryReentryPreventsEmission() {
        val f=Fixture();f.onCreate={f.valid=false};f.start();f.success(json)
        assertTrue(f.emitted.isEmpty());assertEquals(0,f.completed)
    }
    @Test fun genreSupplierReentryPreventsEmission() {
        val f=Fixture();f.onGenres={f.valid=false};f.start();f.success(json)
        assertTrue(f.emitted.isEmpty());assertEquals(0,f.completed)
    }
    @Test fun orderSupplierReentryPreventsEmission() {
        val f=Fixture();f.onOrder={f.valid=false};f.start();f.success(json)
        assertTrue(f.emitted.isEmpty());assertEquals(0,f.completed)
    }
    @Test fun filterReentryPreventsEmission() {
        val f=Fixture();f.onAllow={f.valid=false};f.start();f.success(json)
        assertTrue(f.emitted.isEmpty());assertEquals(0,f.completed)
    }
    @Test fun currentScopeKeepsEntriesAndCompletion() {
        val f=Fixture();f.start();f.success(json)
        assertEquals(listOf("1","2"),f.emitted.map { it.id });assertEquals(listOf(0,1),f.emitted.map {it.order})
        assertEquals(1,f.completed)
    }
    @Test fun temporarySpoolRevokedBeforeDeliveryIsDisposed() {
        val file=File.createTempFile("live-stale-",".json").also {it.writeText(json)}
        try {
            val f=Fixture();f.start();f.valid=false;f.success("@catalogue135:"+file.absolutePath)
            assertFalse(file.exists());assertTrue(f.emitted.isEmpty());assertEquals(0,f.completed)
        } finally {file.delete()}
    }
    @Test fun temporarySpoolClosesAndDeletesAfterFirstEmitRevokes() {
        val file=File.createTempFile("live-partial-",".json").also {it.writeText(json)}
        try {
            val f=Fixture();f.onEmit={f.valid=false};f.start();f.success("@catalogue135:"+file.absolutePath)
            assertEquals(1,f.emitted.size);assertEquals(0,f.completed);assertFalse(file.exists())
        } finally {file.delete()}
    }
    @Test fun persistentSpoolSurvivesMidReadRevocation() {
        val file=File.createTempFile("live-persistent-",".json").also {it.writeText(json)}
        try {
            val f=Fixture();f.onEmit={f.valid=false};f.start();f.success("@catalogue145:"+file.absolutePath)
            assertEquals(1,f.emitted.size);assertEquals(0,f.completed);assertEquals(json,file.readText())
        } finally {file.delete()}
    }
    @Test fun genericResourceOwningProducerIsDrainedAfterRevocation() {
        val f=Fixture();var closed=false;var yielded=0
        val repo=StalkerLiveRepository(f.transport,{sequence {
            try {repeat(3) {yielded++;yield(com.google.gson.JsonParser.parseString("{\"id\":\"$it\"}"))}}
            finally {closed=true}
        }},{com.rabie.tv2.domain.model.ChannelRecord()},{f.valid})
        repo.load("p",{emptyMap()},{0},{true},{f.emitted.add(it);f.valid=false},{f.completed++})
        f.success("unused");assertTrue(closed);assertEquals(3,yielded)
        assertEquals(1,f.emitted.size);assertEquals(0,f.completed)
    }
}
