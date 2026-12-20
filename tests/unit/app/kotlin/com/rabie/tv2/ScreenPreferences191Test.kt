package com.rabie.tv2

import android.content.SharedPreferences;
import com.rabie.tv2.core.storage.ScreenPreferences191;
import com.rabie.tv2.domain.storage.ListCodec;
import com.rabie.tv2.domain.sources.ServerRepository
import java.lang.reflect.Proxy;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.features.login.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.features.sources.m3u.*

class ScreenPreferences191Test {
    private class Prefs(val name:String,val events:MutableList<String>) {
        val data=hashMapOf<String,String>();var fail=false
        val editor=Proxy.newProxyInstance(SharedPreferences.Editor::class.java.classLoader,arrayOf(SharedPreferences.Editor::class.java)){proxy,method,args->
            when(method.name){"putString"->{events.add("put:"+name+":"+args!![0]);if(fail)throw IllegalStateException("write");data[args[0] as String]=args[1] as String;proxy}
                "apply"->{events.add("apply:"+name);null}
                else->throw AssertionError(method.name)}
        } as SharedPreferences.Editor
        val value=Proxy.newProxyInstance(SharedPreferences::class.java.classLoader,arrayOf(SharedPreferences::class.java)){_,method,args->
            when(method.name){"getString"->{events.add("get:"+name+":"+args!![0]);if(fail)throw IllegalStateException("read");data[args[0]]?:args[1]}
                "edit"->{events.add("edit:"+name);editor}
                else->throw AssertionError(method.name)}
        } as SharedPreferences
    }
    private fun codec(events:MutableList<String>)=object:ListCodec<String>{
        override fun decode(text:String):MutableList<String>?{events.add("decode:"+text);if(text=="corrupt")throw IllegalArgumentException("json");return if(text=="null")null else arrayListOf(text)}
        override fun encode(values:List<String>):String{events.add("encode");return values.joinToString()}
    }
    private fun newState(events: MutableList<String>, codecFactory: () -> ListCodec<String> = { codec(events) }) =
        ScreenPreferences191<String>(serverRepositoryFactory = { preferences, listCodec ->
            object : ServerRepository<String> {
                override fun load(): MutableList<String> =
                    listCodec.decode(preferences.getString("servers_list", "[]") ?: "[]") ?: arrayListOf()
                override fun save(servers: List<String>) {
                    val encoded = listCodec.encode(servers)
                    preferences.edit().putString("servers_list", encoded).apply()
                }
            }
        }) { events.add("codec"); codecFactory() }
    @Test fun uninitializedPreferencesRemainLazyAndCacheReadinessIsIndependent() {
        val events=arrayListOf<String>();val state=newState(events)
        assertFalse(state.cacheReady)
        try{state.serverRepository();fail("expected uninitialized") }catch(_:UninitializedPropertyAccessException){}
        assertTrue(events.isEmpty())
        try{state.settingsPref;fail("expected uninitialized")}catch(_:UninitializedPropertyAccessException){}
        try{state.cachePref;fail("expected uninitialized")}catch(_:UninitializedPropertyAccessException){}
        val p=Prefs("one",events);state.settingsPref=p.value;state.serverPref=p.value;assertFalse(state.cacheReady)
        state.cachePref=p.value;assertTrue(state.cacheReady);assertSame(p.value,state.settingsPref);assertSame(p.value,state.serverPref);assertSame(p.value,state.cachePref)
    }
    @Test fun eachRepositoryUsesCurrentPreferenceAndFreshCodecButRetainsItsOwnCapturedStore() {
        val events=arrayListOf<String>();val state=newState(events)
        val a=Prefs("A",events);val b=Prefs("B",events);a.data["servers_list"]="first";b.data["servers_list"]="second"
        state.serverPref=a.value;val old=state.serverRepository();state.serverPref=b.value;val current=state.serverRepository()
        assertEquals(listOf("codec","codec"),events);events.clear()
        assertEquals(listOf("first"),old.load());assertEquals(listOf("second"),current.load())
        current.save(listOf("new"));assertEquals("first",a.data["servers_list"]);assertEquals("new",b.data["servers_list"])
        assertEquals(listOf("get:A:servers_list","decode:first","get:B:servers_list","decode:second","encode","edit:B","put:B:servers_list","apply:B"),events)
    }
    @Test fun nullDecodeAndReadWriteCodecErrorsKeepOriginalPropagation() {
        val events=arrayListOf<String>();val p=Prefs("one",events);val state=newState(events);state.serverPref=p.value
        p.data["servers_list"]="null";val repository=state.serverRepository();assertTrue(repository.load().isEmpty())
        p.data["servers_list"]="corrupt";try{repository.load();fail("expected parse error")}catch(_:IllegalArgumentException){}
        p.fail=true;try{repository.load();fail("expected read error")}catch(_:IllegalStateException){}
        try{repository.save(listOf("value"));fail("expected write error")}catch(_:IllegalStateException){}
        val bad=newState(events, codecFactory = { throw AssertionError("codec") });bad.serverPref=p.value
        try{bad.serverRepository();fail("expected codec error")}catch(_:AssertionError){}
    }
}
