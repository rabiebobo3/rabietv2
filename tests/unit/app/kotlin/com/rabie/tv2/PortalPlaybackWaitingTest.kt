package com.rabie.tv2

import com.rabie.tv2.domain.catalogue.CatalogueSessionCoordinator;
import com.rabie.tv2.domain.catalogue.CatalogueSessionPort;
import com.rabie.tv2.domain.sources.SourceActivationScope;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.core.common.memory.*
class PortalPlaybackWaitingTest {
    private class Fixture:CatalogueSessionPort {
        val scope=SourceActivationScope();val lease=scope.lease()
        var selected=1;var readyFlag=false;var renewing=false;var renews=0;var resumes=0;var timedOut=0;var now=0L
        val tasks=mutableListOf<Runnable>()
        override fun valid()=lease() && selected==1
        override fun ready()=readyFlag
        override fun reconnecting()=renewing
        override fun renew(){renews++;renewing=true}
        override fun resumeCatalogue(){resumes++}
        override fun showWaiting(){}
        override fun showTimeout(){timedOut++}
        override fun post(work:Runnable,delayMillis:Long){tasks.add(work)}
        override fun nowMillis()=now
        fun start(){CatalogueSessionCoordinator(this).start()}
        fun tick(){tasks.removeAt(0).run()}
    }
    @Test fun cacheSelectionWaitsForSessionThenAutomaticallyResumesOnce() {
        val f=Fixture();f.start();f.tick();assertEquals(0,f.resumes);assertEquals(1,f.renews)
        f.readyFlag=true;f.renewing=false;f.tick();assertEquals(1,f.resumes);assertTrue(f.tasks.isEmpty())
    }
    @Test fun newerPlaybackSelectionSuppressesOldDeferredPlay() {
        val f=Fixture();f.start();f.selected=2;f.readyFlag=true;f.renewing=false;f.tick();assertEquals(0,f.resumes)
    }
    @Test fun changedSourceSuppressesOldDeferredPlay() {
        val f=Fixture();f.start();f.scope.invalidate();f.readyFlag=true;f.renewing=false;f.tick();assertEquals(0,f.resumes)
    }
    @Test fun failedRenewalTimesOutWithoutTryingAnUnauthenticatedStream() {
        val f=Fixture();f.start();f.now=25000;f.tick();assertEquals(1,f.timedOut);assertEquals(0,f.resumes)
    }
}
