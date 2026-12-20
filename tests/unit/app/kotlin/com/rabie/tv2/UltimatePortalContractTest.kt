package com.rabie.tv2

import com.rabie.tv2.data.sources.*;
import com.rabie.tv2.domain.model.ChannelRecord;
import com.rabie.tv2.domain.sources.*;
import java.net.URI;
import java.nio.file.Files;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.features.login.*
import com.rabie.tv2.data.sources.stalker.*
import com.rabie.tv2.data.repositories.*

/** Fake-provider contracts derived from the inspected Ultimate497 APK; not device proof. */
class UltimatePortalContractTest {
    private class Portal(val path: String): StalkerSessionPort {
        override val maxRetries = 5
        val urls=mutableListOf<String>(); var accepted=""; var complete=false;var failed=false
        override fun request(url:String,timeoutMillis:Int,success:(String)->Unit,error:()->Unit) {
            urls.add(url);if(URI(url).path==path)success("token")else error()
        }
        override fun later(delayMillis:Long,action:()->Unit)=action()
        override fun acceptToken(token:String){}
        override fun acceptEndpoint(api:String){accepted=api}
        override fun complete(base:String,mac:String){complete=true}
        override fun failed(){failed=true}
    }
    private fun response(count:Int=10,total:Int=30,size:Int=10):String = JSONObject().put("js",JSONObject()
        .put("total_items",total).put("max_page_items",size).put("data",JSONArray().also { a ->
            repeat(count){a.put(JSONObject().put("id","$it").put("name","Item$it").put("cmd","cmd$it"))} })).toString()
    @Test fun acceptedPortalEndpointSurvivesProfileAndAccount() {
        val p=Portal("/portal.php");StalkerSessionCoordinator(p,{it}).handshake("https://provider.example","mac",0)
        assertTrue(p.complete);assertFalse(p.failed);assertEquals("https://provider.example/portal.php",p.accepted)
        assertTrue(p.urls.filter{!it.contains("action=handshake")}.all{URI(it).path==p.path})
    }
    @Test fun fourthAndFifthCandidatesAreReachable() {
        for(path in listOf("/c/server/load.php","/stalker_portal/c/server/load.php")) {
            val p=Portal(path);StalkerSessionCoordinator(p,{it}).handshake("https://provider.example","mac",0)
            assertTrue(p.complete);assertFalse(p.failed)
        }
    }
    @Test fun directPublicHttpNeverCallsPortal() {
        val transport=object:TextRequestTransport{override fun get(u:String,s:(String)->Unit,e:(String?)->Unit){fail("unexpected portal call")}}
        var result="";StalkerLiveLinkRepository(transport,{it},{true}).resolve("https://portal/portal.php",
            "ffmpeg https://stream.example/live.ts",{result=it},{fail()})
        assertEquals("https://stream.example/live.ts",result)
    }
    @Test fun localCommandUsesSelectedApi() {
        var request=""
        val transport=object:TextRequestTransport{override fun get(u:String,s:(String)->Unit,e:(String?)->Unit){request=u;s("""{"js":{"cmd":"ffmpeg https://stream.example/live.ts"}}""")}}
        StalkerLiveLinkRepository(transport,{it},{true}).resolve("https://portal/portal.php","http://localhost/ch/7_",{},{fail()})
        assertTrue(request.startsWith("https://portal/portal.php?"));assertFalse(request.contains("portal.php/server"))
    }
    @Test fun tenItemDeclaredPageDoesNotEndThirtyItemCategory() {
        val t=object:TextRequestTransport{override fun get(u:String,s:(String)->Unit,e:(String?)->Unit){s(response())}}
        var done=true;var count=0;var pages=0
        StalkerPageRepository(t,{ChannelRecord()},{true},onPageCount={pages=it}).load("https://portal/portal.php","7","C",1,
            StalkerPageRepository.Kind.MOVIE,{count},{true},{false},{count++},{},{done=it})
        assertEquals(10,count);assertEquals(3,pages);assertFalse(done)
    }
    @Test fun categoryPagesSurviveNewTransportAndRemainSourceSeparated() {
        val dir=Files.createTempDirectory("stalker-cache").toFile()
        try {
            var calls=0;val t=object:TextRequestTransport{override fun get(u:String,s:(String)->Unit,e:(String?)->Unit){calls++;s(response())}}
            fun cache(identity:String)=StalkerPageCacheTransport(t,dir,identity,6000,{true},now={1000})
            val url="https://portal/portal.php?action=get_ordered_list&type=vod&category=7&p=1"
            cache("sourceA").get(url,{},{fail()});cache("sourceA").get(url,{},{fail()});assertEquals(1,calls)
            cache("sourceB").get(url,{},{fail()});assertEquals(2,calls)
        } finally { dir.deleteRecursively() }
    }
    @Test fun expiredRefreshFailureDoesNotDeletePreviousGoodPage() {
        val dir=Files.createTempDirectory("stalker-cache").toFile()
        try {
            var broken=false
            val t=object:TextRequestTransport{override fun get(u:String,s:(String)->Unit,e:(String?)->Unit){if(broken)e("offline")else s(response())}}
            val url="https://portal/portal.php?action=get_ordered_list&type=vod&category=7&p=1"
            StalkerPageCacheTransport(t,dir,"A",100,{true},now={1000}).get(url,{},{fail()})
            val before=dir.listFiles()!!.single().readBytes();broken=true;var delivered=false
            StalkerPageCacheTransport(t,dir,"A",100,{true},now={2000}).get(url,{delivered=true},{fail()})
            assertTrue(delivered);assertArrayEquals(before,dir.listFiles()!!.single().readBytes())
        } finally { dir.deleteRecursively() }
    }
    @Test fun deniedResponseIsNotCached() {
        val dir=Files.createTempDirectory("stalker-cache").toFile()
        try {
            val t=object:TextRequestTransport{override fun get(u:String,s:(String)->Unit,e:(String?)->Unit){s("""{"js":{"error":"denied"}}""")}}
            StalkerPageCacheTransport(t,dir,"A",100,{true}).get("https://portal?action=get_ordered_list",{},{})
            assertEquals(0,dir.listFiles()!!.size)
        } finally {dir.deleteRecursively()}
    }
    @Test fun revokedCacheCallbackCannotPublish() {
        val dir=Files.createTempDirectory("stalker-cache").toFile()
        try {
            var callback:((String)->Unit)?=null;var valid=true
            val t=object:TextRequestTransport{override fun get(u:String,s:(String)->Unit,e:(String?)->Unit){callback=s}}
            StalkerPageCacheTransport(t,dir,"A",100,{valid}).get("https://portal?action=get_ordered_list",{fail()},{fail()})
            valid=false;callback!!(response());assertEquals(0,dir.listFiles()!!.size)
        }finally{dir.deleteRecursively()}
    }
    @Test fun guardRejectsDenialAndBrokenBodyButAcceptsEmptyCatalogue() {
        assertFalse(StalkerCatalogueGuardTransport.usable("""{"js":{"error":"denied","data":[]}}"""))
        assertFalse(StalkerCatalogueGuardTransport.usable("<html>login</html>"))
        assertFalse(StalkerCatalogueGuardTransport.usable("""{"js":{"data":["""))
        assertTrue(StalkerCatalogueGuardTransport.usable("""{"js":{"data":[]}}"""))
        assertTrue(StalkerCatalogueGuardTransport.usable(response()))
    }
    @Test fun metadataGeometryAndFallbackStayBounded() {
        assertEquals(3, StalkerPageBoundary.pages(30,10))
        assertEquals(3, StalkerPageBoundary.pages(42,14))
        assertEquals(3, StalkerPageBoundary.pages(50,20))
        assertNull(StalkerPageBoundary.pages(30,0));assertNull(StalkerPageBoundary.pages(-1,10))
        assertTrue(StalkerPageBoundary.done(3,10,10,3,true))
        assertFalse(StalkerPageBoundary.done(1,10,10,3,true))
        assertTrue(StalkerPageBoundary.done(2,14,0,null,true))
    }
}
