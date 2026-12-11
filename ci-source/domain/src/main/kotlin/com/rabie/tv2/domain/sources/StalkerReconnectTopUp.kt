package com.rabie.tv2.domain.sources

/** Reconnect continuation only; catalogue state and UI conditions stay at the adapter. */
class StalkerReconnectTopUp(private val port: Port) {
    interface Port {
        fun clearLinks()
        fun movies(done: () -> Unit)
        fun series(done: () -> Unit)
        fun ui(action: () -> Unit)
        fun refreshGroupsIfEmpty()
        fun save()
    }

    fun finish() {
        topUp191(port::clearLinks, port::movies, port::series, ::completed)
    }

    private fun completed() {
        port.ui {
            try {
                port.refreshGroupsIfEmpty()
                port.save()
            } catch (_: Exception) {}
        }
    }
    companion object {
        /**191 reconnect index top-up: separate late-read request and presentation callbacks. */
        /** Original191 reconnect publication policy, invoked inside caller's UI dispatch. */
        fun publishTopUp191(mode: () -> String, listReady: () -> Boolean,
                            adapterReady: () -> Boolean, empty: () -> Boolean,
                            markRebuild: () -> Unit, setMode: () -> Unit, save: () -> Unit) {
            try {
                if ((mode().equals("movie") || mode().equals("series")) && listReady() && adapterReady() && empty()) {
                    markRebuild(); setMode()
                }
                save()
            } catch (_: Exception) {}
        }
        fun topUp191(clear: () -> Unit, movies: (() -> Unit) -> Unit,
                     series: (() -> Unit) -> Unit, publish: () -> Unit) {
            try {
                clear()
                val topUp = Runnable {
                    try {
                        movies { publish() }
                        series { publish() }
                    } catch (_: Exception) {}
                }
                topUp.run()
            } catch (_: Exception) {}
        }
    }
}
