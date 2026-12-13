package com.rabie.tv2.features.cast.service

import java.util.concurrent.atomic.AtomicInteger
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.domain.account.*

/** Owns the process-wide Cast proxy request generation and its one-shot readiness callback. */
internal class CastProxySessionOwner191 {
    private val generation = AtomicInteger(0)
    @Volatile private var ready: ((String?, String?) -> Unit)? = null
    @Volatile var active: Boolean = false
        private set

    @Synchronized fun begin(callback: (String?, String?) -> Unit): Int {
        val ticket = generation.incrementAndGet()
        ready = callback
        return ticket
    }

    @Synchronized fun cancel(): Int {
        val ticket = generation.incrementAndGet()
        ready = null
        active = false
        return ticket
    }

    @Synchronized fun cancelIfCurrent(ticket: Int): Boolean {
        if (generation.get() != ticket) return false
        cancel()
        return true
    }

    @Synchronized fun isCurrent(ticket: Int): Boolean = generation.get() == ticket

    @Synchronized fun markActive(ticket: Int, value: Boolean): Boolean {
        if (generation.get() != ticket) return false
        active = value
        return true
    }

    @Synchronized fun complete(ticket: Int, url: String?, error: String?): Boolean {
        if (generation.get() != ticket) return false
        val callback = ready ?: return false
        ready = null
        callback.invoke(url, error)
        return true
    }

    /** A retiring Service instance may invalidate only the generation it actually owns. */
    @Synchronized fun retireIfCurrent(ticket: Int): Boolean = cancelIfCurrent(ticket)
}
