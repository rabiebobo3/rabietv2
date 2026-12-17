package com.rabie.tv2.domain.sources

import java.util.concurrent.atomic.AtomicBoolean

/** Owns one category response, retaining the transport and decoder supplied by the caller. */
object StalkerCategoryRequest191 {
    fun load(transport: TextRequestTransport, url: String, current: () -> Boolean,
             decode: (String) -> Unit, complete: () -> Unit) {
        val terminal = AtomicBoolean(false)
        if (!current()) return
        try {
            transport.get(url, response@{ response ->
                if (!current() || !terminal.compareAndSet(false, true)) return@response
                decode(response)
                if (current()) complete()
            }, {
                if (current() && terminal.compareAndSet(false, true)) complete()
            })
        } catch (error: Exception) {
            if (terminal.compareAndSet(false, true)) {
                if (current()) complete()
            } else throw error
        }
    }
}
