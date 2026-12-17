package com.rabie.tv2.domain.sources

import java.util.concurrent.atomic.AtomicBoolean

/** Candidate traversal for a tree processor whose completion may be asynchronous. */
class StalkerSeriesTreeTraversal191 {
    fun <T> traverse(
        candidates: List<String>, startIndex: Int,
        isCurrent: () -> Boolean = { true },
        request: (String, (String) -> Unit, (String?) -> Unit) -> Unit,
        decode: (String) -> T?,
        process: (T, () -> Unit) -> Int,
        onLoaded: () -> Unit,
        onExhausted: () -> Unit
    ) {
        val terminal = AtomicBoolean(false)
        fun attempt(index: Int) {
            if (!isCurrent() || terminal.get()) return
            if (index >= candidates.size) {
                if (terminal.compareAndSet(false, true) && isCurrent()) onExhausted()
                return
            }
            val consumed = AtomicBoolean(false)
            fun advance() {
                if (consumed.compareAndSet(false, true) && isCurrent() && !terminal.get()) attempt(index + 1)
            }
            try {
                request(candidates[index], success@{ response ->
                    if (!consumed.compareAndSet(false, true) || !isCurrent() || terminal.get()) return@success
                    val data = decode(response)
                    if (data == null) { if (isCurrent()) attempt(index + 1); return@success }
                    val lock = Any()
                    // 0: processing, 1: accepted, 2: rejected; callback can race process return.
                    var state = 0
                    var pending = false
                    var delivered = false
                    val completion = {
                        val fire = synchronized(lock) {
                            when {
                                delivered || state == 2 -> false
                                state == 0 -> { pending = true; false }
                                else -> { delivered = true; true }
                            }
                        }
                        if (fire && isCurrent() && terminal.compareAndSet(false, true)) onLoaded()
                    }
                    val created = process(data, completion)
                    val fire = synchronized(lock) {
                        state = if (created > 0) 1 else 2
                        if (state == 1 && pending && !delivered) { delivered = true; true } else false
                    }
                    if (created <= 0) { if (isCurrent()) attempt(index + 1) }
                    else if (fire && isCurrent() && terminal.compareAndSet(false, true)) onLoaded()
                }, { advance() })
            } catch (failure: Exception) {
                // Dispatch errors may advance; a consumer exception must remain visible.
                if (consumed.compareAndSet(false, true)) {
                    if (isCurrent() && !terminal.get()) attempt(index + 1)
                } else throw failure
            }
        }
        attempt(startIndex)
    }
}
