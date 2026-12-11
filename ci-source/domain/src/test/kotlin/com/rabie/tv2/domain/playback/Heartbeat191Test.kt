package com.rabie.tv2.domain.playback

import org.junit.Assert.*;
import org.junit.Test;

class Heartbeat191Test {
 private data class Channel(var url:String="url",val type:String="live")
 private class Player:HeartbeatPlayer191 {
  var state=3;var playing=true;var pos=1000L;var buffer=10000L
  var stops=0
  override fun getPlaybackState()=state
  override fun getPlayWhenReady()=playing
  override fun getCurrentPosition()=pos
  override fun getTotalBufferedDuration()=buffer
  override fun stop(){stops++}
 }
 private class Host:HeartbeatPort191<Channel>,HeartbeatScheduler191 {
  var time=100000L;var primary=true;var frozen=false;var recover=false;var stalker=false
  var throwSpeed=false;var throwHud=false
  val events=mutableListOf<String>();val actions=mutableListOf<()->Unit>();val queue=mutableListOf<Triple<String,Runnable,Long>>()
  var ownedPost: ((Runnable, () -> Unit) -> Unit)? = null
  override var player: HeartbeatPlayer191? = Player()
  override var currentCh: Channel = Channel()
  override var linkCacheOriginCh: Channel? = null
  override var linkCacheUrl: java.util.concurrent.ConcurrentHashMap<String,String> = java.util.concurrent.ConcurrentHashMap()
  override var linkCacheTime: java.util.concurrent.ConcurrentHashMap<String,Long> = java.util.concurrent.ConcurrentHashMap()
  override var database: MutableList<Channel> = mutableListOf(Channel())
  override var failoverServerCount: Int = 0
  override var hudPresent: Boolean = false
  override var bufferingStartTime: Long = 0L
  override var stallStage: Int = 0
  override var stallCount: Int = 0
  override var isInit_currentCh: Boolean = true
  override var novaOn9: Boolean = false
  override var smartPosMs: Long = 0L
  override var smartStallTicks: Int = 0
  override var smartStallReloads: Int = 0
  override var smartBandwidthBps: Long = 0L
  override var smartRadar: Boolean = false
  override var smartLowStreak: Int = 0
  override var smartGoodTicks: Int = 0
  override var smartQLevel: Int = 0
  override var dataSaver: Boolean = false
  override var switchQuietUntil: Long = 0L
  override var linkCacheUsed: Boolean = false
  override var linkCacheLastKey: String? = null
  override var errRetryCount: Int = 0
  override var hbTicks: Int = 0
  override var failoverBusy: Boolean = false
  override var refillN9: Int = 0
  override var refillLast9: Long = 0L
  override var smartRadarLastSwitch: Long = 0L
  override var userQ: Int = 0
  override var refreshActive151: Boolean = false
  override var watchdogArmed: Boolean = false
  override var loadedThisSession: Boolean = false
  override var watchdogT: Long = 0L
  override fun wallTime()=time
  override fun getT(channel:Channel)=channel.type
  override fun channelUrl(channel:Channel)=channel.url
  override fun setChannelUrl(channel:Channel,url:String){channel.url=url;events.add("format:$url")}
  override fun streamType(channel:Channel)=channel.type
  override fun primaryLive151()=primary
  override fun pictureFrozen135()=frozen
  override fun recoverLive135():Boolean {events.add("recover");return recover}
  override fun reprepareCurrent(){events.add("retry")}
  override fun applySmartQ(){events.add("quality:$smartQLevel")}
  override fun failoverNext(reason:String){events.add("failover:$reason")}
  override fun swapStreamFmt(url:String)=url+"-swapped"
  override fun playStalkerEpisode(channel:Channel){events.add("episode")}
  override fun playStalkerMovie(channel:Channel,position:Int,force:Boolean){events.add("movie")}
  override fun isStalkerServer()=stalker
  override fun tryReturnToPrimary(){events.add("primary")}
  override fun startMirrorRace(){events.add("mirror")}
  override fun checkPrayer(){events.add("prayer")}
  override fun updateSmartHud(){if(throwHud)throw IllegalStateException();events.add("hud")}
  override fun updateSpeedChip(){if(throwSpeed)throw IllegalStateException();events.add("speed")}
  override fun post(ownerTask:Runnable, action:()->Unit){ val route=ownedPost; if(route!=null) route(ownerTask,action) else actions.add(action) }
  override fun showLoading(value:Boolean){events.add("loading:$value")}
  override fun addDebug(text:String){events.add("debug:$text")}
  override fun error(e:Exception){events.add("error")}
  override fun postHeartbeat(runnable:Runnable,delay:Long){queue.add(Triple("heartbeat",runnable,delay))}
  override fun postMain(runnable:Runnable,delay:Long){queue.add(Triple("main",runnable,delay))}
  fun tick():Runnable=Heartbeat191(this,this).create().also{it.run()}
 }
 @Test fun novaEarlyReturnKeepsSameRunnableAndSkipsCounters(){val h=Host();h.novaOn9=true;val tick=h.tick();assertEquals(0,h.hbTicks);assertEquals("heartbeat",h.queue.single().first);assertSame(tick,h.queue.single().second);assertEquals(1000L,h.queue.single().third)}
 @Test fun pictureRecoveryEarlyReturnUsesHeartbeatQueue(){val h=Host();h.primary=false;h.frozen=true;h.recover=true;h.tick();assertEquals(listOf("recover"),h.events);assertEquals("heartbeat",h.queue.single().first);assertEquals(0,h.hbTicks)}
 @Test fun noPlayerStillRunsPeriodicWork(){val h=Host();h.player=null;h.hbTicks=599;h.tick();assertTrue(h.events.contains("primary"));assertEquals(600,h.hbTicks)}
 @Test fun stalledPositionRecoveryUsesMainQueueAndSameRunnable(){val h=Host();h.primary=false;h.smartPosMs=1000;h.smartStallTicks=3;h.recover=true;val tick=h.tick();assertEquals(0,h.hbTicks);assertEquals("main",h.queue.single().first);assertEquals(2000L,h.queue.single().third);assertSame(tick,h.queue.single().second)}
 @Test fun advancingPositionResetsStallCounters(){val h=Host();h.primary=false;h.smartStallTicks=3;h.smartStallReloads=2;h.tick();assertEquals(0,h.smartStallTicks);assertEquals(0,h.smartStallReloads);assertEquals(1000L,h.smartPosMs)}
 @Test fun healthyRadarRaisesQualityAtFifteenTicksOnlyWhenAllowed(){for(saver in listOf(false,true)){val h=Host();h.smartRadar=true;h.smartQLevel=2;h.smartGoodTicks=14;h.dataSaver=saver;h.tick();assertEquals(if(saver)2 else 1,h.smartQLevel);assertEquals(!saver,h.events.contains("quality:1"))}}
 @Test fun lowBufferUpdatesRadarWithoutEnablingDisabledFailover(){val h=Host();h.smartRadar=true;h.smartLowStreak=8;(h.player as Player).buffer=1000;h.tick();assertEquals(9,h.smartLowStreak);assertTrue(h.actions.isEmpty());assertEquals(1000L,h.smartBandwidthBps)}
 @Test fun bufferingThresholdIsStrict(){for(elapsed in listOf(3500L,3501L)){val h=Host();h.primary=false;(h.player as Player).state=2;h.bufferingStartTime=h.time-elapsed;h.tick();assertEquals(if(elapsed>3500)1 else 0,h.stallStage)}}
 @Test fun cacheRetryPreservesEpisodeRoutingAndInvalidation(){val h=Host();h.primary=false;(h.player as Player).state=2;h.bufferingStartTime=h.time-4000;h.linkCacheUsed=true;h.linkCacheLastKey="k";h.linkCacheUrl["k"]="url";h.linkCacheTime["k"]=1;h.linkCacheOriginCh=Channel("origin","episode");h.tick();h.actions.single()();assertTrue(h.events.contains("episode"));assertFalse(h.linkCacheUsed);assertTrue(h.linkCacheUrl.isEmpty());assertTrue(h.linkCacheTime.isEmpty());assertFalse(h.events.contains("retry"))}
 @Test fun secondBufferStageSwapsFormatAndDefersFailover(){val h=Host();h.primary=false;(h.player as Player).state=2;h.bufferingStartTime=h.time-7000;h.stallStage=1;h.stallCount=1;h.tick();assertEquals("url-swapped",h.currentCh.url);assertEquals(0,h.stallCount);h.actions.single()();assertTrue(h.events.any{it.startsWith("failover:")})}
 @Test fun emptyDatabaseWatchdogMatrix(){for(refresh in listOf(false,true))for(stalker in listOf(false,true))for(loaded in listOf(false,true)){val h=Host();h.player=null;h.database.clear();h.watchdogArmed=true;h.watchdogT=1;h.refreshActive151=refresh;h.stalker=stalker;h.loadedThisSession=loaded;h.tick();val due=!refresh&&!(stalker&&loaded);assertEquals(due,h.events.any{it.startsWith("failover:")});assertEquals(!due,h.watchdogArmed)}}
 @Test fun periodicTasksRetainCadenceAndOrder(){val h=Host();h.player=null;h.hbTicks=3599;h.smartRadar=true;h.hudPresent=true;h.failoverServerCount=2;h.tick();assertEquals(listOf("primary","mirror","prayer","hud"),h.events)}
 @Test fun speedFailureDoesNotSkipRemainingTick(){val h=Host();h.throwSpeed=true;h.tick();assertTrue(h.events.contains("error"));assertEquals(1,h.hbTicks);assertEquals(1000L,h.queue.single().third)}
 @Test fun eachStartGetsDistinctRunnable(){val h=Host();val c=Heartbeat191(h,h);assertNotSame(c.create(),c.create())}
 @Test fun twoScreensDoNotShareSmartState(){val a=SmartPlaybackState191();val b=SmartPlaybackState191();a.smartQLevel=3;a.hbTicks=45;assertEquals(0,b.smartQLevel);assertEquals(0,b.hbTicks);assertEquals(-1,b.userQ);assertTrue(b.smartDynBuffer);assertTrue(b.smartRadar)}
 @Test fun applicationHeartbeatPostPathIsOwnedAndCancelledByStop(){
  val h=Host();h.primary=false;h.smartPosMs=1000;h.smartStallTicks=3
  val pending=mutableListOf<Runnable>()
  val scheduler=object:HeartbeatTaskScheduler191{
   override fun postHeartbeat(task:Runnable,delayMillis:Long){pending.add(task)}
   override fun postMain(task:Runnable,delayMillis:Long){pending.add(task)}
   override fun removeHeartbeat(task:Runnable){pending.removeAll{it===task}}
   override fun removeMain(task:Runnable){pending.removeAll{it===task}}
  }
  val owner=HeartbeatTaskOwner191(scheduler)
  val coordinator=Heartbeat191(h,h)
  h.ownedPost={tick,action->owner.postOwned(tick,action)}
  owner.start{coordinator.create()}
  val tick=pending.removeAt(0);tick.run()
  assertEquals(1,pending.size)
  val recovery=pending.removeAt(0)
  owner.stop();recovery.run()
  assertFalse(h.events.contains("retry"))
 }

}
