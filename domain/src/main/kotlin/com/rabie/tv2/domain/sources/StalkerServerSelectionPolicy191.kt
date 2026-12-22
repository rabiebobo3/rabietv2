package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.model.ServerRecord

/** Source-server identity and protocol matching, independent of Android resources and UI state. */
object StalkerServerSelectionPolicy191 {
    /** Server type values remain supplied by the adapter because legacy storage uses localized labels. */
    fun isActiveStalkerServer(
        activeServerId: String,
        servers: Iterable<ServerRecord>,
        stalkerTypeLabel: String
    ): Boolean {
        if (activeServerId.isEmpty()) return false
        return servers.any { it.id == activeServerId && it.type == stalkerTypeLabel }
    }
}
