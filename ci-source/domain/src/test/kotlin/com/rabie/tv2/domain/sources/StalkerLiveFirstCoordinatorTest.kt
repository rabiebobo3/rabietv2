package com.rabie.tv2.domain.sources

import org.junit.Assert.*;
import org.junit.Test;

class StalkerLiveFirstCoordinatorTest {
    private class Port : StalkerContentCoordinator.Port {
        override var silent=false
        override var loaded=false
        var valid=true
        var groups=2
        var items=2
        var pendingCount=0
        var modes=0
        var failures=0
        val calls=mutableListOf<String>()
        val callbacks=mutableMapOf<String,()->Unit>()
        val uiWork=mutableListOf<()->Unit>()
        override fun setPending(count:Int){pendingCount=count}
        override fun decrementPending()=--pendingCount
        override fun genres(base:String,done:()->Unit){calls.add("genres");callbacks["genres"]=done}
        override fun movies(base:String,done:()->Unit){calls.add("movies");callbacks["movies"]=done}
        override fun series(base:String,done:()->Unit){calls.add("series");callbacks["series"]=done}
        override fun live(base:String,done:()->Unit){calls.add("live");callbacks["live"]=done}
        override fun ui(action:()->Unit){uiWork.add(action)}
        override fun post(action:()->Unit){action()}
        override fun later(delay:Long,action:()->Unit){action()}
        override fun hideLoading(){calls.add("hide")}
        override fun save(){calls.add("save")}
        override fun setMode(){modes++;calls.add("browse")}
        override fun cleanNames(){calls.add("clean")}
        override fun totalGroups()=groups
        override fun liveItems()=items
        override fun stage(index:Int){}
        override fun emptyNotice(){calls.add("empty")}
        override fun failover(){failures++}
        fun done(kind:String){callbacks.getValue(kind).invoke()}
        fun ui(){uiWork.removeAt(0).invoke()}
        fun start(){StalkerLiveFirstCoordinator(this){valid}.load("portal")}
    }
    @Test fun liveDownloadPrecedesVodAndSeries() {
        val p=Port();p.start();p.done("genres")
        assertEquals(listOf("genres","live"),p.calls)
        assertFalse(p.callbacks.containsKey("movies"))
        p.done("live");p.ui()
        assertTrue(p.loaded);assertEquals(1,p.modes)
        assertTrue(p.calls.indexOf("browse") < p.calls.indexOf("movies"))
    }
    @Test fun ancillaryIndexesFollowLivePublication() {
        val p=Port();p.start();p.done("genres");p.done("live");p.ui()
        p.done("movies");p.ui();p.done("series");p.ui()
        assertEquals(0,p.pendingCount);assertEquals(3,p.modes)
    }
    @Test fun groupsWithoutChannelsAreNotSuccess() {
        val p=Port();p.items=0;p.start();p.done("genres");p.done("live");p.ui()
        assertFalse(p.loaded);assertEquals(1,p.failures);assertFalse(p.callbacks.containsKey("movies"))
    }
    @Test fun staleSourceCannotContinue() {
        val p=Port();p.start();p.valid=false;p.done("genres")
        assertEquals(listOf("genres"),p.calls)
    }
    @Test fun staleUiCannotPublish() {
        val p=Port();p.start();p.done("genres");p.done("live");p.valid=false;p.ui()
        assertEquals(0,p.modes);assertFalse(p.callbacks.containsKey("movies"))
    }
}
