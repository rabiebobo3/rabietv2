package com.rabie.tv2.domain.sources

import org.junit.Assert.*
import org.junit.Test

class StalkerBootstrapCoordinator191Test {
    private class Port : StalkerSessionPort {
        override val maxRetries = 3
        var valid = true
        val requests = mutableListOf<Pair<String, Int>>()
        val delayed = mutableListOf<() -> Unit>()
        var token = ""
        var completed = 0
        var failed = 0
        lateinit var success: (String) -> Unit
        lateinit var error: () -> Unit
        override fun request(url: String, timeoutMillis: Int, success: (String) -> Unit, error: () -> Unit) {
            requests += url to timeoutMillis; this.success = success; this.error = error
        }
        override fun later(delayMillis: Long, action: () -> Unit) { assertEquals(500L, delayMillis); delayed += action }
        override fun acceptToken(token: String) { this.token = token }
        override fun complete(base: String, mac: String) { completed++ }
        override fun failed() { failed++ }
    }

    @Test fun preservesLegacyHandshakeProfileSettingsOrderAndTimeouts() {
        val p = Port()
        StalkerBootstrapCoordinator191(p, { it }, { p.valid }).start("http://portal", "mac")
        assertTrue(p.requests.single().first.contains("/server/load.php?type=stb&action=handshake"))
        assertEquals(5000, p.requests[0].second)
        p.success("token")
        assertTrue(p.requests.last().first.contains("action=get_profile"))
        assertEquals(300000, p.requests.last().second)
        p.success("profile")
        assertTrue(p.requests.last().first.contains("action=get_settings"))
        p.error()
        assertEquals(1, p.completed)
        assertEquals("token", p.token)
    }

    @Test fun staleHandshakeResponseCannotDecodeOrMutateSession() {
        val p = Port(); var reads = 0
        StalkerBootstrapCoordinator191(p, { reads++; it }, { p.valid }).start("http://portal", "mac")
        p.valid = false; p.success("token")
        assertEquals(0, reads); assertEquals("", p.token); assertEquals(1, p.requests.size)
    }

    @Test fun handshakeRetryIsRetiredWhenSourceChanges() {
        val p = Port()
        StalkerBootstrapCoordinator191(p, { it }, { p.valid }).start("http://portal", "mac")
        p.error(); assertEquals(1, p.delayed.size)
        p.valid = false; p.delayed.single()()
        assertEquals(1, p.requests.size); assertEquals(0, p.failed)
    }


    @Test fun duplicateTransportTerminalCallbacksAdvanceEachBootstrapStageOnlyOnce() {
        val p = Port()
        StalkerBootstrapCoordinator191(p, { it }, { p.valid }).start("http://portal", "mac")
        val handshakeSuccess = p.success
        val handshakeError = p.error
        handshakeSuccess("token")
        handshakeError()
        assertEquals("only one profile request", 2, p.requests.size)

        val profileSuccess = p.success
        val profileError = p.error
        profileSuccess("profile")
        profileError()
        assertEquals("only one settings request", 3, p.requests.size)

        val settingsSuccess = p.success
        val settingsError = p.error
        settingsSuccess("settings")
        settingsError()
        assertEquals("completion is delivered once", 1, p.completed)
        assertEquals(0, p.failed)
    }

    @Test fun exhaustedHandshakeRetriesFailOnlyWhileCurrent() {
        val p = Port()
        val c = StalkerBootstrapCoordinator191(p, { "" }, { p.valid })
        c.start("http://portal", "mac", 3)
        assertEquals(1, p.failed)
        p.valid = false; c.start("http://portal", "mac", 3)
        assertEquals(1, p.failed)
    }
}
