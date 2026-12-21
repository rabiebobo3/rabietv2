package com.rabie.tv2

import com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.features.main.runtime.*

class CatalogueLoading191Test {
    private class Previous {
        var shown=0;var cap=32;var bumps=0
        fun begin(){shown=0;cap=32;bumps=0}
        fun bump(){bumps++;cap=Math.min(92,32+bumps*12)}
        fun complete(){shown=100}
        fun advance():Boolean{if(shown<cap){shown+=Math.max(1,(cap-shown)/5);if(shown>cap)shown=cap;return true};return false}
    }
    @Test fun arithmeticAndMixedTransitionsMatchOriginalIncludingOverflow() {
        val values=listOf(Int.MIN_VALUE,-100,-1,0,1,31,32,91,92,100,Int.MAX_VALUE)
        for(shown in values)for(cap in values)for(bumps in values){
            val old=Previous();val actual=CatalogueScreenState.LoadingProgress191()
            old.shown=shown;old.cap=cap;old.bumps=bumps;actual.shown=shown;actual.cap=cap;actual.bumps=bumps
            fun compare(){assertEquals(old.shown,actual.shown);assertEquals(old.cap,actual.cap);assertEquals(old.bumps,actual.bumps)}
            compare();repeat(3){assertEquals(old.advance(),actual.advance());compare()}
            old.bump();actual.bump();compare();assertEquals(old.advance(),actual.advance());compare()
            old.complete();actual.complete();compare();assertEquals(old.advance(),actual.advance());compare()
            old.begin();actual.begin();compare();old.bump();actual.bump();compare()
        }
    }
    @Test fun loadingLivesPerScreenAndDoesNotResetNavigationOrItemIdentity() {
        val first=CatalogueScreenState<Any>();val second=CatalogueScreenState<Any>();val item=Any()
        first.items.add(item);first.category="category";first.mode="movie";first.parentId="folder";first.history.push("root")
        first.loading.bump();first.loading.advance();first.loading.complete()
        assertEquals(0,second.loading.shown);assertEquals(32,second.loading.cap);assertEquals(0,second.loading.bumps)
        first.loading.begin();assertSame(item,first.items.single());assertEquals("category",first.category);assertEquals("movie",first.mode);assertEquals("folder",first.parentId);assertEquals("root",first.history.peek())
        assertNotSame(first.loading,second.loading)
    }
    @Test fun completedOrCappedTicksDoNotRequestRenderingButKeepFutureBumps() {
        val state=CatalogueScreenState.LoadingProgress191();while(state.advance()){}
        assertEquals(32,state.shown);assertFalse(state.advance());state.bump();assertEquals(44,state.cap);assertTrue(state.advance())
        state.complete();assertFalse(state.advance());state.begin();assertTrue(state.advance());assertEquals(6,state.shown)
    }
}
