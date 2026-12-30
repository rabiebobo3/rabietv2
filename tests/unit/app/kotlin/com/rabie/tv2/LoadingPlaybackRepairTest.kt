package com.rabie.tv2

import com.rabie.tv2.data.sources.CatalogueStringRequest;
import com.rabie.tv2.data.sources.stalker.StalkerPageRepository;
import com.rabie.tv2.data.sources.xtream.XtreamCatalogueParser;
import com.rabie.tv2.domain.sources.TextRequestTransport;
import java.io.File;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.compat.catalogue.CatalogueStringRequest135
import com.rabie.tv2.data.sources.*
import com.rabie.tv2.data.sources.xtream.*
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.sources.XtreamApiAddress
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.data.sources.stalker.*
import com.rabie.tv2.data.repositories.*

class LoadingPlaybackRepairTest {
    @Test fun movedRequestIsSuperclassOfLegacyFacadeNotOtherWayAround() {
        assertTrue(CatalogueStringRequest::class.java.isAssignableFrom(CatalogueStringRequest135::class.java))
        assertFalse(CatalogueStringRequest135::class.java.isAssignableFrom(CatalogueStringRequest::class.java))
    }
    @Test fun persistentSpoolDecodesCategoriesThenMoviesWithoutBufferingWholeResponse() {
        val cats=File.createTempFile("repair-cats-",".json")
        val entries=File.createTempFile("repair-movies-",".json")
        try {
            cats.writeText("""[{"category_id":"7","category_name":"Films"}]""")
            entries.writeText("""[{"stream_id":5,"name":"Film","category_id":"7","container_extension":"mp4"}]""")
            val parser=XtreamCatalogueParser({com.rabie.tv2.domain.model.ChannelRecord()},{CatalogueJson135.elements(it)},{it})
            val groups=hashMapOf<String,String>();val result=mutableListOf<com.rabie.tv2.domain.model.ChannelRecord>()
            parser.categories("@catalogue145:"+cats.absolutePath,groups)
            parser.movies("@catalogue145:"+entries.absolutePath,"http://provider","user","pass",groups,
                {result.size},{true},{result.add(it)},emptySet())
            assertEquals("Films",result.single().g);assertEquals("http://provider/movie/user/pass/5.mp4",result.single().u)
            assertTrue(cats.exists());assertTrue(entries.exists())
        } finally {cats.delete();entries.delete()}
    }
    @Test fun cachedXtreamCredentialsAreRequiredForCorrectDetailAddress() {
        val address=com.rabie.tv2.domain.sources.XtreamApiAddress {it}
        val url=address.build("http://provider","user","pass","get_series_info",hashMapOf("series_id" to "5"))
        assertTrue(url!!.contains("http://provider/player_api.php?"));assertTrue(url.contains("username=user"))
        assertTrue(url.contains("password=pass"));assertTrue(url.contains("action=get_series_info"))
    }
    private class Transport:TextRequestTransport {
        lateinit var ok:(String)->Unit;lateinit var error:(String?)->Unit
        override fun get(url:String,onSuccess:(String)->Unit,onError:(String?)->Unit){ok=onSuccess;error=onError}
    }
    @Test fun pageNetworkFailureSignalsFailureAndRetainsLegacyFinish() {
        val t=Transport();var failures=0;val finished=mutableListOf<Boolean>()
        StalkerPageRepository(t,{com.rabie.tv2.domain.model.ChannelRecord()},{true},{failures++}).load("p","c","Group",1,
            StalkerPageRepository.Kind.MOVIE,{0},{true},{false},{},{},{finished.add(it)})
        t.error("network");assertEquals(1,failures);assertEquals(listOf(true),finished)
    }
    @Test fun successfulEmptyPageCompletesWithoutFailureSoItCanBeRetained() {
        val t=Transport();var failures=0;val finished=mutableListOf<Boolean>()
        StalkerPageRepository(t,{com.rabie.tv2.domain.model.ChannelRecord()},{true},{failures++}).load("p","c","Group",1,
            StalkerPageRepository.Kind.SERIES,{0},{true},{false},{},{},{finished.add(it)})
        t.ok("{\"js\":[]}");assertEquals(0,failures);assertEquals(listOf(true),finished)
    }
    @Test fun stalePageFailureCannotMarkNewSessionFailed() {
        val t=Transport();var valid=true;var failures=0;var finish=0
        StalkerPageRepository(t,{com.rabie.tv2.domain.model.ChannelRecord()},{valid},{failures++}).load("p","c","Group",1,
            StalkerPageRepository.Kind.MOVIE,{0},{true},{false},{},{},{finish++})
        valid=false;t.error("old");assertEquals(0,failures);assertEquals(0,finish)
    }
    @Test fun retrySkipsRetainedFullPageWithoutStoppingBeforeMissingLaterPages() {
        val t=Transport();val finished=mutableListOf<Boolean>();var emitted=0
        StalkerPageRepository(t,{com.rabie.tv2.domain.model.ChannelRecord()},{true},{},stopOnNoNewItems=false).load("p","c","Group",1,
            StalkerPageRepository.Kind.MOVIE,{0},{true},{true},{emitted++},{},{finished.add(it)})
        val item="{\"id\":\"5\",\"name\":\"Retained\",\"cmd\":\"url\"}"
        t.ok("{\"js\":["+List(14){item}.joinToString(",")+"]}")
        assertEquals(0,emitted);assertEquals(listOf(false),finished)
    }

}
