package com.rabie.tv2.domain.catalogue

import java.util.concurrent.atomic.AtomicBoolean
/** Screen adapter owns parsing targets, ready flags, saving and UI dispatch. */
interface XtreamCatalogueLoadPort {
    fun begin()
    fun fetch(action: String, success: (String?) -> Unit, error: (String?) -> Unit)
    fun categories(kind: String, response: String?)
    fun entries(kind: String, response: String?)
    fun ready(kind: String)
    fun liveFailed()
}

/** Keeps three independent category-then-entry pipelines and their existing launch order. */
class XtreamCatalogueLoader(
    private val port: XtreamCatalogueLoadPort,
    private val valid: () -> Boolean = { true }
) {
    // A loader instance represents one catalogue load. A second start must not
    // create a second set of category/entry requests for the same session.
    private val started = AtomicBoolean(false)
    companion object {
        /** Match the legacy completion boundary: live dispatches immediately; other lanes mark
         * ready synchronously, swallow only cache-save Exceptions, then schedule their UI work.
         * UI callbacks keep their own original validity checks, catches and queue ownership.
         */
        fun complete191(kind: String, liveReady: () -> Unit, markReady: (String) -> Unit,
            save: () -> Unit, scheduleRender: (String) -> Unit) {
            when (kind) {
                "live" -> liveReady()
                "movie" -> {
                    markReady("movie")
                    try { save() } catch (_: Exception) {}
                    scheduleRender("movie")
                }
                else -> {
                    markReady("series")
                    try { save() } catch (_: Exception) {}
                    scheduleRender("series")
                }
            }
        }
    }

    fun start(liveFirst: Boolean = false) {
        if (!valid() || !started.compareAndSet(false, true)) return
        port.begin()
        if (liveFirst) {
            startLane("live", "get_live_categories", "get_live_streams") {
                if (valid()) startLane("movie", "get_vod_categories", "get_vod_streams") {
                    if (valid()) startLane("series", "get_series_categories", "get_series")
                }
            }
        } else {
            startLane("live", "get_live_categories", "get_live_streams")
            startLane("movie", "get_vod_categories", "get_vod_streams")
            startLane("series", "get_series_categories", "get_series")
        }
    }

    /**
     * Each network operation has one terminal outcome. Some Volley adapters and
     * test doubles can race success/error or invoke a callback more than once;
     * only the first terminal callback is allowed to advance the lane.
     */
    private fun fetchOnce(
        action: String,
        success: (String?) -> Unit,
        error: (String?) -> Unit
    ) {
        val terminal = AtomicBoolean(false)
        val onSuccess: (String?) -> Unit = { response ->
            if (terminal.compareAndSet(false, true) && valid()) success(response)
        }
        val onError: (String?) -> Unit = { message ->
            if (terminal.compareAndSet(false, true) && valid()) error(message)
        }
        try {
            port.fetch(action, onSuccess, onError)
        } catch (failure: Exception) {
            // A synchronous dispatch failure is terminal too. If a callback
            // already claimed the terminal state, the exception came from its
            // consumer and must retain the caller's original failure semantics.
            if (!terminal.compareAndSet(false, true)) throw failure
            if (valid()) error(failure.message ?: failure.javaClass.simpleName)
        }
    }

    private fun startLane(kind: String, categoryAction: String, entryAction: String, done: () -> Unit = {}) {
        if (!valid()) return
        val failed: (String?) -> Unit = { if (valid()) { if (kind == "live") port.liveFailed() else done() } }
        fetchOnce(categoryAction, { categories ->
            if (valid()) {
                port.categories(kind, categories)
                if (valid()) {
                    fetchOnce(entryAction, { entries ->
                        if (valid()) {
                            port.entries(kind, entries)
                            if (valid()) { port.ready(kind); if (valid()) done() }
                        }
                    }, failed)
                }
            }
        }, failed)
    }
}
