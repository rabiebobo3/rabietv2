package com.rabie.tv2

import com.rabie.tv2.data.sources.PageIdIndex;
import com.rabie.tv2.data.sources.stalker.StalkerPageRepository;
import com.rabie.tv2.domain.sources.TextRequestTransport;
import com.rabie.tv2.features.catalogue.presentation.StalkerCategoryPages;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.features.sources.m3u.*

class StalkerPageBackgroundTest {
    private class Transport : TextRequestTransport {
        lateinit var success: (String) -> Unit
        override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) { success=onSuccess }
    }
    @Test fun duplicateIndexSeedsOnceRatherThanScanningForEveryEntry() {
        var seeds=0
        val ids=PageIdIndex { seeds++; listOf("1","2") }
        assertTrue(ids.isDuplicate("1")); assertFalse(ids.isDuplicate("3")); assertTrue(ids.isDuplicate("3"))
        assertTrue(ids.isDuplicate("2")); assertEquals(1,seeds)
    }
    @Test fun seedIsLazySoQueuedPageSeesEarlierPageResults() {
        val retained=mutableListOf("1"); val ids=PageIdIndex { retained }
        retained.add("2"); assertTrue(ids.isDuplicate("2"))
    }
    @Test fun emptyIdPreservesLegacyDuplicateBehavior() {
        val ids=PageIdIndex { listOf("") }; assertTrue(ids.isDuplicate(""))
    }
    @Test fun separateResponseIndexSeesNewlyEmittedIds() {
        val retained=mutableListOf("1")
        val first=PageIdIndex { retained }; val second=PageIdIndex { retained }
        assertFalse(first.isDuplicate("2")); retained.add("2"); assertTrue(second.isDuplicate("2"))
    }
    private fun runQueued(invalidate: Boolean): Triple<Int,Int,Int> {
        val t=Transport();val queued=mutableListOf<()->Unit>();var valid=true
        var created=0;var emitted=0;var finished=0
        val repository=StalkerPageRepository(t,{created++;com.rabie.tv2.domain.model.ChannelRecord()},{valid},parse={queued.add(it)})
        repository.load("p","c","Group",1,StalkerPageRepository.Kind.MOVIE,
            {0},{true},{false},{emitted++},{},{finished++})
        t.success("""{"js":[{"id":"1","name":"Film","cmd":"url"}]}""")
        assertEquals(0,created);assertEquals(0,emitted);assertEquals(0,finished);assertEquals(1,queued.size)
        if(invalidate) valid=false
        queued.single().invoke()
        return Triple(created,emitted,finished)
    }
    @Test fun responseParsingIsDispatchedRatherThanExecutedOnDeliveryThread() {
        assertEquals(Triple(1,1,1),runQueued(false))
    }
    @Test fun invalidatedQueuedPageDoesNotParseEmitOrCompleteNewSession() {
        assertEquals(Triple(0,0,0),runQueued(true))
    }
    @Test fun refreshRevokesPreviouslyCapturedStateValidity() {
        val pages=StalkerCategoryPages();val s=pages.state("movie","c"){{true}}
        val old=s.valid;pages.clear();assertFalse(old())
    }
    @Test fun invalidatedStateCannotMutateCatalogue() {
        val pages=StalkerCategoryPages();val s=pages.state("series","c"){{true}}
        var mutations=0;s.ifValid{mutations++};pages.clear();s.ifValid{mutations++}
        assertEquals(1,mutations)
    }
    @Test fun failedRetryRevokesOldStateEvenWhenSourceLeaseIsStillValid() {
        val pages=StalkerCategoryPages();val old=pages.state("movie","c"){{true}}
        old.failed=true
        val fresh=pages.state("movie","c",true){{true}}
        assertFalse(old.valid());assertTrue(fresh.valid())
    }
}
