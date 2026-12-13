package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.model.ServerRecord;

/** Selection only, no server activation/network/player ownership. Exceptions remain caller-owned. */
class FailoverTargetSelector<T : ServerRecord>(private val port: Port<T>) {
    interface Port<T : ServerRecord> {
        val busy: Boolean
        val servers: List<T>
        val activeId: String
        var silent: Boolean
        fun exhausted()
        fun retry(index: Int, label: String)
    }

    fun select(index: Int, label: String): T? {
        if (port.busy || index < 0 || index >= port.servers.size) return null
        val target = port.servers[index]
        port.silent = true
        val host = if (target.url != null) target.url.trim() else ""
        val mac = if (target.mac != null) target.mac.trim() else ""
        val file = if (target.filePath != null) target.filePath.trim() else ""
        if (host.isEmpty() && mac.isEmpty() && file.isEmpty()) {
            val next = index + 1
            if (next >= port.servers.size) {
                port.exhausted()
                return null
            }
            port.retry(next, label)
            return null
        }
        if (target.id.equals(port.activeId)) return null
        return target
    }
}
