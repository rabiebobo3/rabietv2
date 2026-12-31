package com.rabie.tv2.domain.failover

import com.rabie.tv2.domain.model.ServerRecord

/** Selects a locally persisted MAC target when failover activation has no usable URL yet. */
object FailoverTargetUrlPolicy191 {
    fun matchingBackup(target: ServerRecord, servers: Iterable<ServerRecord>): ServerRecord? {
        if (target.url.trim().isNotEmpty() || target.mac.trim().isEmpty()) return null
        return servers.firstOrNull { it.id == target.id }
    }
}
