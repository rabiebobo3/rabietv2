package com.rabie.tv2.domain.sources

import org.junit.Assert.*
import org.junit.Test

class XtreamLoginCoordinator191Test {
    private class Port : XtreamLoginPort191 {
        var isOnline = true
        var ready = true
        var current = true
        val events = mutableListOf<String>()
        var success: (() -> Unit)? = null
        var failure: ((String?) -> Unit)? = null
        override fun online() = isOnline
        override fun offline() { events += "offline" }
        override fun showLoading() { events += "loading" }
        override fun clearDebug() { events += "debug" }
        override fun configure() { events += "configure" }
        override fun credentialsReady() = ready
        override fun missingCredentials() { events += "missing" }
        override fun requestUserInfo(success: () -> Unit, error: (String?) -> Unit) {
            events += "auth"; this.success = success; failure = error
        }
        override fun isCurrent() = current
        override fun loadCatalogue() { events += "catalogue" }
        override fun failed(error: String?) { events += "failed:$error" }
    }

    @Test fun preservesOnlinePreflightAndAuthenticationOrder() {
        val port = Port()
        XtreamLoginCoordinator191(port).start()
        assertEquals(listOf("loading", "debug", "configure", "auth"), port.events)
        port.success!!.invoke()
        assertEquals("catalogue", port.events.last())
    }

    @Test fun offlineAndMissingCredentialsStopBeforeAuthentication() {
        val offline = Port().apply { isOnline = false }
        XtreamLoginCoordinator191(offline).start()
        assertEquals(listOf("offline"), offline.events)
        val missing = Port().apply { ready = false }
        XtreamLoginCoordinator191(missing).start()
        assertEquals(listOf("loading", "debug", "configure", "missing"), missing.events)
    }

    @Test fun staleAuthenticationCallbacksCannotLoadOrReportFailure() {
        val port = Port()
        XtreamLoginCoordinator191(port).start()
        port.current = false
        port.success!!.invoke()
        port.failure!!("expired")
        assertFalse(port.events.contains("catalogue"))
        assertFalse(port.events.contains("failed:expired"))
    }
    @Test fun duplicateLoginCallbacksHaveOneTerminalWinner() {
        val port = Port()
        XtreamLoginCoordinator191(port).start()
        port.success!!.invoke(); port.success!!.invoke(); port.failure!!.invoke("late")
        assertEquals(1, port.events.count { it == "catalogue" })
        assertFalse(port.events.contains("failed:late"))
    }

}
