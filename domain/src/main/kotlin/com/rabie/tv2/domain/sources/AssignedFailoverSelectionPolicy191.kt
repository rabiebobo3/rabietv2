package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.model.ServerRecord

data class AssignedFailoverSelection191(
    val index: Int,
    val selectedServerId: String?,
    val shouldSwitch: Boolean
)

/** Resolves the active server against the subscriber-ordered failover list. */
object AssignedFailoverSelectionPolicy191 {
    fun select(orderedServers: List<ServerRecord>, activeServerId: String): AssignedFailoverSelection191 {
        if (orderedServers.isEmpty()) return AssignedFailoverSelection191(0, null, false)
        var activeIndex = -1
        for (index in orderedServers.indices) {
            if (orderedServers[index].id == activeServerId) activeIndex = index
        }
        if (activeIndex >= 0) return AssignedFailoverSelection191(activeIndex, activeServerId, false)
        return AssignedFailoverSelection191(0, orderedServers[0].id, true)
    }
}
