package com.rabie.tv2

import com.rabie.tv2.data.sources.xtream.XtreamApiClient;
import com.rabie.tv2.domain.sources.TextRequestTransport;
import java.io.File;
import org.junit.Assert.*;
import org.junit.Test;

class XtreamApiValidityTest {
    private class Fixture {
        var valid=true
        var requests=0
        var addressCalls=0
        var onlineCalls=0
        val cache=hashMapOf<String,String>()
        val times=hashMapOf<String,Long>()
        val successes=mutableListOf<String>()
        val errors=mutableListOf<String?>()
        var success:((String)->Unit)?=null
        var failure:((String?)->Unit)?=null
        val transport=object:TextRequestTransport {
            override fun get(url:String,onSuccess:(String)->Unit,onError:(String?)->Unit) {
                requests++;success=onSuccess;failure=onError
            }
        }
        fun fetch(address:()->String={addressCalls++;"url"},online:()->Boolean={onlineCalls++;true}) {
            XtreamApiClient(transport,cache,times,100L,online,{1000L},{valid})
                .fetch(address,{successes.add(it)},{errors.add(it)})
        }
    }
    @Test fun invalidStartHasNoAddressOnlineOrTransportEffects() {
        val f=Fixture();f.valid=false;f.fetch()
        assertEquals(0,f.onlineCalls);assertEquals(0,f.addressCalls);assertEquals(0,f.requests)
    }
    @Test fun revokedNetworkSuccessCannotRepopulateClearedCache() {
        val f=Fixture();f.fetch();f.valid=false;f.success!!("[]")
        assertTrue(f.cache.isEmpty());assertTrue(f.times.isEmpty());assertTrue(f.successes.isEmpty())
    }
    @Test fun revokedNetworkFailureCannotTriggerOldFailover() {
        val f=Fixture();f.fetch();f.valid=false;f.failure!!("timeout");assertTrue(f.errors.isEmpty())
    }
    @Test fun revokedProviderErrorIsNotDelivered() {
        val f=Fixture();f.fetch();f.valid=false
        f.success!!("""{"user_info":{"status":"Expired"}}""")
        assertTrue(f.errors.isEmpty());assertTrue(f.cache.isEmpty())
    }
    @Test fun revocationDuringAddressBuildPreventsCacheHitAndTransport() {
        val f=Fixture();f.cache["url"]="cached";f.times["url"]=1000L
        f.fetch(address={f.valid=false;"url"})
        assertTrue(f.successes.isEmpty());assertEquals(0,f.requests);assertEquals("cached",f.cache["url"])
    }
    @Test fun revocationDuringOfflineCheckSuppressesError() {
        val f=Fixture();f.fetch(online={f.valid=false;false});assertTrue(f.errors.isEmpty())
    }
    @Test fun revokedTemporaryMarkerDeletesOnlyItsDisposableFile() {
        val file=File.createTempFile("xtream-stale-",".json").also { it.writeText("[]") }
        try {
            val f=Fixture();f.fetch();f.valid=false;f.success!!("@catalogue135:"+file.absolutePath)
            assertFalse(file.exists());assertTrue(f.successes.isEmpty())
        } finally {file.delete()}
    }
    @Test fun revokedPersistentMarkerRetainsDiskCache() {
        val file=File.createTempFile("xtream-persist-",".json").also { it.writeText("[]") }
        try {
            val f=Fixture();f.fetch();f.valid=false;f.success!!("@catalogue145:"+file.absolutePath)
            assertTrue(file.exists());assertEquals("[]",file.readText());assertTrue(f.successes.isEmpty())
        } finally {file.delete()}
    }
    @Test fun currentTemporaryMarkerIsDeliveredAndNotDeletedByClient() {
        val file=File.createTempFile("xtream-current-",".json").also { it.writeText("[]") }
        try {
            val f=Fixture();f.fetch();f.success!!("@catalogue135:"+file.absolutePath)
            assertTrue(file.exists());assertEquals(listOf("@catalogue135:"+file.absolutePath),f.successes)
            assertTrue(f.cache.isEmpty())
        } finally {file.delete()}
    }
    @Test fun currentResponseRetainsCachingAndErrorSemantics() {
        val f=Fixture();f.fetch();f.success!!("[]")
        assertEquals("[]",f.cache["url"]);assertEquals(1000L,f.times["url"])
        assertEquals(listOf("[]"),f.successes);f.failure!!(null)
        assertEquals(listOf<String?>(null),f.errors)
    }
}
