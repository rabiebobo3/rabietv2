package com.rabie.tv2.domain.sources

import org.junit.Assert.*
import org.junit.Test

class StalkerReconnectCoordinator191Test {
    private class FakePort : StalkerReconnectCoordinator191.Port {
        override var reconnectOnly = false
        override var basePath = ""
        override var token = ""
        var server = true
        var endpoint: StalkerPortalEndpoint.Endpoint? = StalkerPortalEndpoint.Endpoint("http://portal", "portal", "00:11")
        var events = mutableListOf<String>()
        override fun isStalkerServer() = server.also { events += "server" }
        override fun clearToken() { token = ""; events += "token" }
        override fun clearCache() { events += "cache" }
        override fun prepareEndpoint() = endpoint.also { events += "prepare" }
        override fun prepareReconnect(endpoint: StalkerPortalEndpoint.Endpoint) { events += "configure:${endpoint.base}"; reconnectOnly = true }
        override fun start(base: String, mac: String) { events += "start:$base:$mac" }
        override fun clearReconnectOnly() { reconnectOnly = false; events += "reset" }
    }

    private val coordinator = StalkerReconnectCoordinator191()

    @Test fun nonStalkerDoesNothing() {
        val p = FakePort().apply { server = false }
        coordinator.reconnect191(true, p)
        assertEquals(listOf("server"), p.events)
    }

    @Test fun activeSessionSkipsUnlessForced() {
        val p = FakePort().apply { basePath = "http://old"; token = "token" }
        coordinator.reconnect191(false, p)
        assertEquals(listOf("server"), p.events)
        p.events.clear()
        coordinator.reconnect191(true, p)
        assertEquals(listOf("server", "token", "cache", "prepare", "configure:http://portal", "start:http://portal:00:11"), p.events)
    }

    @Test fun reconnectOnlyAndMissingEndpointStopBeforeDispatch() {
        val p = FakePort().apply { reconnectOnly = true }
        coordinator.reconnect191(true, p)
        assertEquals(listOf("server"), p.events)
        val q = FakePort().apply { endpoint = null }
        coordinator.reconnect191(false, q)
        assertEquals(listOf("server", "prepare"), q.events)
    }

    @Test fun preparationFailurePreservesLegacyReconnectFlagReset() {
        val p = FakePort().apply { reconnectOnly = true }
        // Force the exception after eligibility by making the server probe fail.
        p.server = true
        val broken = object : StalkerReconnectCoordinator191.Port by p {
            override val reconnectOnly: Boolean get() = false
            override fun isStalkerServer(): Boolean = throw IllegalStateException("legacy failure")
        }
        coordinator.reconnect191(false, broken)
        assertTrue(p.events.contains("reset"))
    }
}
