package com.rabie.tv2.domain.playback

import org.junit.Assert.*;
import org.junit.Test;

class FreezeGuard191Test {
 private class Player {var playing=true;var state=3;var pos=1000L;var buffered=5000L;var width=100}
 private class Host:FreezeGuardPort191<Player> {
  override var player:Player?=Player();override var novaOn9=false;override var isInit_currentCh=true
  override var switchQuietUntil=0L;override var noRelinkUntil9=0L;override var videoFrameAt135=1L
  override var freezePos9=-1L;override var freezeBad9=0;override var freezeFull9=0L
  var now=100000L;var primary=false;var live=true;var binds=0;var retries=0;var plays=0;var seeks=mutableListOf<Long>()
  override fun wallTime()=now
  override fun elapsedRealtime()=now
  override fun primaryLive151()=primary
  override fun currentIsLive()=live
  override fun isPlaying(player:Player)=player.playing
  override fun playbackState(player:Player)=player.state
  override fun position(player:Player)=player.pos
  override fun bufferedPosition(player:Player)=player.buffered
  override fun videoWidth(player:Player)=player.width
  override fun seekTo(player:Player,value:Long){seeks.add(value)}
  override fun setPlayWhenReady(player:Player,value:Boolean){player.playing=value}
  override fun play(player:Player){plays++}
  override fun rebindN(reason:String):Boolean{binds++;return true}
  override fun reprepareCurrent(){retries++}
  override fun error(e:Exception){}
 }
 @Test fun primaryAndNovaBypassGenericFreezeGuard(){for(primary in listOf(false,true))for(nova in listOf(false,true)){if(!primary&&!nova)continue;val h=Host();h.primary=primary;h.novaOn9=nova;FreezeGuard191(h).check();assertEquals(-1L,h.freezePos9);assertEquals(0,h.binds)}}
 @Test fun quietWindowsResetTracking(){for(relink in listOf(false,true)){val h=Host();h.freezeBad9=4;h.freezePos9=4;if(relink)h.noRelinkUntil9=h.now+1 else h.switchQuietUntil=h.now+1;FreezeGuard191(h).check();assertEquals(0,h.freezeBad9);assertEquals(-1L,h.freezePos9)}}
 @Test fun notPlayingAndNonReadyResetTracking(){for(state in listOf(2,3,4))for(playing in listOf(false,true)){if(state==3&&playing)continue;val h=Host();h.player!!.state=state;h.player!!.playing=playing;h.freezeBad9=3;FreezeGuard191(h).check();assertEquals(0,h.freezeBad9);assertEquals(-1L,h.freezePos9)}}
 @Test fun firstSampleAnd250msProgressAreNotFreezes(){val h=Host();val g=FreezeGuard191(h);g.check();assertEquals(1000L,h.freezePos9);h.player!!.pos=1250;h.freezeBad9=1;g.check();assertEquals(1250L,h.freezePos9);assertEquals(0,h.freezeBad9);assertEquals(0,h.binds)}
 @Test fun firstFreezeRebindsSecondJumpsToBufferedLiveEdge(){val h=Host();h.freezePos9=1000;val g=FreezeGuard191(h);g.check();assertEquals(1,h.binds);g.check();assertEquals(listOf(3800L),h.seeks);assertEquals(1,h.plays);assertEquals(0,h.retries);assertEquals(h.now,h.freezeFull9)}
 @Test fun vodFreezeRepreparesInsteadOfLiveSeek(){val h=Host();h.live=false;h.freezePos9=1000;h.freezeBad9=1;FreezeGuard191(h).check();assertEquals(1,h.retries);assertTrue(h.seeks.isEmpty())}
 @Test fun fullRecoveryThrottleIsStrictlyThirtySeconds(){for(delta in listOf(30000L,30001L)){val h=Host();h.freezeFull9=h.now-delta;h.freezePos9=1000;h.freezeBad9=1;FreezeGuard191(h).check();assertEquals(if(delta>30000)1 else 0,h.plays)}}
 @Test fun pictureFreezeThresholdAndGuards(){for(age in listOf(8000L,8001L))for(playing in listOf(false,true))for(width in listOf(0,100)){val h=Host();h.videoFrameAt135=h.now-age;h.player!!.playing=playing;h.player!!.width=width;assertEquals(age>8000&&playing&&width>0,FreezeGuard191(h).pictureFrozen())}}
 @Test fun missingPlayerHasNoFreeze(){val h=Host();h.player=null;val g=FreezeGuard191(h);g.check();assertFalse(g.pictureFrozen());assertEquals(0,h.binds)}
 @Test fun qualityWidthsKeepOriginalMapping(){assertEquals(listOf(1920,1280,854,640),(0..3).map{SmartQuality191.maxWidth(it)})}
 @Test fun invalidQualityStillThrowsToCallerCatch(){try{SmartQuality191.maxWidth(4);fail()}catch(e:ArrayIndexOutOfBoundsException){}}
 @Test fun qualityNameAndTierExamples(){assertEquals("bein sports",SmartQuality191.qNormName("BeIN Sports FHD | backup"));assertEquals(2,SmartQuality191.qTier("channel 1080"));assertEquals(1,SmartQuality191.qTier("channel HD"));assertEquals(0,SmartQuality191.qTier("channel SD"))}
}
