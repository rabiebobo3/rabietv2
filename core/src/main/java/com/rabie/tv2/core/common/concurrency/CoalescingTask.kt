package com.rabie.tv2.core.common.concurrency

import java.util.concurrent.atomic.AtomicBoolean;
import com.rabie.tv2.domain.account.*

/**
 * A single active worker with a pending rerun, matching legacy cache-save scheduling.
 * Scheduling and work are injected; no Activity, Thread creation or Android ownership.
 */
class CoalescingTask(
    private val allowed: () -> Boolean,
    private val launch: (() -> Unit) -> Unit,
    private val action: () -> Unit
) {
    private val pending = AtomicBoolean(false)
    private val busy = AtomicBoolean(false)

    fun request() {
        if (!allowed()) return
        pending.set(true)
        if (!busy.compareAndSet(false, true)) return
        launch {
            try {
                do {
                    pending.set(false)
                    action()
                } while (pending.get())
            } finally {
                busy.set(false)
                if (pending.get()) request()
            }
        }
    }
}
