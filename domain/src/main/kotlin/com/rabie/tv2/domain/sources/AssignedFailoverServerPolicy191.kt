package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.model.ServerRecord

/** Orders locally resolved servers by the subscriber's assigned ID sequence. */
object AssignedFailoverServerPolicy191 {
    fun fromRemoteFields(id: String, fields: Map<String, *>): AssignedPanelServer191 {
        val rawType = fields["type"]?.toString() ?: "xtream"
        val rawUrl = fields["url"]?.toString() ?: ""
        val url = if (rawUrl.isEmpty() && fields["portal"] != null) fields["portal"].toString() else rawUrl
        val protocol = when (rawType) {
            "mac" -> AssignedPanelServer191.Protocol.MAC
            "m3u" -> AssignedPanelServer191.Protocol.M3U
            else -> AssignedPanelServer191.Protocol.XTREAM
        }
        return AssignedPanelServer191(
            remoteId = id,
            name = fields["name"]?.toString() ?: id,
            url = url,
            username = fields["username"]?.toString() ?: "",
            password = fields["password"]?.toString() ?: "",
            mac = fields["mac"]?.toString() ?: "",
            protocol = protocol
        )
    }

    fun parseIds(value: String): List<String> = value.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    fun idsCsv(ids: Iterable<String>): String = ids.joinToString(",")

    fun ordered(assignedIds: Iterable<String>, available: Iterable<ServerRecord>): List<ServerRecord> {
        val result = ArrayList<ServerRecord>()
        val servers = available.toList()
        for (id in assignedIds) {
            for (server in servers) {
                // Preserve the legacy reference/equality deduplication behavior.
                if (server.id == id && !result.contains(server)) result.add(server)
            }
        }
        return result
    }
}
