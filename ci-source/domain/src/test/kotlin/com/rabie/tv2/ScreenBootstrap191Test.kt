package com.rabie.tv2

import com.rabie.tv2.domain.screen.*;
import java.lang.reflect.Proxy;
import org.junit.Assert.*;
import org.junit.Test;

class ScreenBootstrap191Test {
 private val expected=listOf("guards","layout","backdrop","network","systemUi","cutout","queues","refreshListener","picker","preferences","cast","views","players","events","search","smallPlayerFocus","sidePanel","floating","remoteFocus","splash","homeIntent","favourites","history","hidden","cacheRestore","keyboard","progress","heartbeat","nameMap","cacheMigration","failover","backPress","background","kidsNotice")
 private fun port(events:MutableList<String>,fail:String?=null)=Proxy.newProxyInstance(ScreenBootstrapPort191::class.java.classLoader,arrayOf(ScreenBootstrapPort191::class.java)){_,m,_->events.add(m.name);if(m.name==fail)throw IllegalStateException("step");null}as ScreenBootstrapPort191
 @Test fun startsInExactOriginalOrderWithoutEagerCalls(){val events=arrayListOf<String>();val x=ScreenBootstrap191(port(events));assertTrue(events.isEmpty());x.create();assertEquals(expected,events)}
 @Test fun uncaughtFailureAtEveryStepAbortsLaterSteps(){for((i,name)in expected.withIndex()){val e=arrayListOf<String>();try{ScreenBootstrap191(port(e,name)).create();fail()}catch(_:IllegalStateException){};assertEquals(expected.take(i+1),e)}}
 @Test fun secondCreateIsNotSilentlyDeduplicated(){val e=arrayListOf<String>();val x=ScreenBootstrap191(port(e));x.create();x.create();assertEquals(expected+expected,e)}
}
