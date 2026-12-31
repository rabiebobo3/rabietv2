package com.rabie.tv2.domain.failover
/** Legacy alternative-server readiness wait; not an authentication or playback check. */
class FailoverReadinessPoller(
    private val port: Port,
    private val valid: () -> Boolean = { true },
    private val onFinished: () -> Unit = {},
    /** Runs a readiness side effect inside the caller's atomic ownership gate. */
    private val deliverIfCurrent: ((() -> Unit) -> Boolean) = { action ->
        if (valid()) { action(); true } else false
    }
) {
    interface Port {
        var busy: Boolean
        var silent: Boolean
        fun catalogueSize(): Int
        fun later(task: Runnable, delayMillis: Long)
        /** Removes a scheduled callback when its playback lease is superseded. */
        fun cancel(task: Runnable) {}
        fun replay(name: String, type: String, position: Long)
        fun next(reason: String)
    }

    private val monitor = Any()
    @Volatile private var cancelled = false
    private var pending: Runnable? = null
    private var finishNotified = false

    /** Cancels the currently queued callback; safe to call repeatedly and before start(). */
    fun cancel() {
        val task = synchronized(monitor) {
            if (cancelled) return
            cancelled = true
            pending.also { pending = null }
        }
        if (task != null) try { port.cancel(task) } catch (_: Exception) {}
        notifyFinished()
    }

    private fun notifyFinished() {
        val notify = synchronized(monitor) {
            if (finishNotified) false else { finishNotified = true; true }
        }
        if (notify) try { onFinished() } catch (_: Exception) {}
    }

    private fun schedule(task: Runnable, delayMillis: Long) {
        val accepted = synchronized(monitor) {
            if (cancelled) false else { pending = task; true }
        }
        if (accepted) {
            try {
                port.later(task, delayMillis)
                // Cancellation can race between publishing `pending` and the platform post.
                // Recheck after posting so that such a task is removed rather than leaked.
                val remove = synchronized(monitor) { cancelled || pending !== task }
                if (remove) try { port.cancel(task) } catch (_: Exception) {}
            } catch (error: Exception) { cancel(); throw error }
        }
    }

    /** Serializes explicit cancellation with the final ownership gate and its side effects. */
    private fun deliver(action: () -> Unit): Boolean = synchronized(monitor) {
        if (cancelled) false else deliverIfCurrent(action)
    }

    fun start(name: String, type: String, position: Long) {
        if (cancelled || !valid()) { cancel(); return }
        var waited = 0
        val poll = object : Runnable {
            override fun run() {
                synchronized(monitor) { if (pending === this) pending = null }
                if (cancelled || !valid()) { cancel(); return }
                var size = 0
                try { size = port.catalogueSize() } catch (_: Exception) {}
                if (cancelled || !valid()) { cancel(); return }
                if (size > 3) {
                    try {
                        val delivered = deliver {
                            port.busy = false
                            if (name.isNotEmpty()) port.replay(name, type, position)
                            // replay may synchronously start another activation and revoke this lease.
                            if (valid() && !port.busy) port.silent = false
                        }
                        if (!delivered) cancel()
                    } finally { notifyFinished() }
                } else if (waited >= 40) {
                    try {
                        val delivered = deliver {
                            port.busy = false
                            if (name.isNotEmpty()) {
                                if (port.silent) port.next("البديل لا يعطي محتوى")
                                else port.replay(name, type, position)
                            }
                            if (!port.busy) port.silent = false
                        }
                        if (!delivered) cancel()
                    } finally { notifyFinished() }
                } else {
                    waited++
                    schedule(this, 1000)
                }
            }
        }
        schedule(poll, 2500)
    }
}
