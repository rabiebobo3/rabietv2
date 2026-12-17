package com.rabie.tv2.domain.sources

import org.junit.Assert.*;
import org.junit.Test;
class StalkerIndexFirstCoordinatorTest {
    private class Port : StalkerContentCoordinator.Port {
        override var silent=false
        override var loaded=false
        var valid=true
        var groups=2
        var pendingCount=0
        var modes=0
        var failures=0
        var snapshotComplete=true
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
        override fun liveItems()=0
        override fun liveSnapshotComplete()=snapshotComplete
        override fun stage(index:Int){}
        override fun emptyNotice(){calls.add("empty")}
        override fun failover(){failures++}
        fun done(kind:String){callbacks.getValue(kind).invoke()}
        fun ui(){uiWork.removeAt(0).invoke()}
        fun start(){StalkerIndexFirstCoordinator(this){valid}.load("portal")}
        fun index(){done("genres");done("movies");done("series");ui()}
    }
    @Test fun allSmallIndicesPrecedeFullLiveRequest() {
        val p=Port();p.start();p.index()
        assertEquals(listOf("genres","movies","series"),p.calls.take(3))
        assertTrue(p.calls.indexOf("browse") < p.calls.indexOf("live"))
        assertTrue(p.loaded);assertEquals(1,p.modes)
    }
    @Test fun indexBecomesUsableWithoutWaitingForLargeLiveResponse() {
        val p=Port();p.start();p.index()
        assertTrue(p.callbacks.containsKey("live"));assertEquals(1,p.modes)
        // No call to the live completion callback was needed to publish the index.
        assertEquals(0,p.failures)
    }
    @Test fun fullLiveStillFinishesAndIsSavedForGlobalSearchCompatibility() {
        val p=Port();p.start();p.index();p.done("live");p.ui()
        assertEquals(0,p.pendingCount);assertEquals(1,p.modes);assertFalse(p.calls.contains("clean"))
        assertEquals(1,p.calls.count{it=="save"})
    }
    @Test fun failedSnapshotNeverOverwritesOlderCompleteCache() {
        val p=Port();p.snapshotComplete=false;p.start();p.index()
        assertFalse(p.calls.contains("save"))
        p.done("live");p.ui();assertFalse(p.calls.contains("save"));assertEquals(1,p.modes)
    }
    @Test fun lateSnapshotDoesNotResetNavigationOrHideAnotherLoadingOperation() {
        val p=Port();p.start();p.index()
        val oldHideCount = p.calls.count { it == "hide" }
        p.done("live");p.ui()
        assertEquals(1,p.modes);assertEquals(oldHideCount,p.calls.count { it == "hide" })
    }
    @Test fun sourceChangeBeforeIndexReplySuppressesNextRequest() {
        val p=Port();p.start();p.valid=false;p.done("genres")
        assertEquals(listOf("genres"),p.calls)
    }
    @Test fun sourceChangeBeforeUiPublishCannotStartLiveRequest() {
        val p=Port();p.start();p.done("genres");p.done("movies");p.done("series");p.valid=false;p.ui()
        assertFalse(p.calls.contains("live"));assertEquals(0,p.modes)
    }
    @Test fun emptyServerStillUsesExistingFailurePath() {
        val p=Port();p.groups=0;p.start();p.index();p.done("live");p.ui()
        assertEquals(1,p.failures);assertTrue(p.calls.contains("empty"));assertFalse(p.loaded)
    }
    @Test fun silentEmptyServerDoesNotShowInteractiveEmptyNotice() {
        val p=Port();p.silent=true;p.groups=0;p.start();p.index();p.done("live");p.ui()
        assertFalse(p.calls.contains("empty"));assertEquals(1,p.failures)
    }
    @Test fun duplicateStageCallbacksDoNotLaunchOrPublishTwice() {
        val p=Port();p.start()
        p.done("genres");p.done("genres");assertEquals(1,p.calls.count { it == "movies" })
        p.done("movies");p.done("movies");assertEquals(1,p.calls.count { it == "series" })
        p.done("series");p.done("series");assertEquals(1,p.uiWork.size)
        p.ui();assertEquals(1,p.calls.count { it == "live" })
        p.done("live");p.done("live");assertEquals(1,p.uiWork.size)
        p.ui();assertEquals(1,p.calls.count { it == "save" });assertEquals(1,p.modes)
    }
    @Test fun staleStageCannotAdvanceEvenWithDuplicateReplies() {
        val p=Port();p.start();p.valid=false;p.done("genres");p.done("genres")
        assertEquals(listOf("genres"),p.calls)
    }
    @Test fun simultaneousDuplicateGenreRepliesLaunchOneMovieRequest() {
        val p=Port();p.start()
        val callback = p.callbacks.getValue("genres")
        val ready = java.util.concurrent.CountDownLatch(16)
        val go = java.util.concurrent.CountDownLatch(1)
        val workers = (1..16).map {
            Thread { ready.countDown(); go.await(); callback() }.also { it.start() }
        }
        ready.await(); go.countDown(); workers.forEach { it.join() }
        assertEquals(1,p.calls.count { it == "movies" })
    }
}
