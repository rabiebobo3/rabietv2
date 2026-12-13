package com.rabie.tv2.domain.screen

import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.domain.search.*
class ScreenInput191Test {
 private class Extras(val values: MutableMap<String,String> = mutableMapOf()): InputExtras191 {
  val removed = mutableListOf<String>()
  override fun getStringExtra(key: String) = values[key]
  override fun removeExtra(key: String) { removed.add(key); values.remove(key) }
 }
 private class Host: ScreenInputPort191, ScreenResultPort191 {
  val extras=Extras(); val events=mutableListOf<String>(); val jobs=mutableListOf<Pair<Long,()->Unit>>()
  override var pendingHomeMode=""; override var pendingHomeAction=""; override var voiceAutoPlay=false
  override var currentMode="live"; override var isInit_edtSearchMain=true
  var ready=false
  override fun getIntent()=extras
  override fun databaseReady()=ready
  override fun setSearch(text:String) { events.add("search:$text") }
  override fun setMode(mode:String) { events.add("mode:$mode") }
  override fun refreshFromHome151(network:Boolean) { events.add("refresh:$network") }
  override fun showSettingsMenu() { events.add("settings") }
  override fun showCloudServersDialog() { events.add("cloud") }
  override fun postDelayed(delay:Long,action:()->Unit) { jobs.add(delay to action) }
  override fun traceNavigation158(event:String) { events.add(event) }
  override fun error(e:Exception) { events.add("error") }
  override fun normAr(text:String)=text
  override fun heard(text:String) { events.add("heard:$text") }
  override fun startVoiceSearch() { events.add("voice") }
  override fun permissionDenied() { events.add("denied") }
 }
 @Test fun initialRefreshMatrix() {
  for(action in listOf("refresh_cache151","refresh_network151","refresh")) {
   val h=Host();h.extras.values.putAll(mapOf("home_mode" to " movie ","home_action" to action))
   ScreenInputRouter191(h).initial();assertEquals("movie",h.pendingHomeMode);assertEquals(action,h.pendingHomeAction)
   assertEquals(listOf("home_mode","home_action"),h.extras.removed);assertTrue(h.events.isEmpty());assertEquals(400L,h.jobs.single().first)
   h.jobs.single().second();assertEquals(listOf("refresh:${action!="refresh_cache151"}"),h.events)
  }
 }
 @Test fun initialDialogMatrix() {
  for(action in listOf("settings","servers","cloud","unknown"," ")) {
   val h=Host();h.extras.values["home_action"]=action;ScreenInputRouter191(h).initial()
   if(action in listOf("settings","servers","cloud")) { assertEquals(2300L,h.jobs.single().first);h.jobs.single().second();assertEquals(listOf(if(action=="settings")"settings" else "cloud"),h.events) }
   else assertTrue(h.jobs.isEmpty())
  }
 }
 @Test fun reusedModeMatrix() {
  for(ready in listOf(false,true)) for(mode in listOf("live","movie"," ")) {
   val h=Host();h.ready=ready;val i=Extras(mutableMapOf("home_mode" to mode));ScreenInputRouter191(h).reused(i)
   assertEquals(if(!ready && mode.isNotBlank())mode else "",h.pendingHomeMode)
   assertEquals(listOf("reuse_intent")+if(ready && mode=="movie")listOf("mode:movie") else emptyList<String>(),h.events)
  }
 }
 @Test fun reusedAutoSearchChecksReadinessAtExecution() {
  val h=Host();ScreenInputRouter191(h).reused(Extras(mutableMapOf("auto_search" to "test")))
  assertEquals(1200L,h.jobs.single().first);h.isInit_edtSearchMain=false;h.jobs.single().second();assertEquals(listOf("reuse_intent"),h.events)
  h.isInit_edtSearchMain=true;h.jobs.single().second();assertEquals("search:test",h.events.last())
 }
 @Test fun reusedRefreshIsImmediate() {
  for(action in listOf("refresh_cache151","refresh_network151","refresh")) {
   val h=Host();ScreenInputRouter191(h).reused(Extras(mutableMapOf("home_action" to action)))
   assertEquals(listOf("reuse_intent","refresh:${action!="refresh_cache151"}"),h.events);assertTrue(h.jobs.isEmpty())
  }
 }
 @Test fun voiceFilteringAndFallback() {
  for((spoken,expected) in listOf("شغل قناة الرياضة" to "قناة الرياضة","شغل" to "شغل","ابحث عن فيلم test" to "test")) {
   val h=Host();ScreenInputResults191(h,-1,0).activityResult(9100,-1,object:VoiceResult191{override fun results()=arrayListOf(spoken)})
   assertEquals(listOf("heard:$spoken","search:$expected"),h.events);assertTrue(h.voiceAutoPlay)
  }
 }
 @Test fun voiceIgnoresCancelledMissingAndEmptyResults() {
  for(code in listOf(9100,3)) for(result in listOf(-1,0)) for(text in listOf(""," ")) {
   val h=Host();ScreenInputResults191(h,-1,0).activityResult(code,result,object:VoiceResult191{override fun results()=arrayListOf(text)})
   assertTrue(h.events.isEmpty());assertFalse(h.voiceAutoPlay)
  }
  val h=Host();ScreenInputResults191(h,-1,0).activityResult(9100,-1,null);assertTrue(h.events.isEmpty())
 }
 @Test fun permissionsMatrix() {
  for(code in listOf(9101,3)) for(grants in listOf(intArrayOf(),intArrayOf(0),intArrayOf(-1))) {
   val h=Host();ScreenInputResults191(h,-1,0).permissionResult(code,grants)
   assertEquals(if(code!=9101)emptyList<String>() else listOf(if(grants.firstOrNull()==0)"voice" else "denied"),h.events)
  }
 }
 @Test fun voiceResultFailureIsCaught() {
  val h=Host();ScreenInputResults191(h,-1,0).activityResult(9100,-1,object:VoiceResult191{override fun results():java.util.ArrayList<String>?=throw IllegalStateException()});assertEquals(listOf("error"),h.events)
 }
}
