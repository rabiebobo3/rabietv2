package com.rabie.tv2.domain.catalogue

/** Adapter-owned state lets outstanding legacy request callbacks keep their existing updates. */
interface CataloguePagePort {
    var done: Boolean
    var inFlight: Int
    var nextPage: Int
    var finished: Boolean
}

/** Same legacy dispatch/finalization policy, without HTTP, Activity or UI dependencies. */
class CataloguePageCoordinator(
    private val port: CataloguePagePort,
    private val window: Int,
    private val maxPages: Int,
    private val load: (Int) -> Unit,
    private val onFinished: () -> Unit
) {
    fun pump() {
        if (port.done) {
            finishIfReady()
            return
        }
        var launched = false
        while (port.inFlight < window && port.nextPage <= maxPages) {
            port.inFlight++
            val page = port.nextPage++
            load(page)
            launched = true
        }
        if (!launched) port.done = true
        finishIfReady()
    }

    fun finishIfReady() {
        if (!port.done || port.inFlight != 0 || port.finished) return
        port.finished = true
        onFinished()
    }
}

/** One catalogue lane. Reset revokes old request leases without replacing the existing counters.
 * nextPage starts at0, matching the original Activity; catalogue entrypoints set it to1. */
class CataloguePageState : CataloguePagePort {
    private var revision = Any()
    fun lease(): () -> Boolean { val captured = revision; return { revision === captured } }
    override var nextPage: Int = 0
    override var inFlight: Int = 0
    override var done: Boolean = false
    override var finished: Boolean = false

    /** Same ordered writes as the191 category/session entrypoints; not a new atomic reset. */
    fun reset191() {
        revision = Any()
        nextPage = 1
        inFlight = 0
        done = false
        finished = false
    }

    /** Update CURRENT fields; keep negative counts/repeated completion semantics unchanged. */
    fun complete191(stop: Boolean) {
        if (stop) done = true
        inFlight--
    }
}
