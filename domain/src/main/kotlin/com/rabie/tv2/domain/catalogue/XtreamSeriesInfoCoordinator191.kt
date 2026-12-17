package com.rabie.tv2.domain.catalogue

import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

/** Effects for loading one Xtream series detail response into the existing catalogue. */
interface XtreamSeriesInfoPort191 {
    fun showLoading()
    fun request(seriesId: String, success: (String?) -> Unit, error: (String?) -> Unit)
    fun isCurrent(): Boolean
    fun importEpisodes(response: String?)
    fun completed()
    fun failed(error: String?)
}

/**
 * Owns the request -> guarded import -> completion sequence for Xtream series details.
 * A process-wide ticket makes a newer series selection supersede every older coordinator
 * instance, while a per-request terminal gate accepts at most one transport callback.
 */
class XtreamSeriesInfoCoordinator191(private val port: XtreamSeriesInfoPort191) {
    @Volatile private var activeTicket: Long = 0L

    /** Also guard work posted for later UI execution. */
    fun isCurrent(): Boolean = activeTicket != 0L && activeTicket == nextTicket.get() && port.isCurrent()

    fun load(seriesId: String) {
        if (seriesId.isEmpty() || !port.isCurrent()) return

        val ticket = nextTicket.incrementAndGet()
        activeTicket = ticket
        val terminal = AtomicBoolean(false)
        fun current(): Boolean = ticket == nextTicket.get() && port.isCurrent()

        port.showLoading()
        try {
            port.request(seriesId, success = { response ->
                if (!terminal.compareAndSet(false, true) || !current()) return@request
                try {
                    port.importEpisodes(response)
                    if (current()) port.completed()
                } catch (failure: Exception) {
                    // Parsing/storage failures are terminal too; do not leave the loading UI
                    // active or report a successful catalogue completion after a partial import.
                    if (current()) port.failed(failure.message)
                }
            }, error = { message ->
                if (!terminal.compareAndSet(false, true) || !current()) return@request
                port.failed(message)
            })
        } catch (failure: Exception) {
            // A transport may invoke a callback synchronously and then throw. In that case
            // the callback already owns the terminal outcome and the dispatch exception
            // must not create a second failure notification.
            if (terminal.compareAndSet(false, true) && current()) {
                port.failed(failure.message)
            } else if (terminal.get()) {
                throw failure
            }
        }
    }

    private companion object {
        private val nextTicket = AtomicLong(0L)
    }
}
