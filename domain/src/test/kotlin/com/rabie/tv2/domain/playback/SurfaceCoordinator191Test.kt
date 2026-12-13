package com.rabie.tv2.domain.playback

import org.junit.Assert.*;
import org.junit.Test;

class SurfaceCoordinator191Test {
 private class Player {var pos=1000L;var playing=true;var state=3}
 private class View:SurfaceView191<Player> {
  var bound:Any?=null;var visible=0;var resize=-1;var layouts=0;var invalidates=0;var focused=false;var failSet=false
  override fun getPlayer()=bound
  override fun setPlayer(player:Player?){if(failSet)throw IllegalStateException();bound=player}
  override fun requestLayout(){layouts++}
  override fun invalidate(){invalidates++}
  override fun setResizeMode(mode:Int){resize=mode}
  override fun getVisibility()=visible
  override fun setVisibility(value:Int){visible=value}
  override fun requestFocus():Boolean{focused=true;return true}
 }
 private class Host:SurfacePort191<Player> {
  var time=100000L;var failSwitch=false;var texture=true;var reprepare=0;var clears=0;var binds=0
  val events=mutableListOf<String>();val jobs=mutableListOf<Pair<Long,()->Unit>>()
  override var exoPlayer: Player? = Player()
  override var smallPV: View = View()
  override var fullPV: View = View()
  override var toolsBtn: View? = View()
  override var speedChip: View? = View()
  override var mainUI: View = View()
  override var fullCont: View = View()
  override var sidePanelFull: View = View()
  override var isInit_smallPV: Boolean = true
  override var isInit_fullPV: Boolean = true
  override var isInit_mainUI: Boolean = true
  override var isInit_fullCont: Boolean = true
  override var isInit_sidePanelFull: Boolean = true
  override var stayFull: Boolean = false
  override var savedPosition: Long = 0L
  override var savedIsPlaying: Boolean = false
  override var swapN9: Int = 0
  override var noRelinkUntil9: Long = 0L
  override var switchQuietUntil: Long = 0L
  override var stallCount: Int = 0
  override var stallStage: Int = 0
  override var bufferingStartTime: Long = 0L
  override var smartLowStreak: Int = 0
  override fun wallTime()=time
  override fun switchTargetView(player:Player,from:SurfaceView191<Player>,to:SurfaceView191<Player>){events.add("switch");if(failSwitch)throw IllegalStateException();to.setPlayer(player);from.setPlayer(null)}
  override fun clearSurface(player:Player){clears++}
  override fun bindTexture(player:Player,view:SurfaceView191<Player>):Boolean{binds++;return texture}
  override fun position(player:Player)=player.pos
  override fun isPlaying(player:Player)=player.playing
  override fun playbackState(player:Player)=player.state
  override fun play(player:Player){events.add("play")}
  override fun aspectMode()=2
  override fun applyBoxN(view:SurfaceView191<Player>,mode:Int,ratio:Float){events.add("box:$mode:$ratio")}
  override fun postDelayed(action:()->Unit,delay:Long){jobs.add(delay to action)}
  override fun reprepareCurrent(){reprepare++}
  override fun bridge9(full:Boolean,why:String){events.add("bridge:$full:$why")}
  override fun startFloatingTextTimer(){events.add("floating-start")}
  override fun stopFloatingTextTimer(){events.add("floating-stop")}
  override fun startHeartbeat(){events.add("heartbeat")}
  override fun enterImmersive(){events.add("immersive")}
  override fun restoreListFocus(){events.add("restore-focus")}
  override fun showOverlay(){events.add("overlay")}
  override fun refreshFullSideList(){events.add("side-list")}
  override fun error(e:Exception){events.add("error")}
  fun coordinator()=SurfaceCoordinator191(this)
  fun next():Long{val (delay,job)=jobs.removeAt(0);job();return delay}
 }
 @Test fun detachBothViewsUsesSmallThenFullAndKeepsMissingViewGuard(){
  val h=Host();val p=h.exoPlayer;h.smallPV.bound=p;h.fullPV.bound=p
  h.coordinator().detachBothViews()
  assertNull(h.smallPV.bound);assertNull(h.fullPV.bound)
  val partial=Host();partial.smallPV.bound=p;partial.fullPV.bound=p;partial.isInit_fullPV=false
  partial.coordinator().detachBothViews()
  assertNull(partial.smallPV.bound);assertSame(p,partial.fullPV.bound)
 }
 @Test fun bindSpecificViewHonoursExplicitPlaybackStartDestination(){
  val h=Host();val p=Player();h.stayFull=true;h.fullCont.visible=0
  h.coordinator().bindSpecificView(p,false)
  assertSame(p,h.smallPV.bound);assertNull(h.fullPV.bound)
  val full=Host();val p2=Player();full.stayFull=false;full.fullCont.visible=8
  full.coordinator().bindSpecificView(p2,true)
  assertSame(p2,full.fullPV.bound);assertNull(full.smallPV.bound)
 }
 @Test fun bindCurrentViewUsesFullscreenStateWithoutStartingPlayer(){
  val h=Host();val p=Player();h.stayFull=false;h.fullCont.visible=8
  h.coordinator().bindCurrentView(p)
  assertSame(p,h.smallPV.bound);assertNull(h.fullPV.bound);assertTrue(h.events.isEmpty())
  val full=Host();val p2=Player();full.stayFull=true;full.coordinator().bindCurrentView(p2)
  assertSame(p2,full.fullPV.bound);assertNull(full.smallPV.bound);assertTrue(full.events.isEmpty())
  val visible=Host();val p3=Player();visible.stayFull=false;visible.fullCont.visible=0;visible.coordinator().bindCurrentView(p3)
  assertSame(p3,visible.fullPV.bound);assertNull(visible.smallPV.bound)
 }
 @Test fun absentPlayerAndUnreadyViewsDoNotBind(){for(missing in listOf(0,1,2)){val h=Host();if(missing==0)h.exoPlayer=null;if(missing==1)h.isInit_smallPV=false;if(missing==2)h.isInit_fullPV=false;h.coordinator().moveSurfaceN(true);assertTrue(h.events.isEmpty())}}
 @Test fun bothDirectionsBindDestinationAndDetachSource(){for(full in listOf(false,true)){val h=Host();h.coordinator().moveSurfaceN(full);val to=if(full)h.fullPV else h.smallPV;val from=if(full)h.smallPV else h.fullPV;assertSame(h.exoPlayer,to.bound);assertNull(from.bound);assertEquals(1,to.layouts);assertEquals(1,to.invalidates);assertEquals(listOf("switch","box:2:0.0"),h.events)}}
 @Test fun alreadyBoundOnlyRequestsLayout(){val h=Host();h.fullPV.bound=h.exoPlayer;h.coordinator().moveSurfaceN(true);assertEquals(1,h.fullPV.layouts);assertEquals(0,h.fullPV.invalidates);assertTrue(h.events.isEmpty())}
 @Test fun failedSwitchUsesSetPlayerFallback(){val h=Host();h.failSwitch=true;h.smallPV.bound=h.exoPlayer;h.coordinator().moveSurfaceN(true);assertSame(h.exoPlayer,h.fullPV.bound);assertNull(h.smallPV.bound)}
 @Test fun failedDestinationDoesNotPreventSourceDetach(){val h=Host();h.failSwitch=true;h.fullPV.failSet=true;h.smallPV.bound=h.exoPlayer;h.coordinator().moveSurfaceN(true);assertNull(h.smallPV.bound);assertTrue(h.events.contains("error"))}
 @Test fun moveWhenReadyKeepsFourAttemptsAnd150msCadence(){val h=Host();h.coordinator().moveWhenReadyN(true,0);var count=0;while(h.jobs.isNotEmpty()){assertEquals(150L,h.next());count++};assertEquals(3,count);assertEquals(5,h.fullPV.invalidates)}
 @Test fun rebindSelectsFullFromStayFullOrVisible(){for(stay in listOf(false,true))for(visible in listOf(0,8)){val h=Host();h.stayFull=stay;h.fullPV.visible=visible;assertTrue(h.coordinator().rebindN("why"));assertEquals(1,h.clears);assertEquals(1,h.binds);val full=stay||visible==0;assertEquals(if(full)1 else 0,h.fullPV.layouts)}}
 @Test fun missingTextureReportsFalseWithoutReprepare(){val h=Host();h.texture=false;assertFalse(h.coordinator().rebindN("why"));assertEquals(0,h.reprepare)}
 @Test fun watchRejectsChangedPlayerIdentity(){val h=Host();h.coordinator().swapWatchN("x");h.exoPlayer=Player();assertEquals(400L,h.next());assertTrue(h.jobs.isEmpty());assertEquals(0,h.binds)}
 @Test fun newestWatchInvalidatesOlderWatch(){val h=Host();val c=h.coordinator();c.swapWatchN("old");c.swapWatchN("new");h.next();assertEquals(1,h.jobs.size);h.next();assertEquals(1,h.jobs.size);assertEquals(1600L,h.jobs.single().first)}
 @Test fun advancingWatchDoesNotRebind(){val h=Host();h.coordinator().swapWatchN("x");h.next();h.exoPlayer!!.pos+=120;h.next();assertEquals(0,h.binds);assertTrue(h.jobs.isEmpty())}
 @Test fun stalledWatchRebindsThenRetriesOnlyOutsideQuietWindow(){for(quiet in listOf(false,true)){val h=Host();h.noRelinkUntil9=if(quiet)h.time+1 else 0;h.coordinator().swapWatchN("x");assertEquals(400L,h.next());assertEquals(1600L,h.next());assertEquals(1,h.binds);assertEquals(2500L,h.next());assertEquals(if(quiet)0 else 1,h.reprepare);assertEquals(if(quiet)2 else 1,h.binds)}}
 @Test fun toggleSwapKeepsCooldownsAndCounterResets(){val h=Host();h.stallCount=4;h.stallStage=1;h.bufferingStartTime=9;h.smartLowStreak=8;h.coordinator().toggleSwapN(true);assertEquals(h.time+2600,h.switchQuietUntil);assertEquals(h.time+12000,h.noRelinkUntil9);assertEquals(0,h.stallCount+h.stallStage+h.smartLowStreak);assertEquals(0L,h.bufferingStartTime);assertEquals(listOf("bridge:true:تبديل"),h.events)}
 @Test fun enteringFullscreenKeepsUiAndPlaybackOrder(){val h=Host();h.coordinator().toggleFull(true);assertTrue(h.stayFull);assertEquals(1000L,h.savedPosition);assertTrue(h.savedIsPlaying);assertEquals(8,h.mainUI.visible);assertEquals(0,h.fullCont.visible);assertTrue(h.fullCont.focused);assertEquals(listOf("floating-start","heartbeat","immersive","bridge:true:تبديل","play","overlay","side-list"),h.events)}
 @Test fun leavingFullscreenRestoresUiAndFocus(){val h=Host();h.coordinator().toggleFull(false);assertFalse(h.stayFull);assertEquals(8,h.fullCont.visible);assertEquals(0,h.mainUI.visible);assertEquals(8,h.sidePanelFull.visible);assertEquals(listOf("floating-stop","bridge:false:تبديل","play","restore-focus"),h.events)}
}
