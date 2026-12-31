package com.rabie.tv2.features.sources.servers

import com.rabie.tv2.domain.model.ServerRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveFailoverProbeCoordinator191Test {
    private class Host : LiveFailoverProbeHost191 {
        override val servers = listOf(server("primary", "https://primary.example/live"), server("mirror", "https://mirror.example/live"))
        override var activeServerId = "primary"
        override var failoverIndex = 0
        override var failoverBusy = false
        override var mirrorIndex = 0
        var leaseCurrent = true
        var open = true
        var probeUrl = ""
        var probeMethod = ""
        var connectTimeout = 0
        var readTimeout = 0
        var probeResult: ((Int?) -> Unit)? = null
        val ui = mutableListOf<Runnable>()
        val debug = mutableListOf<String>()
        val activations = mutableListOf<String>()

        override fun sourceLease(): () -> Boolean = { leaseCurrent }
        override fun probe(url: String, method: String, connectTimeoutMillis: Int, readTimeoutMillis: Int, result: (Int?) -> Unit) {
            probeUrl = url
            probeMethod = method
            connectTimeout = connectTimeoutMillis
            readTimeout = readTimeoutMillis
            probeResult = result
        }
        override fun postToUi(action: Runnable) { ui += action }
        override fun screenOpen(): Boolean = open
        override fun addDebug(message: String) { debug += message }
        override fun activatePrimary(reason: String) { activations += reason }
    }

    @Test fun mirrorRaceAdvancesOneSlotAndPublishesOnlyForCurrentSource() {
        val host = Host()
        LiveFailoverProbeCoordinator191(host).startMirrorRace()

        assertEquals(1, host.mirrorIndex)
        assertEquals("HEAD", host.probeMethod)
        assertEquals(5000, host.connectTimeout)
        assertEquals(5000, host.readTimeout)
        assertTrue(host.probeUrl.startsWith("https://mirror.example/live?smart_race_"))

        host.leaseCurrent = false
        host.probeResult?.invoke(204)
        host.ui.single().run()
        assertTrue(host.debug.isEmpty())
    }

    @Test fun primaryProbeUsesLegacyGetAndRequiresCurrentOpenScreen() {
        val host = Host().apply {
            activeServerId = "mirror"
            failoverIndex = 1
        }
        LiveFailoverProbeCoordinator191(host).tryReturnToPrimary()

        assertEquals("https://primary.example/live", host.probeUrl)
        assertEquals("GET", host.probeMethod)
        assertEquals(4000, host.connectTimeout)
        assertEquals(4000, host.readTimeout)

        host.probeResult?.invoke(200)
        assertEquals(1, host.ui.size)
        host.open = false
        host.ui.single().run()
        assertTrue(host.activations.isEmpty())
    }

    @Test fun primaryProbeActivatesWhenReachableAndCurrent() {
        val host = Host().apply {
            activeServerId = "mirror"
            failoverIndex = 1
        }
        LiveFailoverProbeCoordinator191(host).tryReturnToPrimary()
        host.probeResult?.invoke(204)
        host.ui.single().run()

        assertEquals(listOf("رجوع تلقائي للسيرفر الأساسي"), host.activations)
    }

    @Test fun primaryProbeDoesNotActivateOnFailureOrStaleSource() {
        val host = Host().apply {
            activeServerId = "mirror"
            failoverIndex = 1
        }
        val coordinator = LiveFailoverProbeCoordinator191(host)
        coordinator.tryReturnToPrimary()
        host.probeResult?.invoke(0)
        assertTrue(host.ui.isEmpty())

        coordinator.tryReturnToPrimary()
        host.leaseCurrent = false
        host.probeResult?.invoke(204)
        host.ui.single().run()
        assertTrue(host.activations.isEmpty())
    }

    private fun server(id: String, url: String) = ServerRecord().apply {
        this.id = id
        this.url = url
        this.name = id
    }
}
