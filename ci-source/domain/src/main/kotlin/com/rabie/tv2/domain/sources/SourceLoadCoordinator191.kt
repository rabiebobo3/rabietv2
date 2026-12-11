package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.model.ServerRecord;

/** Owns source dispatch and one-load-per-session admission; platform effects remain explicit ports. */
class SourceLoadCoordinator191(private val port: Port, private val dispatcher: SourceLoadDispatcher191) {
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
                    SourceLoadPlanner191.plan(port.kind(server), server)?.let(dispatcher::dispatch)
                    return
                }
            }
            port.noServer()
        } catch (error: Exception) { port.failed(error) }
    }
}
