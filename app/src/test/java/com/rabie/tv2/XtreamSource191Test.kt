package com.rabie.tv2

import com.rabie.tv2.data.sources.xtream.XtreamApiClient;
import com.rabie.tv2.data.sources.xtream.XtreamSource191;
import com.rabie.tv2.domain.sources.TextRequestTransport;
import com.rabie.tv2.domain.sources.XtreamApiAddress;
import com.rabie.tv2.domain.sources.XtreamSessionState191;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.features.login.*
import com.rabie.tv2.features.main.runtime.*
class XtreamSource191Test {
    @Test fun sourceBindingMatchesOldClientForCacheValidityOfflineMutationAndLateResponses() {
        for(mask in 0..127){
            fun run(owner:Boolean):List<String>{
                val events=arrayListOf<String>();val state=XtreamSessionState191();state.xtreamHost="host";state.xtreamUsername="user";state.xtreamPassword="pass"
                val oldCache=state.xtreamCache;val oldTimes=state.xtreamCacheTime
                var pending:((String)->Unit)?=null;var valid=true;var clock=1000L
                val transport=object:TextRequestTransport{override fun get(url:String,onSuccess:(String)->Unit,onError:(String?)->Unit){events.add("get:"+url);pending=onSuccess}}
                val encode:(String)->String={events.add("encode:"+it);"E["+it+"]"}
                val online:()->Boolean={events.add("online")
                    if(mask and 8!=0){state.xtreamHost="newhost";state.xtreamUsername="newuser"}
                    if(mask and 16!=0){state.xtreamCache=hashMapOf("new" to "untouched");state.xtreamCacheTime=hashMapOf("new" to 1L)}
                    mask and 1==0}
                val current:()->Boolean={events.add("valid:"+valid);valid}
                val now:()->Long={events.add("clock");clock}
                val source=if(owner)XtreamSource191(state,transport,100L,online,now,current,encode)else null
                val client=if(!owner)XtreamApiClient(transport,state.xtreamCache,state.xtreamCacheTime,100L,online,now,current)else null
                val params=linkedMapOf("id" to "1");params["id"]="2"
                val host=if(mask and 8!=0)"newhost" else "host";val user=if(mask and 8!=0)"newuser" else "user"
                val key=XtreamApiAddress{"E["+it+"]"}.build(host,user,"pass","get_live_streams",params)
                if(mask and 2!=0){oldCache[key]="cached";oldTimes[key]=if(mask and 4!=0)899L else 950L}
                if(mask and 32!=0)valid=false
                val success:(String)->Unit={events.add("success:"+it)};val error:(String?)->Unit={events.add("error:"+it)}
                if(owner)source!!.fetch("get_live_streams",params,success,error)
                else client!!.fetch({XtreamApiAddress(encode).build(state.xtreamHost,state.xtreamUsername,state.xtreamPassword,"get_live_streams",params)},success,error)
                if(mask and 64!=0)valid=false
                clock=1100L;pending?.invoke("{}")
                events.add("oldcache:"+oldCache.toSortedMap());events.add("oldtimes:"+oldTimes.toSortedMap());events.add("currentcache:"+state.xtreamCache.toSortedMap());events.add("currenttimes:"+state.xtreamCacheTime.toSortedMap())
                return events
            }
            assertEquals("mask=$mask",run(false),run(true))
        }
    }
    @Test fun encoderFailureStillEscapesWithoutTransportOrCacheMutation() {
        val state=XtreamSessionState191();var requests=0
        val transport=object:TextRequestTransport{override fun get(url:String,onSuccess:(String)->Unit,onError:(String?)->Unit){requests++}}
        val failure=AssertionError("encoding")
        val source=XtreamSource191(state,transport,100L,{true},{0L},{true},{throw failure})
        try{source.fetch(null,null,{fail()},{fail()});fail("expected encoder error")}catch(actual:AssertionError){assertSame(failure,actual)}
        assertEquals(0,requests);assertTrue(state.xtreamCache.isEmpty());assertTrue(state.xtreamCacheTime.isEmpty())
    }
}
