package com.rabie.tv2.domain.sources

import org.junit.Assert.*;
import org.junit.Test;

class XtreamConfiguration191Test {
    @Test fun configureKeepsOriginalNormalizationWithoutResettingCategories() {
        val values=listOf("", " http://host/// ", " / ", "ü?&=")
        for(host in values)for(user in values)for(password in values){
            val state=XtreamSessionState191();state.xtreamCache["old"]="response";state.xtreamCacheTime["old"]=1L
            state.xtLiveCats["live"]="live";state.xtVodCats["movie"]="movie";state.xtSeriesCats["series"]="series"
            state.configure191(host,user,password)
            assertEquals(host.trim().replace(Regex("/+$"),""),state.xtreamHost);assertEquals(user.trim(),state.xtreamUsername);assertEquals(password.trim(),state.xtreamPassword)
            assertTrue(state.xtreamCache.isEmpty());assertTrue(state.xtreamCacheTime.isEmpty())
            assertEquals(mapOf("live" to "live"),state.xtLiveCats);assertEquals(mapOf("movie" to "movie"),state.xtVodCats);assertEquals(mapOf("series" to "series"),state.xtSeriesCats)
        }
    }
    @Test fun configurePreservesCurrentMapReadsReentryAndPartialFailureOrder() {
        for(mask in 0..15){
            fun run(owner:Boolean):List<String>{
                val events=arrayListOf<String>();val state=XtreamSessionState191()
                val currentTimes=object:HashMap<String,Long>(){override fun clear(){events.add("newtimes");if(mask and 8!=0)throw AssertionError("times");super.clear()}}
                val originalTimes=object:HashMap<String,Long>(){override fun clear(){events.add("oldtimes");if(mask and 4!=0)throw IllegalStateException("times");super.clear()}}
                state.xtreamCacheTime=originalTimes;originalTimes["original"]=1L;currentTimes["current"]=2L
                val original=object:HashMap<String,String>(){override fun clear(){
                    events.add("clear:"+state.xtreamHost+":"+state.xtreamUsername+":"+state.xtreamPassword)
                    if(mask and 1!=0)state.xtreamCacheTime=currentTimes
                    if(mask and 2!=0)throw AssertionError("cache")
                    super.clear()
                }}
                state.xtreamCache=original;original["old"]="value"
                try{if(owner)state.configure191(" host/// "," user "," pass ") else {
                    val host=" host/// ";val username=" user ";val password=" pass "
                    state.xtreamHost=host.trim().replace(Regex("/+$"),"");state.xtreamUsername=username.trim();state.xtreamPassword=password.trim();state.xtreamCache.clear();state.xtreamCacheTime.clear()
                }}catch(e:Throwable){events.add(e.javaClass.name)}
                events.add("original:"+original.toSortedMap());events.add("oldtimes:"+originalTimes.toSortedMap());events.add("newtimes:"+currentTimes.toSortedMap())
                return events
            }
            assertEquals("mask=$mask",run(false),run(true))
        }
    }
    @Test fun urlBuilderUsesCurrentRawFieldsAndMutableParametersWithSameEncoderOrder() {
        val state=XtreamSessionState191();state.xtreamHost=" raw/ ";state.xtreamUsername="u &";state.xtreamPassword="p?"
        val params=linkedMapOf("first" to "a &", "empty" to "", "second" to "b?")
        val oldEvents=arrayListOf<String>();val newEvents=arrayListOf<String>()
        val old=XtreamApiAddress{oldEvents.add(it);"E["+it+"]"}.build(state.xtreamHost,state.xtreamUsername,state.xtreamPassword,"action",params)
        val actual=state.buildApiUrl191("action",params){newEvents.add(it);"E["+it+"]"}
        assertEquals(old,actual);assertEquals(oldEvents,newEvents)
        state.xtreamUsername="changed";params["first"]="changed"
        assertTrue(state.buildApiUrl191(null,params){it}.contains("username=changed"));assertTrue(state.buildApiUrl191(null,params){it}.contains("first=changed"))
    }
}
