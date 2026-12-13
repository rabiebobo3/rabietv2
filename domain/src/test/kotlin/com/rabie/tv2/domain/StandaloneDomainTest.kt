package com.rabie.tv2.domain

import com.rabie.tv2.domain.catalogue.M3uPlaylistParser;
import com.rabie.tv2.domain.catalogue.M3uRecord;
import com.rabie.tv2.domain.model.ChannelRecord;
import com.rabie.tv2.domain.model.ServerRecord;
import com.rabie.tv2.domain.sources.StalkerSeasonIdentity;
import com.rabie.tv2.domain.sources.XtreamApiAddress;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.domain.sources.*
/** These tests compile/run without depending on :app or any Android classes. */
class StandaloneDomainTest {
    @Test fun channelModelCanBeConstructedWithoutActivity() {
        val record = ChannelRecord(); assertEquals("", record.id); assertEquals(0L, record.resumePos)
        record.resumePos = 500L; assertEquals(500L, record.resumePos)
    }
    @Test fun serverModelCanBeConstructedWithoutAndroid() {
        val record = ServerRecord(); assertEquals("", record.url); assertEquals("", record.isActive)
    }
    @Test fun m3uParsesArabicWithoutApplication() {
        val output = arrayListOf<M3uRecord>()
        M3uPlaylistParser().read("#EXTINF:-1,قناة\nhttp://fixture/live".reader().buffered(), { 7 }) { output.add(it) }
        assertEquals("قناة", output.single().n); assertEquals(7, output.single().order)
    }
    @Test fun m3uStreamingRetainsInputOrder() {
        val output = arrayListOf<M3uRecord>()
        M3uPlaylistParser().read("#EXTINF:-1,A\nhttp://fixture/a\n#EXTINF:-1,B\nhttp://fixture/b".reader().buffered(), { output.size }) { output.add(it) }
        assertEquals(listOf("A", "B"), output.map { it.n })
    }
    @Test fun xtreamEncodingIsAnInjectedBoundary() {
        val builder = XtreamApiAddress { "encoded" }
        assertEquals("h/player_api.php?username=encoded&password=encoded", builder.build("h", "u", "p", null, null))
    }
    @Test fun seasonMatchingWorksWithoutJsonOrFramework() {
        assertTrue(StalkerSeasonIdentity.matches("series:2", "", "", "2"))
        assertFalse(StalkerSeasonIdentity.matches("series:2", "", "", "3"))
    }
}
