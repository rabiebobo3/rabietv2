package com.rabie.tv2.domain.sources

import java.util.concurrent.atomic.AtomicInteger;
/** Load ordering only. UI dispatch, shared counters and catalogue ownership remain at the port. */
class StalkerContentCoordinator(
    private val port: Port,
    private val valid: () -> Boolean = { true }
) {
    private fun guarded(action: () -> Unit): () -> Unit = { if (valid()) action() }
    private fun once(action: () -> Unit): () -> Unit {
        val delivered = java.util.concurrent.atomic.AtomicBoolean(false)
        return { if (valid() && delivered.compareAndSet(false, true) && valid()) action() }
    }

    interface Port {
        val silent: Boolean
        var loaded: Boolean
        fun setPending(count: Int)
        fun decrementPending(): Int
        fun genres(base: String, done: () -> Unit)
        fun live(base: String, done: () -> Unit)
        fun movies(base: String, done: () -> Unit)
        fun series(base: String, done: () -> Unit)
        fun ui(action: () -> Unit)
        fun post(action: () -> Unit)
        fun later(delay: Long, action: () -> Unit)
        fun hideLoading()
        fun save()
        fun setMode()
        fun cleanNames()
        fun totalGroups(): Int
        fun liveItems(): Int
        /** True only when the full snapshot completed successfully, if used for caching. */
        fun liveSnapshotComplete(): Boolean = true
        fun stage(index: Int)
        fun emptyNotice()
        fun failover()
    }
    fun load(base: String) {
        if (!valid()) return
        if (port.silent) {
            port.setPending(1)
            if (valid()) port.genres(base, once { if (valid()) port.live(base, once {
                if (valid()) port.ui(guarded {
                    try {
                        if (port.decrementPending() == 0) {
                            port.hideLoading()
                            try { port.save() } catch (_: Exception) {}
                            port.loaded = true
                            port.setMode()
                        }
                    } catch (_: Exception) {}
                })
                if (valid()) port.later(1500, guarded {
                    try { port.save() } catch (_: Exception) {}
                    if (valid()) port.movies(base, once { if (valid()) port.post(guarded {
                        try { port.save() } catch (_: Exception) {}
                        if (valid()) port.series(base, once { try { port.save() } catch (_: Exception) {} })
                    }) })
                })
            }) })
            return
        }
        val stage = AtomicInteger(0)
        port.setPending(3)
        val complete = {
            if (valid()) port.ui(guarded {
                try {
                    val index = stage.getAndIncrement()
                    if (index < 3) port.stage(index)
                } catch (_: Exception) {}
                try {
                    if (port.decrementPending() == 0) {
                        val total = port.totalGroups()
                        port.hideLoading()
                        if (total > 0) {
                            port.cleanNames()
                            port.save()
                            port.loaded = true
                            port.setMode()
                        } else {
                            if (!port.silent) port.emptyNotice()
                            port.failover()
                        }
                    }
                } catch (_: Exception) {}
            })
        }
        if (valid()) port.genres(base, once { if (valid()) port.live(base, once {
            try { port.save() } catch (_: Exception) {}
            try {
                val count = port.liveItems()
                if (count > 0 && !port.loaded) {
                    port.loaded = true
                    if (valid()) port.ui(guarded { try { port.hideLoading() } catch (_: Exception) {} })
                    port.setMode()
                }
            } catch (_: Exception) {}
            complete()
            if (valid()) port.movies(base, once {
                try { port.save() } catch (_: Exception) {}
                complete()
                if (valid()) port.series(base, once { complete() })
            })
        }) })
    }
}
