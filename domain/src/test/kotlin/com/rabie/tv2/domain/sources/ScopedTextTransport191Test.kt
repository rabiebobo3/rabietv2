package com.rabie.tv2.domain.sources

import org.junit.Assert.*;
import org.junit.Test;
class ScopedTextTransport191Test {
    private class Fake : TextRequestTransport {
        var requests = 0
        lateinit var success: (String) -> Unit
        lateinit var error: (String?) -> Unit
        override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
            requests++; success = onSuccess; error = onError
        }
    }
    @Test fun activeSuccessAndErrorKeepDelegateDelivery() {
        val f = Fake(); var result = ""; var error: String? = "none"
        ScopedTextTransport191(f) { true }.get("same", { result = it }, { error = it })
        f.success("body"); f.error(null); assertEquals("body", result); assertNull(error)
    }
    @Test fun cancelledBeforeAdmissionDoesNotSend() {
        val f = Fake(); ScopedTextTransport191(f) { false }.get("url", { fail() }, { fail() })
        assertEquals(0, f.requests)
    }
    @Test fun sourceChangeRejectsBothOldOutcomes() {
        val scope = SourceActivationScope(); val f = Fake()
        ScopedTextTransport191(f, scope.lease()).get("url", { fail() }, { fail() })
        scope.invalidate(); f.success("late"); f.error("late")
    }
    @Test fun returningToSameServerDoesNotRestoreOldLease() {
        val scope = SourceActivationScope(); val f = Fake()
        ScopedTextTransport191(f, scope.lease()).get("url", { fail() }, { fail() })
        scope.sourceChanged("A", "B"); scope.sourceChanged("B", "A"); f.success("late")
    }
    @Test fun retriesThroughSameTransportCannotReenterAfterRevocation() {
        val scope = SourceActivationScope(); val f = Fake(); val transport = ScopedTextTransport191(f, scope.lease())
        transport.get("first", { fail() }, { fail() }); scope.invalidate()
        transport.get("retry", { fail() }, { fail() }); assertEquals(1, f.requests)
    }
    @Test fun replacedStalkerContentGenerationRejectsLateCatalogueResponse() {
        val f = Fake(); var contentGeneration = 1; var accepted = false
        val current = { contentGeneration == 1 }
        ScopedTextTransport191(f, current).get("stalker-categories", { accepted = true }, { accepted = true })
        contentGeneration = 2
        f.success("late categories")
        f.error("late error")
        assertFalse(accepted)
        assertEquals(1, f.requests)
    }
    @Test fun playlistRequiresBothGenerationAndSource() {
        val scope = SourceActivationScope(); var generation = 1
        val load = PlaylistLoadIdentity191(1, { generation }, scope.lease())
        assertTrue(load.isCurrent()); generation = 2; assertFalse(load.isCurrent())
    }
    @Test fun switchingFromPlaylistToOtherProviderRejectsDownloadedFile() {
        val scope = SourceActivationScope(); val load = PlaylistLoadIdentity191(1, { 1 }, scope.lease())
        scope.sourceChanged("m3u", "mac"); assertFalse(load.isCurrent())
    }
    @Test fun sameSourceReadDoesNotCancelPlaylist() {
        val scope = SourceActivationScope(); val load = PlaylistLoadIdentity191(1, { 1 }, scope.lease())
        scope.sourceChanged("m3u", "m3u"); assertTrue(load.isCurrent())
    }
}
