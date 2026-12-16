package com.rabie.tv2

import com.rabie.tv2.data.sources.*;
import com.rabie.tv2.domain.model.ChannelRecord;
import com.rabie.tv2.domain.sources.TextRequestTransport;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.features.catalogue.store.CatalogueStore145
import com.rabie.tv2.features.login.*
import com.rabie.tv2.features.main.runtime.*

class Live186IntegrationTest {
 private class Transport(val handler:(String,(String)->Unit,(String?)->Unit)->Unit):TextRequestTransport {
  val urls=ArrayList<String>()
  override fun get(url:String,onSuccess:(String)->Unit,onError:(String?)->Unit){urls.add(url);handler(url,onSuccess,onError)}
 }
 private val good="""{"js":{"data":[{"id":"7","name":"live","cmd":"http://fixture/live"}]}}"""
 private fun withDirectory(work:(java.io.File)->Unit){val d=Files.createTempDirectory("live186").toFile();try{work(d)}finally{d.deleteRecursively()}}
 @Test fun actualStoreMarkerGuardAndDecoderAreOneWorkingPath()=withDirectory { d ->
  val bytes=good.toByteArray();val file=CatalogueStore145(d).receive("source",ByteArrayInputStream(bytes),bytes.size.toLong()){false}
  var failures=0;val found=ArrayList<ChannelRecord>()
  val t=Transport{_,ok,_->ok("@catalogue145:"+file.absolutePath)}
  val guard=StalkerCatalogueGuardTransport(t,{true},{failures++})
  StalkerLiveRepository(guard,{CatalogueJson135.elements(it)},{ChannelRecord()}).load("https://fixture/portal.php",{emptyMap()},{0},{true},{found.add(it)},{})
  assertEquals(1,found.size);assertEquals(0,failures);assertTrue(file.exists());assertEquals("http://fixture/live",found[0].cmd)
 }
 @Test fun temporaryReplyIsValidatedBeforeDecoderDeletesIt()=withDirectory { d ->
  val f=java.io.File(d,"temp.json").apply{writeText(good)};val marker="@catalogue135:"+f.absolutePath
  assertTrue(StalkerCatalogueGuardTransport.usable(marker));assertTrue(f.exists())
  assertEquals(1,CatalogueJson135.elements(marker).count());assertFalse(f.exists())
 }
 @Test fun rejectedTemporaryReplyIsReleasedButSavedReplyRemains()=withDirectory { d ->
  for(persistent in listOf(false,true)){
   val f=java.io.File(d,"bad$persistent.json").apply{writeText("broken")};var failure=0;var errors=0
   val marker=(if(persistent)"@catalogue145:" else "@catalogue135:")+f.absolutePath
   StalkerCatalogueGuardTransport(Transport{_,ok,_->ok(marker)},{true},{failure++}).get("url",{fail()},{errors++})
   assertEquals(1,failure);assertEquals(1,errors);assertEquals(persistent,f.exists())
  }
 }
 @Test fun cancelledReplyReleasesOnlyTemporaryFile()=withDirectory { d ->
  var valid=true;var callback:((String)->Unit)?=null
  val t=Transport{_,ok,_->callback=ok};val f=java.io.File(d,"t").apply{writeText(good)}
  StalkerCatalogueGuardTransport(t,{valid},{fail()}).get("url",{fail()},{fail()});valid=false
  callback!!("@catalogue135:"+f.absolutePath);assertFalse(f.exists())
 }
 private fun page(p:Int,total:Int=3)="""{"js":{"total_items":$total,"max_page_items":1,"data":[{"id":"$p","name":"C$p","cmd":"http://fixture/$p"}]}}"""
 @Test fun independentGenreRouteFetchesAllThreePagesWithoutGetAll(){
  val t=Transport{url,ok,_->val p=Regex("[?&]p=(\\d+)").find(url)!!.groupValues[1].toInt();ok(page(p))}
  var deliveries=0;var found=listOf<ChannelRecord>()
  StalkerLiveGroupRepository(t,{it},{ChannelRecord()},{true}).load("https://h/portal.php","7","Group",{true},{deliveries++;found=it},{fail(it)})
  assertEquals(3,t.urls.size);assertEquals(3,found.size);assertEquals(1,deliveries)
  assertTrue(t.urls.all{it.contains("type=itv&genre=7&p=")});assertTrue(t.urls.none{it.contains("get_all_channels")});assertTrue(found.all{it.g=="Group"&&it.categoryId=="7"})
 }
 @Test fun failedMiddlePageDoesNotPublishOrMutatePreviousGroup(){
  val old=arrayListOf(ChannelRecord().apply{id="old"});var failures=0
  val t=Transport{url,ok,err->if(url.contains("p=1&"))ok(page(1)) else err("offline")}
  StalkerLiveGroupRepository(t,{it},{ChannelRecord()},{true}).load("https://h/portal.php","7","G",{true},{old.clear();old.addAll(it)},{failures++})
  assertEquals(1,failures);assertEquals("old",old.single().id)
 }
 @Test fun declaredTotalMismatchNeverPublishesCompleteGroup(){var failures=0;val t=Transport{_,ok,_->ok(page(1,0))};StalkerLiveGroupRepository(t,{it},{ChannelRecord()},{true}).load("h/portal.php","7","G",{true},{fail()},{failures++});assertEquals(1,failures)}
 @Test fun metadataChangeMidFlightFailsCandidate(){var failures=0;val t=Transport{u,ok,_->ok(page(1,if(u.contains("p=1&"))3 else 2))};StalkerLiveGroupRepository(t,{it},{ChannelRecord()},{true}).load("h/portal.php","7","G",{true},{fail()},{failures++});assertEquals(1,failures)}
 @Test fun emptyCommandUsesLastValidAlternateAndPrimaryWins(){
  val j=org.json.JSONObject("""{"cmd":"","cmds":[{"url":"first"},{"url":"last"}]}""")
  assertEquals("last",StalkerLiveCommand.read(j));j.put("cmd","primary");assertEquals("primary",StalkerLiveCommand.read(j));j.put("cmd",org.json.JSONObject.NULL);assertEquals("last",StalkerLiveCommand.read(j))
 }
 @Test fun fullSnapshotParserAlsoUsesAlternateCommand(){val t=Transport{_,ok,_->ok("""{"js":{"data":[{"id":"7","cmd":"","cmds":[{"url":"http://fixture/alternate"}]}]}}""")};var cmd="";StalkerLiveRepository(t,{CatalogueJson135.elements(it)},{ChannelRecord()}).load("h/portal.php",{emptyMap()},{0},{true},{cmd=it.cmd},{});assertEquals("http://fixture/alternate",cmd)}
 @Test fun transportFailureRenewsOnceAndRetriesExactSamePage(){var calls=0;var renews=0;var successes=0;val t=Transport{_,ok,err->calls++;if(calls==1)err("network")else ok(good)};StalkerRenewOnceTransport(t,{true},{done->renews++;done(true);done(true)}).get("page2",{successes++},{fail()});assertEquals(listOf("page2","page2"),t.urls);assertEquals(1,renews);assertEquals(1,successes)}
 @Test fun failedRenewedRequestNeverLoops(){var renews=0;var errors=0;val t=Transport{_,_,err->err("network")};StalkerRenewOnceTransport(t,{true},{done->renews++;done(true)}).get("url",{fail()},{errors++});assertEquals(2,t.urls.size);assertEquals(1,renews);assertEquals(1,errors)}
 @Test fun arbitraryJsonDenialDoesNotTriggerTransportRenewal(){var renews=0;val t=Transport{_,ok,_->ok("""{"js":{"error":"denied"}}""")};StalkerRenewOnceTransport(t,{true},{renews++}).get("url",{},{fail()});assertEquals(0,renews)}
 @Test fun explicitExpiredTokenOnSecondPageRenewsAndRetriesThatPage(){
  var renewed=false;var renews=0;var complete=0;val delivered=ArrayList<Int>()
  val t=Transport{u,ok,_->val n=Regex("[?&]p=(\\d+)").find(u)!!.groupValues[1].toInt();if(n==2&&!renewed)ok("""{"js":{"error":"token expired"}}""") else ok(page(n,2))}
  val retry=StalkerRenewOnceTransport(t,{true},{done->renews++;renewed=true;done(true)})
  StalkerLiveGroupRepository(retry,{it},{ChannelRecord()},{true}).loadProgressively("h/portal.php","7","G",{true},{delivered.addAll(it.map{x->x.id.toInt()})},{verified->assertTrue(verified);complete++},{fail()})
  assertEquals(listOf(1,2),delivered);assertEquals(1,complete);assertEquals(1,renews);assertEquals(3,t.urls.size);assertEquals(t.urls[1],t.urls[2])
 }
 @Test fun repeatedExplicitDenialFailsOnceWithoutPublishing(){
  var renews=0;var errors=0;val t=Transport{_,ok,_->ok("""{"js":{"error":"invalid_token"}}""")}
  StalkerRenewOnceTransport(t,{true},{done->renews++;done(true);done(true)}).get("p=2",{fail()},{errors++})
  assertEquals(2,t.urls.size);assertEquals(1,renews);assertEquals(1,errors)
 }
 @Test fun expiredTokenCannotRetryAfterGroupRevoked(){
  var valid=true;var callback:((Boolean)->Unit)?=null
  val t=Transport{_,ok,_->ok("""{"js":{"error":"token expired"}}""")}
  StalkerRenewOnceTransport(t,{valid},{callback=it}).get("p=2",{fail()},{fail()})
  valid=false;callback!!(true);assertEquals(1,t.urls.size)
 }
 @Test fun revokedSourceCannotRetryAfterRenewal(){var valid=true;var callback:((Boolean)->Unit)?=null;val t=Transport{_,_,err->err("network")};StalkerRenewOnceTransport(t,{valid},{callback=it}).get("url",{fail()},{fail()});valid=false;callback!!(true);assertEquals(1,t.urls.size)}
 @Test fun pageCacheSurvivesNewGroupRepositoryAndSourceIsSeparated()=withDirectory { d ->
  val raw=Transport{_,ok,_->ok(page(1,1))}
  fun load(source:String){val cache=StalkerPageCacheTransport(raw,d,source,6000,{true},now={1000});StalkerLiveGroupRepository(cache,{it},{ChannelRecord()},{true}).load("https://h/portal.php","7","G",{true},{assertEquals(1,it.size)},{fail(it)})}
  load("A");load("A");assertEquals(1,raw.urls.size);load("B");assertEquals(2,raw.urls.size)
 }
}
