package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.model.ServerRecord

/** Legacy identity/label derivation for inline failover panel URLs; persistence stays Host-owned. */
data class InlinePanelServer191(val id: String, val name: String, val url: String)

object InlinePanelServerPolicy191 {
    fun fromUrl(raw: String): InlinePanelServer191? {
        if (!raw.contains("://")) return null
        val host = raw.replace("https://", "").replace("http://", "").split("/").first()
        val id = "panel_" + raw.hashCode().toString().replace("-", "n")
        return InlinePanelServer191(id = id, name = host, url = raw)
    }

    fun shouldPersist(existingServers: Iterable<ServerRecord>, candidateId: String): Boolean =
        existingServers.none { it.id == candidateId }

    fun mergeFailoverServers(
        currentServers: Iterable<ServerRecord>,
        storedServers: Iterable<ServerRecord>,
        candidateId: String
    ): List<ServerRecord> {
        val ordered = currentServers.toMutableList()
        for (server in storedServers) {
            if (server.id == candidateId && !ordered.contains(server)) ordered.add(server)
        }
        return ordered
    }
}
