package com.rabie.tv2.domain.sources

import org.junit.Assert.*;
import org.junit.Test;

class XtreamSessionState191Test {
    @Test fun defaultsAndMapOwnershipRemainIndependentAndReplaceable() {
        val a=XtreamSessionState191(); val b=XtreamSessionState191()
        assertEquals("",a.xtreamHost);assertEquals("",a.xtreamUsername);assertEquals("",a.xtreamPassword)
        val maps=listOf(a.xtLiveCats,a.xtVodCats,a.xtSeriesCats,a.xtreamCache)
        for (i in maps.indices) {
            assertTrue(maps[i] is HashMap<*,*>);assertTrue(maps[i].isEmpty())
            for (j in maps.indices) if(i!=j)assertNotSame(maps[i],maps[j])
            maps[i]["key"]="value$i"
        }
        assertTrue(a.xtreamCacheTime is HashMap<*,*>);assertTrue(a.xtreamCacheTime.isEmpty())
        assertTrue(b.xtLiveCats.isEmpty());assertTrue(b.xtVodCats.isEmpty());assertTrue(b.xtSeriesCats.isEmpty());assertTrue(b.xtreamCache.isEmpty())
        val replacement=linkedMapOf("new" to "map");a.xtLiveCats=replacement;a.xtVodCats=replacement;a.xtSeriesCats=replacement;a.xtreamCache=replacement
        assertSame(replacement,a.xtLiveCats);assertSame(replacement,a.xtVodCats);assertSame(replacement,a.xtSeriesCats);assertSame(replacement,a.xtreamCache)
        val times=linkedMapOf("new" to Long.MIN_VALUE);a.xtreamCacheTime=times;assertSame(times,a.xtreamCacheTime)
        assertEquals("value0",maps[0]["key"])
    }

    @Test fun credentialRollbackMatchesPreviousLocalsAcrossRepeatedIndependentSnapshots() {
        val values=listOf("", " host/ ", "ü?&=", "synthetic-password")
        for(host in values)for(user in values)for(password in values) {
            val state=XtreamSessionState191();state.xtreamHost=host;state.xtreamUsername=user;state.xtreamPassword=password
            val oldHost=state.xtreamHost;val oldUser=state.xtreamUsername;val oldPass=state.xtreamPassword
            val first=state.captureRefreshRollback191()
            state.xtreamHost="second-h";state.xtreamUsername="second-u";state.xtreamPassword="second-p"
            val second=state.captureRefreshRollback191()
            first();assertEquals(oldHost,state.xtreamHost);assertEquals(oldUser,state.xtreamUsername);assertEquals(oldPass,state.xtreamPassword)
            second();assertEquals("second-h",state.xtreamHost);assertEquals("second-u",state.xtreamUsername);assertEquals("second-p",state.xtreamPassword)
            first();assertEquals(oldHost,state.xtreamHost);assertEquals(oldUser,state.xtreamUsername);assertEquals(oldPass,state.xtreamPassword)
        }
    }

    @Test fun credentialUndoDoesNotTouchCurrentOrPreviouslyCapturedMaps() {
        val state=XtreamSessionState191();state.xtreamHost="original"
        val old=listOf(state.xtLiveCats,state.xtVodCats,state.xtSeriesCats,state.xtreamCache)
        old.forEach{it["old"]="retained"};state.xtreamCacheTime["old"]=1L;val oldTimes=state.xtreamCacheTime
        val undo=state.captureRefreshRollback191()
        val maps=List(4){linkedMapOf("current" to "changed")}
        state.xtLiveCats=maps[0];state.xtVodCats=maps[1];state.xtSeriesCats=maps[2];state.xtreamCache=maps[3]
        val times=linkedMapOf("current" to 99L);state.xtreamCacheTime=times
        state.xtreamHost="changed";undo()
        assertEquals("original",state.xtreamHost)
        listOf(state.xtLiveCats,state.xtVodCats,state.xtSeriesCats,state.xtreamCache).forEachIndexed{i,m->assertSame(maps[i],m);assertEquals(mapOf("current" to "changed"),m)}
        old.forEach{assertEquals(mapOf("old" to "retained"),it)}
        assertSame(times,state.xtreamCacheTime);assertEquals(mapOf("current" to 99L),times);assertEquals(mapOf("old" to 1L),oldTimes)
    }

    @Test fun stateAndUndoStandardTextDoNotExposeSyntheticCredentialsOrCachePayloads() {
        val state=XtreamSessionState191();val secrets=listOf("synthetic-host-value", "synthetic-user-value", "synthetic-password-value", "synthetic-response-value")
        state.xtreamHost=secrets[0];state.xtreamUsername=secrets[1];state.xtreamPassword=secrets[2];state.xtreamCache["test"]=secrets[3]
        val undo=state.captureRefreshRollback191()
        for(secret in secrets){assertFalse(state.toString().contains(secret));assertFalse(undo.toString().contains(secret))}
    }
}
