package com.rabie.tv2.features.sources.servers
import android.net.Uri
import android.widget.Toast
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.sources.SourceLoadCoordinator191
import com.rabie.tv2.domain.sources.SourceLoadDispatcher191
import com.rabie.tv2.features.catalogue.screen.setModeAfterLoad
import com.rabie.tv2.features.sources.binding.SourceLoadAdapter191Scope191
import com.rabie.tv2.features.sources.m3u.fetchM3U
import com.rabie.tv2.features.sources.m3u.parse
import com.rabie.tv2.features.sources.m3u.readLocalM3U
import com.rabie.tv2.features.sources.stalker.fetchStalkerMacPortal
import com.rabie.tv2.features.sources.xtream.fetchXtreamData
import com.rabie.tv2.R

/** Android/resource adapter. Protocol execution is bound independently from session policy. */
internal fun SourceLoadAdapter191Scope191.createSourceLoader191(): SourceLoadCoordinator191 {
    val screen = this
    val dispatcher = SourceLoadDispatcher191(
        playlist = { command -> screen.fetchM3U(command.url) },
        localFile = { command -> screen.readLocalM3U(Uri.parse(command.path)) },
        xtream = { command -> screen.fetchXtreamData(command.url, command.username, command.password) },
        stalker = { command -> screen.fetchStalkerMacPortal(command.portalUrl) }
    )
    return SourceLoadCoordinator191(object : SourceLoadCoordinator191.Port {
        override var forceReload: Boolean
            get() = screen.navigationState191.forceReload
            set(value) { screen.navigationState191.forceReload = value }
        override val loadedThisSession get() = screen.navigationState191.loadedThisSession
        override val activeServerId get() = screen.sourceRuntime191.activeServerId
        override fun servers(): List<ServerRecord> = screen.getServersList()
        override fun kind(server: ServerRecord): SourceLoadCoordinator191.Kind = when (server.type) {
            screen.getString(R.string.server_m3u), screen.getString(R.string.server_github) -> SourceLoadCoordinator191.Kind.PLAYLIST
            screen.getString(R.string.server_local) -> SourceLoadCoordinator191.Kind.LOCAL
            screen.getString(R.string.server_xtream) -> SourceLoadCoordinator191.Kind.XTREAM
            screen.getString(R.string.server_mac) -> SourceLoadCoordinator191.Kind.MAC
            else -> SourceLoadCoordinator191.Kind.UNKNOWN
        }
        override fun modeAfterLoad() = screen.setModeAfterLoad()
        override fun resetCatalogue() {
            screen.stalkerScreen191.pages.clear()
            screen.catalogueStore191.clearForLoad191()
            screen.xtreamSessionState191.clearCatalogue191()
        }
        override fun armWatchdog() {
            screen.smartPlayback191.watchdogArmed = true
            screen.smartPlayback191.watchdogT = System.currentTimeMillis()
            screen.smartPlayback191.m3uRetries = 0
        }
        override fun noServer() { Toast.makeText(screen, "لا يوجد سيرفر مفعّل — فعّل سيرفراً من الإعدادات أو سجّل دخولك", Toast.LENGTH_LONG).show() }
        override fun failed(error: Exception) { Toast.makeText(screen, "⚠️ خطأ في التحميل", Toast.LENGTH_SHORT).show() }
    }, dispatcher)
}
