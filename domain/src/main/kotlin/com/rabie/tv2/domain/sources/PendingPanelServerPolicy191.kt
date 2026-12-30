package com.rabie.tv2.domain.sources

/** Server details decoded from the legacy `pending_server` account payload. */
data class PendingPanelServer191(
    val name: String,
    val url: String,
    val username: String,
    val password: String,
    val mac: String,
    val protocol: Protocol
) {
    enum class Protocol { XTREAM, MAC, M3U }
}

/** Pure mapping policy for queued panel activations; JSON extraction remains adapter-owned. */
object PendingPanelServerPolicy191 {
    fun decode(
        type: String,
        name: String,
        url: String,
        portal: String,
        portalPresent: Boolean,
        username: String,
        password: String,
        mac: String
    ): PendingPanelServer191? {
        val protocol = when (type) {
            "xtream" -> PendingPanelServer191.Protocol.XTREAM
            "mac" -> PendingPanelServer191.Protocol.MAC
            else -> PendingPanelServer191.Protocol.M3U
        }
        val resolvedUrl = if (protocol == PendingPanelServer191.Protocol.MAC && url.isEmpty() && portalPresent) portal else url
        if (resolvedUrl.isEmpty()) return null
        return PendingPanelServer191(name, resolvedUrl, username, password, mac, protocol)
    }
}
