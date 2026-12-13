package com.rabie.tv2

import com.rabie.tv2.domain.screen.*;
import java.lang.reflect.Proxy;
import org.junit.Assert.*;
import org.junit.Test;

class ScreenRemote191Test {
 private val keys=RemoteKeys191(0,19,20,23,66,4,21,22,85,82)
 private class Rig {
  val events=arrayListOf<String>();val effects=arrayListOf<String>();val items=mutableListOf(0,1,2);val groups=mutableListOf("A","B","C")
  val state=hashMapOf<String,Any?>("getItemDragPos" to -1,"getGroupDragPos" to -1,"isInit_groupAdapter" to true,"isInit_fullCont" to true,"isInit_currentCh" to true,"isInit_sidePanelFull" to false,"isInit_seekBar" to false,"getFullVisible" to false,"getSideVisible" to false,"getOverlayVisible" to false,"getSeekFocused" to false,"getCurrentCh" to 7,"getRvG" to "groups","getRvI" to "items","getRvFullSide" to "side","getCurrentFocus" to null,"rvOf" to "items","moveListFocus" to false,"getT" to "live")
  val effectNames=setOf("itemMoved","itemsChanged","scrollItems","groupMoved","groupsChanged","scrollGroups","saveCustomOrder","saveGroupOrder","orderConfirmed","hideSidePanelFull","showSidePanelFull","toggleFull","showOverlay","hideOverlay","postFocusPlayPause","postFocusSidePanel","seek","togglePlay","showSettingsMenu")
  val host:ScreenRemotePort191<Int,String,String> = Proxy.newProxyInstance(ScreenRemotePort191::class.java.classLoader,arrayOf(ScreenRemotePort191::class.java)){_,m,args->
   val name=m.name;val call=name+(if(args.isNullOrEmpty())"" else ":"+args.joinToString(","));events.add(call)
   if(name in effectNames || name.startsWith("set"))effects.add(call)
   when {
    name=="getCurrentItems"->items
    name=="getGroups"->groups
    name.startsWith("set")-> {state["get"+name.substring(3)]=args!![0];null}
    state.containsKey(name)->state[name]
    name in effectNames->null
    else->error(name)
   }
  }as ScreenRemotePort191<Int,String,String>
  fun fallback(result:Boolean):Boolean{events.add("fallback");effects.add("fallback");return result}
 }
 @Test fun nonDownDelegatesWithoutReadingCodeOrScreen(){for(result in listOf(false,true)){val r=Rig();assertEquals(result,ScreenRemote191(r.host,keys).dispatch(1,{error("key read")}){r.fallback(result)});assertEquals(listOf("fallback"),r.events)}}
 @Test fun itemEditHasPriorityAndPreservesMutationNotificationSaveOrder(){
  for(key in listOf(19,20,23,66,4,85)){
   val r=Rig();r.state["getItemDragPos"]=1;r.state["getGroupDragPos"]=1
   assertTrue(ScreenRemote191(r.host,keys).dispatch(0,{key}){error("fallback")})
   val expected=when(key){19->listOf("itemMoved:1,0","setItemDragPos:0","scrollItems:0","saveCustomOrder");20->listOf("itemMoved:1,2","setItemDragPos:2","scrollItems:2","saveCustomOrder");23,66->listOf("setItemDragPos:-1","itemsChanged","orderConfirmed");4->listOf("setItemDragPos:-1","itemsChanged");else->emptyList()}
   assertEquals(expected,r.effects);assertFalse(r.events.any{it=="getFullVisible"||it=="isInit_groupAdapter"})
   if(key==19)assertEquals(listOf(1,0,2),r.items);if(key==20)assertEquals(listOf(0,2,1),r.items)
  }
  val r=Rig();r.state["getItemDragPos"]=0;assertTrue(ScreenRemote191(r.host,keys).dispatch(0,{19}){false});assertTrue(r.effects.isEmpty())
 }
 @Test fun groupEditUsesCurrentGroupsAndDoesNotTouchFullscreen(){
  for(key in listOf(19,20,23,66,4,85)){
   val r=Rig();r.state["getGroupDragPos"]=1;assertTrue(ScreenRemote191(r.host,keys).dispatch(0,{key}){error("fallback")});assertFalse(r.events.contains("getFullVisible"))
   when(key){19->{assertEquals(listOf("B","A","C"),r.groups);assertEquals(listOf("groupMoved:1,0","setGroupDragPos:0","scrollGroups:0","saveGroupOrder:[B, A, C]"),r.effects)};20->assertEquals(listOf("A","C","B"),r.groups);23,66->assertEquals(listOf("setGroupDragPos:-1","groupsChanged","orderConfirmed"),r.effects);4->assertEquals(listOf("setGroupDragPos:-1","groupsChanged"),r.effects);else->assertTrue(r.effects.isEmpty())}
  }
 }
 @Test fun fullscreenRoutesMatchIndependentOverlaySideLiveSeekTable(){
  for(side in listOf(false,true))for(overlay in listOf(false,true))for(live in listOf(false,true))for(seekFocus in listOf(false,true))for(key in listOf(4,19,20,23,66,21,22,85,99)){
   val r=Rig();r.state["getFullVisible"]=true;r.state["isInit_sidePanelFull"]=side;r.state["getSideVisible"]=side;r.state["getOverlayVisible"]=overlay;r.state["getT"]=if(live)"live" else "movie";r.state["isInit_seekBar"]=true;r.state["getSeekFocused"]=seekFocus
   val expected:List<String>;val result:Boolean
   if(side){if(key==4){expected=listOf("hideSidePanelFull");result=true}else{expected=listOf("fallback");result=false}}
   else if(!overlay){result=true;expected=when(key){4->listOf("toggleFull:false");19,20->listOf("showSidePanelFull");23,66->listOf("showOverlay",if(live)"postFocusSidePanel:150" else "postFocusPlayPause:150");21->if(live)listOf("showOverlay")else listOf("seek:-10000","showOverlay");22->if(live)listOf("showOverlay")else listOf("seek:10000","showOverlay");85->if(live)listOf("showOverlay")else listOf("togglePlay","showOverlay");else->listOf("showOverlay")}}
   else{when{key==4->{expected=listOf("hideOverlay");result=true};key==19||key==20->{expected=listOf("showSidePanelFull");result=true};!live&&!seekFocus&&(key==21||key==22)->{expected=listOf(if(key==21)"seek:-10000" else "seek:10000","showOverlay");result=true};else->{expected=listOf("showOverlay","fallback");result=false}}}
   assertEquals("$side:$overlay:$live:$seekFocus:$key",result,ScreenRemote191(r.host,keys).dispatch(0,{key}){r.fallback(false)});assertEquals(expected,r.effects)
  }
 }
 @Test fun browseFocusMovesOnlyKnownListsAndOtherwiseFallsBack(){
  for(list in listOf("groups","items","side","other"))for(moved in listOf(false,true)){
   val r=Rig();r.state["getCurrentFocus"]="focus";r.state["rvOf"]=list;r.state["moveListFocus"]=moved
   val handled=ScreenRemote191(r.host,keys).dispatch(0,{20}){r.fallback(false)};assertEquals(list!="other"&&moved,handled);assertEquals(!(list!="other"&&moved),r.effects.contains("fallback"))
  }
 }
 @Test fun menuConsumesOnlyMenuAndFallbackResultIsUnchanged(){for(key in listOf(82,19,4)){for(result in listOf(false,true)){val r=Rig();val value=ScreenRemote191(r.host,keys).keyDown(key){r.fallback(result)};assertEquals(if(key==82)true else result,value);assertEquals(if(key==82)listOf("showSettingsMenu")else listOf("fallback"),r.effects)}}}
}
