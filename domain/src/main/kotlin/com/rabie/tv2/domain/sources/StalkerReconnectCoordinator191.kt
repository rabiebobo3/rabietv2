package com.rabie.tv2.domain.sources

/**
 * Owns the legacy 191 reconnect decision and ordered transition.
 * Android, endpoint parsing, cache effects and handshake dispatch remain caller supplied.
 * The guard order and exception behavior intentionally match StalkerSessionState191.reconnect191.
 */
class StalkerReconnectCoordinator191 {
    interface Port {
        val reconnectOnly: Boolean
        val basePath: String
        val token: String
        fun isStalkerServer(): Boolean
        fun clearToken()
        fun clearCache()
        fun prepareEndpoint(): StalkerPortalEndpoint.Endpoint?
        fun prepareReconnect(endpoint: StalkerPortalEndpoint.Endpoint)
        fun start(base: String, mac: String)
        fun clearReconnectOnly()
    }

    fun reconnect191(force: Boolean, port: Port) {
        try {
            if (!port.isStalkerServer()) return
            if (port.reconnectOnly) return
            if (!force && port.basePath.isNotEmpty() && port.token.isNotEmpty()) return
            if (force) {
                port.clearToken()
                port.clearCache()
            }
            val endpoint = port.prepareEndpoint() ?: return
            port.prepareReconnect(endpoint)
            port.start(endpoint.base, endpoint.mac)
        } catch (_: Exception) {
            port.clearReconnectOnly()
        }
    }
}
