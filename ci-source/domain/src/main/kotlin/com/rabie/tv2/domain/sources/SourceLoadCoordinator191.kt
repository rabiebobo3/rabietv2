package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.model.ServerRecord;

/** Owns source dispatch and one-load-per-session admission; platform effects remain explicit ports. */
class SourceLoadCoordinator191(private val port: Port) {
    enum class Kind { PLAYLIST, LOCAL, XTREAM, MAC, UNKNOWN }
    interface Port {
        var forceReload: Boolean
        val loadedThisSession: Boolean
        val activeServerId: String
        fun servers(): List<ServerRecord>
        fun kind(server: ServerRecord): Kind
        fun modeAfterLoad()
        fun resetCatalogue()
        fun armWatchdog()
        fun playlist(url: String)
        fun local(path: String)
        fun xtream(url: String, username: String, password: String)
        fun mac(url: String)
        fun noServer()
        fun failed(error: Exception)
    }
    fun load() {
        try {
            if (!port.forceReload && port.loadedThisSession) { port.modeAfterLoad(); return }
            port.forceReload = false
            port.resetCatalogue()
            if (port.activeServerId.isNotEmpty()) {
                port.armWatchdog()
                for (server in port.servers()) if (server.id == port.activeServerId) {
                    when (port.kind(server)) {
                        Kind.PLAYLIST -> port.playlist(server.url)
                        Kind.LOCAL -> if (server.filePath != null && server.filePath.isNotEmpty()) port.local(server.filePath)
                        Kind.XTREAM -> port.xtream(server.url, server.username, server.password)
                        Kind.MAC -> port.mac(server.url + (if (server.url.contains("?")) "&" else "?") + "mac=" + server.mac)
                        Kind.UNKNOWN -> {}
                    }
                    return
                }
            }
            port.noServer()
        } catch (error: Exception) { port.failed(error) }
    }
}
