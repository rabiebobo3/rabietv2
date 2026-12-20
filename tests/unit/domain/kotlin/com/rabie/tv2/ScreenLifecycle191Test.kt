package com.rabie.tv2

import com.rabie.tv2.domain.screen.*;
import java.lang.reflect.Proxy;
import org.junit.Assert.*;
import org.junit.Test;
class ScreenLifecycle191Test {
 private class Rig(val mask:Int, val failAt:Int=-1) {
  val events=arrayListOf<String>();val scheduled=arrayListOf<()->Unit>();var count=0
  val state=hashMapOf<String,Any?>("getForeground" to true,"getLiveRetry" to true,"getWasPlaying" to (mask and 1 != 0),"getCasting" to (mask and 2 != 0),"getCastProxyActive" to (mask and 4 != 0),"getChannelReady" to (mask and 8 != 0),"getCastReady" to true,"getCastListenerReady" to true)
  private fun event(s:String) { events.add(s);if(count++==failAt)throw IllegalStateException("injected") }
  private fun player(id:String):LifecyclePlayer191=Proxy.newProxyInstance(LifecyclePlayer191::class.java.classLoader,arrayOf(LifecyclePlayer191::class.java)){_,m,_->
   event(id+"."+m.name)
   when(m.name){"isPlaying"->mask and 16 !=0;"playbackState"->if(mask and 32 !=0)2 else 3;else->null}
  } as LifecyclePlayer191
  init{state["getPlayer"]=if(mask and 64 !=0)null else player("player");state["getPendingPlayer"]=if(mask and 128 !=0)null else player("pending")}
  val host:ScreenLifecyclePort191=Proxy.newProxyInstance(ScreenLifecyclePort191::class.java.classLoader,arrayOf(ScreenLifecyclePort191::class.java)){_,m,args->
   val name=m.name
   if(name=="error") {event("error:"+(args!![0] as Exception).javaClass.simpleName);null}
   else {
    val suffix=if(name.startsWith("set"))":"+args!![0] else if(name=="postDelayed")":"+args!![0]else ""
    event(name+suffix)
    when {
     name.startsWith("get")->state[name]
     name.startsWith("set")-> {state["get"+name.substring(3)]=args!![0];null}
     name=="postDelayed"->{@Suppress("UNCHECKED_CAST") scheduled.add(args!![1] as ()->Unit);null}
     else->null
    }
   }
  } as ScreenLifecyclePort191
  fun superCall(){event("super")}
  fun result(f:()->Unit):String=try{f();"ok"}catch(e:Throwable){e.javaClass.name}
 }
 private fun callNew(n:String,r:Rig){val x=ScreenLifecycle191(r.host);when(n){"pause"->x.pause{r.superCall()};"stop"->x.stop{r.superCall()};"start"->x.start{r.superCall()};"resume"->x.resume{r.superCall()};"destroy"->x.destroy{r.superCall()};else->x.userLeaveHint{r.superCall()}}}
 private fun callOld(n:String,r:Rig){val x=LegacyLifecycleWithPlaybackHooks191(r.host);when(n){"pause"->x.pause{r.superCall()};"stop"->x.stop{r.superCall()};"start"->x.start{r.superCall()};"resume"->x.resume{r.superCall()};"destroy"->x.destroy{r.superCall()};else->x.userLeaveHint{r.superCall()}}}
 @Test fun lifecycleMatchesLegacySequenceWithExplicitPlaybackHooksAcrossAllFlags(){
  for(mask in 0..255)for(n in listOf("pause","stop","start","resume","destroy","hint")){
   val a=Rig(mask);val b=Rig(mask);assertEquals(a.result{callOld(n,a)},b.result{callNew(n,b)});assertEquals("$mask:$n",a.events,b.events);assertEquals(a.state.keys,b.state.keys)
   for(k in a.state.keys)if(!k.contains("Player"))assertEquals(k,a.state[k],b.state[k])else assertEquals(k,a.state[k]==null,b.state[k]==null)
   assertEquals(a.scheduled.size,b.scheduled.size);a.scheduled.forEach{it()};b.scheduled.forEach{it()};assertEquals(a.events,b.events)
  }
 }
 @Test fun legacyOperationsAndPlaybackHooksPreserveExpectedFailureBoundaries(){
  for(mask in listOf(0,1,8,17,33,255))for(n in listOf("pause","stop","start","resume","destroy","hint")){
   val baseline=Rig(mask);callOld(n,baseline)
   for(index in baseline.events.indices){val a=Rig(mask,index);val b=Rig(mask,index);assertEquals("$n:$index",a.result{callOld(n,a)},b.result{callNew(n,b)});assertEquals("$n:$index",a.events,b.events)}
  }
 }
 @Test fun delayedResumeReadsCurrentChannelAtExecutionAndKeeps600ms(){
  val r=Rig(1);ScreenLifecycle191(r.host).start{r.superCall()};assertTrue(r.events.contains("postDelayed:600"));assertFalse(r.events.contains("reprepare"));r.state["getChannelReady"]=true;r.scheduled.single()();assertTrue(r.events.contains("reprepare"))
 }
 @Test fun stopAndDestroyDoNotCollapseDuplicateStopsOrReleaseOnFailure(){
  val r=Rig(16);ScreenLifecycle191(r.host).stop{r.superCall()};assertEquals(2,r.events.count{it=="player.stop"});assertTrue(r.events.indexOf("player.clearMediaItems")<r.events.indexOf("releaseLocks"))
  val d=Rig(0);ScreenLifecycle191(d.host).destroy{d.superCall()};assertTrue(d.events.indexOf("advanceCatalogueGeneration")<d.events.indexOf("super"));assertTrue(d.events.indexOf("player.release")<d.events.indexOf("pending.release"));assertNull(d.state["getPlayer"]);assertNull(d.state["getPendingPlayer"])
 }
}

// Legacy sequence extended with the three intentional playback-generation hooks.
private class LegacyLifecycleWithPlaybackHooks191(private val host: ScreenLifecyclePort191) {
fun pause(superCall: () -> Unit) {  host.foreground=false;host.removeLiveWatch();host.resetLiveGate();host.liveRetry=false;superCall(); host.savePlayback(); host.playbackPaused(); try { if (host.player != null) host.player!!.pause(); } catch (e: Exception) { host.error(e) }  }
fun stop(superCall: () -> Unit) {  superCall();
try { host.wasPlaying = (host.player != null && (host.player!!.isPlaying() || host.player!!.playbackState() == 2)); if (host.wasPlaying && host.player != null) { host.player!!.stop(); host.player!!.clearMediaItems() } } catch (eOS9: Exception) { host.error(eOS9) }
// Order is persisted on explicit moves, never from a transient onStop adapter.
host.releaseLocks(); host.savePlayback(); host.playbackStopped(); try { if (host.player != null) { host.player!!.stop(); } } catch (e: Exception) { host.error(e) }  }
fun start(superCall: () -> Unit) {  superCall(); try { if (host.wasPlaying && !host.casting && !host.castProxyActive) { host.wasPlaying = false; host.postDelayed(600) { try { if (host.channelReady) host.reprepare() } catch (eRS9: Exception) { host.error(eRS9) } } } } catch (eST9: Exception) { host.error(eST9) }  }
fun resume(superCall: () -> Unit) {  superCall(); host.hideSystemUi();host.foreground=true;host.playbackForeground();host.removeLiveWatch();host.postLiveWatch();  }
fun destroy(superCall: () -> Unit) { 
host.cancelUltimate()
host.invalidateActivation()
try { host.unregisterNetwork() } catch (e: Exception) { host.error(e) }
host.clearNetworkReference();
 host.traceDestroy();host.advanceCatalogueGeneration(); superCall();host.freezeStop();host.stopGuard();try { host.cancelPendingStart() } catch (eND9: Exception) { host.error(eND9) }
host.releaseLocks(); host.savePlayback(); host.stopHeartbeat(); host.stopFloating(); host.cancelSources(); host.stopCatalogueQueue(); host.stopPortalQueue(); host.stopPageQueue(); host.clearMainCallbacks(); host.clearHeartbeatCallbacks(); try { if (host.player != null) { host.player!!.stop(); host.player!!.release(); host.player = null; } } catch (e: Exception) { host.error(e) }; try { if (host.pendingPlayer != null) { host.pendingPlayer!!.stop(); host.pendingPlayer!!.release(); host.pendingPlayer = null } } catch (ePD12: Exception) { host.error(ePD12) }; try { host.destroyImages(); } catch (e: Exception) { host.error(e) }; if (host.castReady && host.castListenerReady) { try { host.removeCastListener(); } catch (e: Exception) { host.error(e) } }  }
fun userLeaveHint(superCall: () -> Unit) { superCall(); host.pipHint() }
}
