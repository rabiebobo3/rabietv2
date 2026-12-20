package com.rabie.tv2

import com.rabie.tv2.data.sources.*;
import com.rabie.tv2.domain.model.ChannelRecord;
import com.rabie.tv2.domain.sources.*;
import java.nio.file.Files;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.features.login.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.data.sources.stalker.*
import com.rabie.tv2.data.repositories.*

class Evidence185RegressionTest {
 private class Transport(val reply: (String) -> String?) : TextRequestTransport {
  val urls=ArrayList<String>()
  override fun get(url:String,onSuccess:(String)->Unit,onError:(String?)->Unit) {urls.add(url);val r=reply(url);if(r==null)onError("fixture") else onSuccess(r)}
 }
 private fun response(page:Int)= """{"js":{"total_items":3,"max_page_items":1,"data":[{"id":"$page"}]}}"""
 @Test fun orderedPagesFetchAllMetadataPagesBeforeDelivery() {
  val t=Transport { response(Regex("[?&]p=(\\d+)").find(it)!!.groupValues[1].toInt()) };var calls=0
  StalkerOrderedPagesTransport(t).get("https://h/portal.php?action=get_ordered_list&p=1&x=1",{calls++;assertEquals(3,JSONObject(it).getJSONObject("js").getJSONArray("data").length())},{fail(it)})
  assertEquals(1,calls);assertEquals(3,t.urls.size);assertTrue(t.urls[2].contains("p=3&x=1"))
 }
 @Test fun failedSecondPageNeverPublishesPartialCandidate(){val t=Transport{if(it.contains("p=1"))response(1) else null};var ok=0;var err=0;StalkerOrderedPagesTransport(t).get("h?action=get_ordered_list&p=1",{ok++},{err++});assertEquals(0,ok);assertEquals(1,err)}
 @Test fun noMetadataDoesNotGuessPages(){val t=Transport{"""{"js":{"data":[{"id":1}]}}"""};StalkerOrderedPagesTransport(t).get("h?action=get_ordered_list&p=1",{},{fail(it)});assertEquals(1,t.urls.size)}
 @Test fun errorFalseZeroNullAreNotDenials(){for(v in listOf("false","0","null","\"0\"","\"false\"")){val body="{\"js\":{\"error\":$v,\"data\":[]}}";assertTrue(body,StalkerCatalogueGuardTransport.usable(body));assertFalse(StalkerResponseStatus.hasError(JSONObject(body).getJSONObject("js")))}}
 @Test fun positiveErrorNeverAccepted(){for(v in listOf("true","1","\"denied\"")){assertFalse(StalkerCatalogueGuardTransport.usable("{\"js\":{\"error\":$v,\"data\":[]}}"))}}
 @Test fun vodSeriesCandidatesKeepVodAndSeasonIdentity(){val c=StalkerRequestCandidates{it};assertTrue(c.seriesTree("https://h/portal.php","5","vod").single().contains("type=vod"));val u=c.episodes("https://h/portal.php","5","2","vod").single();assertTrue(u.contains("type=vod"));assertTrue(u.contains("season_id=2"));assertFalse(u.contains("type=series"))}
 @Test fun isSeriesMovieMapsToFolderWithExplicitVodKind(){val t=Transport{"""{"js":{"data":[{"id":"5","name":"legacy","is_series":1}]}}"""};var record:ChannelRecord?=null;StalkerPageRepository(t,{ChannelRecord()}).load("h","g","G",1,StalkerPageRepository.Kind.MOVIE,{0},{true},{false},{record=it},{},{ });assertEquals("1",record!!.isF);assertEquals("vod",record!!.portalType);assertEquals("5",record!!.movieId)}
 @Test fun missingPrimarySeriesArrayMatchesActual191PerItemRecovery() {
  val rows=JSONArray("""[{"id":"2","is_season":1,"name":"season 2"}]""")
  val frozen=LegacyStalkerSeriesProcessor();var beforeDone=0
  val expected=frozen.processStalkerSeriesItems(rows,"42","p","g","c","t",Runnable {beforeDone++})
  var folders=0;var fetched=0;var done=0
  val actual=StalkerSeriesProcessor<ChannelRecord>({_,_,_,_,_->folders++;ChannelRecord()},
   {_,_->0},{_,_,_->false},{_,complete->fetched++;complete()}).process(rows){done++}
  assertEquals(expected,actual);assertEquals(0,actual)
  assertEquals(frozen.database.size,folders);assertEquals(0,folders)
  assertEquals(frozen.requested.size,fetched);assertEquals(0,fetched)
  assertEquals(beforeDone,done);assertEquals(1,done)
 }
 @Test fun flatVodEpisodesMapInsteadOfSearchingNestedSeason(){val t=Transport{"""{"js":{"data":[{"id":"e1","name":"episode","cmd":"http://media/e1"}]}}"""};val found=ArrayList<ChannelRecord>();var done=0;StalkerEpisodesRepository(t,{ChannelRecord()}).load(listOf("h?action=get_ordered_list&type=vod&season_id=s2&p=1"),0,"m1","s2","folder","G","",{false},{true},{found.add(it)},{found.isNotEmpty()},{done++});assertEquals(1,found.size);assertEquals("s2",found[0].seasonId);assertEquals("http://media/e1",found[0].cmd);assertEquals(1,done)}
 @Test fun stalePageNetworkFailureReturnsLastGoodWithoutRewritingTimestamp(){val d=Files.createTempDirectory("185-pages").toFile();try{var now=1000L;val good="""{"js":{"data":[{"id":"old"}]}}""";val success=Transport{good};val url="h?action=get_ordered_list&p=1";StalkerPageCacheTransport(success,d,"s",100,{true},now={now}).get(url,{},{});val bytes=d.listFiles()!!.single().readBytes();now=2000;var result="";StalkerPageCacheTransport(Transport{null},d,"s",100,{true},now={now}).get(url,{result=it},{fail(it)});assertEquals(good,result);assertArrayEquals(bytes,d.listFiles()!!.single().readBytes())}finally{d.deleteRecursively()}}
 @Test fun malformedResponseIsFailureNotSuccessfulCatalogue(){val d=Files.createTempDirectory("185-bad").toFile();try{var ok=0;var bad=0;StalkerPageCacheTransport(Transport{"bad"},d,"s",100,{true}).get("h?action=get_ordered_list",{ok++},{bad++});assertEquals(0,ok);assertEquals(1,bad)}finally{d.deleteRecursively()}}
}
