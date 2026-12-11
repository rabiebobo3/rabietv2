package com.rabie.tv2.domain.catalogue

import org.junit.Assert.*;
import org.junit.Test;

class XtreamCompletion191Test {
 @Test fun originalCompletionOrderAndFaultBoundariesRemainIdentical(){
  for(kind in listOf("live","movie","series","unknown",""))for(fault in -1..3)for(error in listOf(false,true)){
   fun run(owner:Boolean):List<String>{
    val events=arrayListOf<String>();var step=0
    fun effect(s:String){events.add(s);if(step++==fault){if(error)throw AssertionError("effect") else throw IllegalStateException("effect")}}
    val live:()->Unit={effect("live")};val mark:(String)->Unit={effect("ready:$it")};val save:()->Unit={effect("save")};val render:(String)->Unit={effect("render:$it")}
    try{if(owner)XtreamCatalogueLoader.complete191(kind,live,mark,save,render)else when(kind){"live"->live();"movie"->{mark("movie");try{save()}catch(_:Exception){};render("movie")};else->{mark("series");try{save()}catch(_:Exception){};render("series")}}}catch(t:Throwable){events.add(t.javaClass.simpleName)}
    return events
   }
   assertEquals("$kind/$fault/$error",run(false),run(true))
  }
 }
}
