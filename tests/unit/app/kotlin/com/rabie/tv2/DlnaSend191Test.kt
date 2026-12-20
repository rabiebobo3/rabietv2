package com.rabie.tv2

import com.rabie.tv2.features.dlna.control.DlnaControlTransport191;
import com.rabie.tv2.features.dlna.control.DlnaSend191;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.features.login.*

class DlnaSend191Test {
    private val control = DlnaControlTransport191 { }
    private fun sender(
        valid: () -> Boolean = { true },
        proxy: (String) -> String = { "http://proxy/ts" },
        start: () -> Unit = {},
        post: (String, String, String, String) -> Pair<Int, String>
    ) = DlnaSend191(control, { "video/mp4" }, proxy, { "http://relay/" }, { "video/mp4" }, post, start, valid)

    @Test fun preparedMediaUsesProxyAndStopSetPlayOrder() {
        val calls = arrayListOf<Pair<String, String>>()
        val result = sender(post = { _, _, action, body -> calls.add(action to body); 200 to "ok" })
            .send("ctrl", "http://source/movie", "A&B<C>", true, true)
        assertTrue(result.sent); assertEquals(listOf("Stop", "SetAVTransportURI", "Play"), calls.map { it.first })
        assertTrue(calls[1].second.contains("http://proxy/ts")); assertFalse(calls[1].second.contains("http://source/movie"))
        assertTrue(calls[1].second.contains("A&amp;B&lt;C&gt;"))
    }
    @Test fun invalidCommandDoesNotStartProxyOrSend() {
        val result = sender(valid = { false }, start = { fail() }, post = { _, _, _, _ -> fail(); 200 to "" })
            .send("ctrl", "url", "title", false, true)
        assertFalse(result.sent)
    }
    @Test fun replacementBetweenSetAndPlayCannotStartOldMedia() {
        var valid = true; val calls = arrayListOf<String>()
        try {
            sender(valid = { valid }, post = { _, _, action, _ ->
                calls.add(action); if (action == "SetAVTransportURI") valid = false; 200 to "ok"
            }).send("ctrl", "url", "title", true, true)
            fail("Revoked command must abort")
        } catch (expected: java.io.InterruptedIOException) { }
        assertEquals(listOf("Stop", "SetAVTransportURI"), calls)
    }
    @Test fun failuresPreserveFallbackAttemptsAndDiagnostic() {
        val calls = arrayListOf<String>()
        val result = sender(post = { _, _, action, _ -> calls.add(action); 501 to "rejected" })
            .send("ctrl", "url", "title", true, true)
        assertFalse(result.sent); assertEquals(4, calls.count { it == "SetAVTransportURI" })
        assertEquals(0, calls.count { it == "Play" }); assertEquals("SetAVTransportURI: rejected", result.detail)
    }
    @Test fun preparedMediaWithoutProxyDoesNotLeakDirectUrl() {
        val result = sender(proxy = { "" }, post = { _, _, _, _ -> fail(); 200 to "" })
            .send("ctrl", "private-url", "title", true, true)
        assertFalse(result.sent)
    }
    @Test fun newerControlTicketRevokesEarlierTicket() {
        val first = control.beginCommand(); assertTrue(control.isCurrentCommand(first))
        val second = control.beginCommand(); assertFalse(control.isCurrentCommand(first)); assertTrue(control.isCurrentCommand(second))
        control.cancelCommand(); assertFalse(control.isCurrentCommand(second))
    }
}
