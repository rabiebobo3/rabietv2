package com.rabie.tv2.domain.recovery

import com.rabie.tv2.domain.model.ServerRecord

/** Pure selection and URL rules for background live mirror/primary reachability probes. */
object LiveFailoverProbePolicy191 {
    data class MirrorSelection(
        val nextIndex: Int,
        val server: ServerRecord?,
        val probeUrl: String?
    )

    /**
     * Advances exactly one slot (including when it points at the active server or lacks a URL),
     * matching the existing round-robin heartbeat behavior. It intentionally does not scan ahead.
     */
    fun nextMirror(servers: List<ServerRecord>, activeServerId: String, currentIndex: Int, probeToken: Long): MirrorSelection? {
        if (servers.isEmpty()) return null
        val index = (currentIndex + 1) % servers.size
        val server = servers[index]
        if (server.id == activeServerId) return MirrorSelection(index, server, null)
        val url = server.url.trim()
        if (url.isEmpty()) return MirrorSelection(index, server, null)
        val separator = if (url.contains("?")) "&" else "?"
        return MirrorSelection(index, server, url + separator + "smart_race_" + probeToken)
    }

    /** Preserves the legacy preference for URL over MAC and case-insensitive http prefix check. */
    fun primaryProbeUrl(server: ServerRecord): String? {
        val address = server.url.takeIf { it.isNotEmpty() }
            ?: server.mac.takeIf { it.isNotEmpty() }
            ?: return null
        return if (address.startsWith("http", ignoreCase = true)) address else "http://$address"
    }
}
