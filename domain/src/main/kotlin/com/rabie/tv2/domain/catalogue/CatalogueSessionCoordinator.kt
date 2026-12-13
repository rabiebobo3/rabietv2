package com.rabie.tv2.domain.catalogue

/** Presentation port: state/lifecycle, portal renewal, scheduling and UI belong to adapters. */
interface CatalogueSessionPort {
    fun valid(): Boolean
    fun ready(): Boolean
    fun reconnecting(): Boolean
    fun renew()
    fun resumeCatalogue()
    fun showWaiting()
    fun showTimeout()
    fun post(work: Runnable, delayMillis: Long)
    fun nowMillis(): Long
}

/**
 * Coordinates credential renewal only. Never loads/clears a catalogue itself.
 * Each request gets its own instance and validity predicate, preserving stale-request guards.
 */
class CatalogueSessionCoordinator(private val port: CatalogueSessionPort) {
    fun start() {
        val deadline = port.nowMillis() + 25000L
        if (!port.reconnecting()) {
            if (port.ready()) {
                resumeIfValid()
                return
            }
            port.renew()
        }
        port.showWaiting()
        val wait = object : Runnable {
            override fun run() {
                if (!port.valid()) return
                if (port.ready() && !port.reconnecting()) {
                    resumeIfValid()
                    return
                }
                if (port.nowMillis() >= deadline) {
                    port.showTimeout()
                    return
                }
                port.post(this, 400L)
            }
        }
        port.post(wait, 0L)
    }

    private fun resumeIfValid() {
        if (port.valid()) port.resumeCatalogue()
    }
}
