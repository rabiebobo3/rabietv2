package com.rabie.tv2.domain.sources

/** Server credentials resolved for one account's current control-panel assignment. */
data class AssignedPanelServer191(
    val remoteId: String,
    val name: String,
    val url: String,
    val username: String,
    val password: String,
    val mac: String,
    val protocol: Protocol
) {
    enum class Protocol { XTREAM, MAC, M3U }
}

/** Port for resolving account assignment; persistence and UI side effects remain caller-owned. */
fun interface AssignedPanelServerRepository191 {
    fun fetchAssigned(username: String, fallbackName: String): AssignedPanelServer191
}
