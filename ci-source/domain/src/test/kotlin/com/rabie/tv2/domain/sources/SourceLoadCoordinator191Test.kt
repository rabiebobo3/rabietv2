package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.model.ServerRecord;
import org.junit.Assert.*;
import org.junit.Test;

class SourceLoadCoordinator191Test {
    private class Host : SourceLoadCoordinator191.Port {
        override var forceReload = false
        override var loadedThisSession = false
        override var activeServerId = "active"
        var type = SourceLoadCoordinator191.Kind.PLAYLIST
        val entry = ServerRecord().apply { id = "active"; url = "http://host/path"; mac = "00:11"; username = "u"; password = "p" }
        val events = arrayListOf<String>(); var failure: Exception? = null
        override fun servers(): List<ServerRecord> { events.add("servers"); failure?.let { throw it }; return listOf(entry) }
        override fun kind(server: ServerRecord) = type
        override fun modeAfterLoad() { events.add("mode") }
        override fun resetCatalogue() { events.add("reset") }
        override fun armWatchdog() { events.add("watchdog") }
        override fun playlist(url: String) { events.add("playlist:$url") }
        override fun local(path: String) { events.add("local:$path") }
        override fun xtream(url: String, username: String, password: String) { events.add("xtream:$url:$username:$password") }
        override fun mac(url: String) { events.add("mac:$url") }
        override fun noServer() { events.add("no-server") }
        override fun failed(error: Exception) { events.add("failed:${error.message}") }
    }
    @Test fun loadedSessionDoesNotResetOrFetch() {
        val h = Host(); h.loadedThisSession = true; SourceLoadCoordinator191(h).load(); assertEquals(listOf("mode"), h.events)
    }
    @Test fun forcedRefreshClearsFlagThenResetsAndDispatches() {
        val h = Host(); h.loadedThisSession = true; h.forceReload = true; SourceLoadCoordinator191(h).load()
        assertFalse(h.forceReload); assertEquals(listOf("reset", "watchdog", "servers", "playlist:http://host/path"), h.events)
    }
    @Test fun macUrlPreservesExistingQueryAndRawMac() {
        val h = Host(); h.type = SourceLoadCoordinator191.Kind.MAC; h.entry.url += "?x=1"; SourceLoadCoordinator191(h).load()
        assertEquals("mac:http://host/path?x=1&mac=00:11", h.events.last())
    }
    @Test fun xtreamCredentialsArePassedWithoutRewriting() {
        val h = Host(); h.type = SourceLoadCoordinator191.Kind.XTREAM; SourceLoadCoordinator191(h).load()
        assertEquals("xtream:http://host/path:u:p", h.events.last())
    }
    @Test fun emptyLocalPathDoesNotFallThroughToAnotherSource() {
        val h = Host(); h.type = SourceLoadCoordinator191.Kind.LOCAL; SourceLoadCoordinator191(h).load()
        assertEquals(listOf("reset", "watchdog", "servers"), h.events)
    }
    @Test fun localSourceDispatchesExistingPath() {
        val h = Host(); h.type = SourceLoadCoordinator191.Kind.LOCAL; h.entry.filePath = "content://same"; SourceLoadCoordinator191(h).load()
        assertEquals("local:content://same", h.events.last())
    }
    @Test fun absentActiveSourceShowsNoticeAfterResetWithoutWatchdog() {
        val h = Host(); h.activeServerId = ""; SourceLoadCoordinator191(h).load(); assertEquals(listOf("reset", "no-server"), h.events)
    }
    @Test fun errorsUseTheSameFailureBoundary() {
        val h = Host(); h.failure = IllegalStateException("failed"); SourceLoadCoordinator191(h).load(); assertEquals("failed:failed", h.events.last())
    }
}
