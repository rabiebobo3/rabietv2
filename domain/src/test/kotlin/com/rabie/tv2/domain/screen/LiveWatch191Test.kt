package com.rabie.tv2.domain.screen

import org.junit.Assert.*;
import org.junit.Test;

class LiveWatch191Test {
 private class Gate:RecoveryGate191 {
  override var key="a";override var since=-1L;override var sent=false
  override fun reset(){key="";since=-1;sent=false}
  override fun select(value:String){if(key!=value){reset();key=value}}
  override fun recovered(){since=-1;sent=false}
  override fun waiting()=since>=0&&!sent
  override fun due(now:Long)=since>=0&&now-since>=6000&&!sent
  override fun dispatch(){sent=true}
  override fun fail(value:String,now:Long,started:Long){select(value);if(since<0)since=started.coerceAtMost(now)}
 }
 private class P:RecoveryPlayer191 {
  override var currentPosition=500L;override var playWhenReady=true;override var error:Any?=null
  override var videoWidth=0;override var playbackState=3
 }
 private class Host:LiveWatchPort191 {
  override val liveGate151=Gate();override var player:RecoveryPlayer191?=P()
  override var liveForeground151=true;override var liveSelectedAt151=0L;override var liveLastPos151=0L
  override var liveProgressAt151=0L;override var liveRetry151=false;override var liveUserPaused151=false
  override var videoFrameAt135=0L;override var backupRequestGeneration136=0;override var backupBusy116=false
  override var novaOn9=false;var now=10000L;var primary=true;var key="a";var rescue=true;var crash=false
  val events=mutableListOf<String>();val jobs=mutableListOf<()->Unit>()
  lateinit var watch:LiveWatch191
  override fun elapsedRealtime()=now
  override fun primaryLive151():Boolean {if(crash)throw IllegalStateException();return primary}
  override fun liveKey136()=key
  override fun showLoading(value:Boolean){events.add("loading:$value")}
  override fun signalLive151(started:Long){watch.signal(started)}
  override fun tryBackupForCurrent():Boolean {events.add("backup");return rescue}
  override fun reprepareCurrent(){events.add("retry")}
  override fun addDebug(text:String){events.add("debug:$text")}
  override fun noRescue(){events.add("no-rescue")}
  override fun postWatch(delay:Long){events.add("post:$delay")}
  override fun postRetry(action:()->Unit){events.add("post-retry");jobs.add(action)}
  fun attach():LiveWatch191 {watch=LiveWatch191(this);return watch}
 }
 @Test fun backgroundTickDoesNothing() {val h=Host();h.liveForeground151=false;h.attach().tick();assertTrue(h.events.isEmpty())}
 @Test fun nonPrimaryResetsOnlyLegacyFieldsAndSchedules() {
  val h=Host();h.primary=false;h.liveRetry151=true;h.liveLastPos151=9;h.liveGate151.fail("a",0,0)
  h.attach().tick();assertEquals("",h.liveGate151.key);assertFalse(h.liveRetry151);assertEquals(-1L,h.liveLastPos151);assertEquals(listOf("post:250"),h.events)
 }
 @Test fun newChannelResetsSelectionWithoutRescue() {
  val h=Host();h.key="b";h.player=null;h.liveUserPaused151=true;h.liveRetry151=true;h.attach().tick()
  assertEquals("b",h.liveGate151.key);assertEquals(10000L,h.liveSelectedAt151);assertEquals(-1L,h.liveLastPos151);assertFalse(h.liveRetry151);assertFalse(h.liveUserPaused151)
 }
 @Test fun pauseClearsWaitingWithoutBackup() {
  for(user in listOf(false,true)) {val h=Host();h.liveUserPaused151=user;(h.player as P).playWhenReady=false;h.liveGate151.fail("a",0,0);h.attach().tick()
   assertEquals(-1L,h.liveGate151.since);assertEquals(listOf("loading:false","post:250"),h.events)
  }
 }
 @Test fun healthyRecoveryInvalidatesOutstandingRescueOnlyWhenSent() {
  for(sent in listOf(false,true)) {val h=Host();h.liveGate151.fail("a",0,0);h.liveGate151.sent=sent;h.backupBusy116=true;h.liveRetry151=true;h.attach().tick()
   assertEquals(if(sent)1 else 0,h.backupRequestGeneration136);assertEquals(!sent,h.backupBusy116);assertFalse(h.liveRetry151);assertEquals(-1L,h.liveGate151.since)
  }
 }
 @Test fun stalledPrimaryDispatchesOnceAtDeadline() {
  val h=Host();(h.player as P).currentPosition=0;h.liveGate151.fail("a",0,0);h.attach().tick()
  assertEquals(1,h.events.count{it=="backup"});assertTrue(h.liveGate151.sent);h.events.clear();h.watch.tick();assertFalse(h.events.contains("backup"))
 }
 @Test fun failedRescueRepreparesAndResetsDeadline() {
  val h=Host();h.rescue=false;(h.player as P).currentPosition=0;h.liveGate151.fail("a",0,0);h.attach().tick()
  assertTrue(h.events.containsAll(listOf("backup","no-rescue","retry","post:250")));assertEquals(-1L,h.liveGate151.since);assertEquals(h.now,h.liveSelectedAt151)
 }
 @Test fun videoNeedsNewRecentFrameNotJustReady() {
  for(frame in listOf(0L,8999L,9001L,10000L)) {val h=Host();(h.player as P).videoWidth=100;h.videoFrameAt135=frame;h.liveGate151.fail("a",0,0);h.attach().tick()
   assertEquals(frame>9000, h.liveGate151.since<0)
  }
 }
 @Test fun exceptionKeepsLegacyRescheduling() {val h=Host();h.crash=true;h.attach().tick();assertEquals(listOf("debug:Live151: IllegalStateException","post:250"),h.events)}
 @Test fun signalGuardMatrixAndDelayedRetryValidation() {
  for(foreground in listOf(false,true)) for(primary in listOf(false,true)) for(paused in listOf(false,true)) for(nova in listOf(false,true)) {
   val h=Host();h.liveForeground151=foreground;h.primary=primary;h.liveUserPaused151=paused;h.novaOn9=nova;h.attach().signal(9000)
   if(!foreground||!primary||paused) assertTrue(h.events.isEmpty()) else {
    assertEquals(9000L,h.liveGate151.since);assertEquals(!nova,h.liveRetry151)
    if(!nova) {h.key="other";h.jobs.single()();assertFalse(h.events.contains("retry"))}
   }
  }
 }
 @Test fun signalUsesSingleRetryAndPreservesDeadline() {
  val h=Host();h.attach().signal(8000);h.now=11000;h.watch.signal(10000);assertEquals(8000L,h.liveGate151.since);assertEquals(1,h.jobs.size)
  h.jobs.single()();assertEquals("retry",h.events.last())
 }
}
