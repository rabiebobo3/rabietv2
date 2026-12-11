package com.rabie.tv2.domain.sources

/** Legacy alternative-server readiness wait; not an authentication or playback check. */
class FailoverReadinessPoller(
    private val port: Port,
    private val valid: () -> Boolean = { true }
) {
    interface Port {
        var busy: Boolean
        var silent: Boolean
        fun catalogueSize(): Int
        fun later(task: Runnable, delayMillis: Long)
        fun replay(name: String, type: String, position: Long)
        fun next(reason: String)
    }

    fun start(name: String, type: String, position: Long) {
        if (!valid()) return
        var waited = 0
        val poll = object : Runnable {
            override fun run() {
                if (!valid()) return
                var size = 0
                try { size = port.catalogueSize() } catch (_: Exception) {}
                if (!valid()) return
                if (size > 3) {
                    port.busy = false
                    if (name.isNotEmpty()) port.replay(name, type, position)
                    if (!valid()) return
                    port.silent = false
                } else if (waited >= 40) {
                    port.busy = false
                    if (name.isNotEmpty()) {
                        if (port.silent) port.next("البديل لا يعطي محتوى")
                        else port.replay(name, type, position)
                    }
                    if (!valid()) return
                    if (!port.busy) port.silent = false
                } else {
                    waited++
                    port.later(this, 1000)
                }
            }
        }
        port.later(poll, 2500)
    }
}
