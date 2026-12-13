package com.rabie.tv2.features.sources.stalker

import com.rabie.tv2.*
import com.rabie.tv2.domain.sources.*;
import com.rabie.tv2.features.catalogue.screen.clearLinkCache
import com.rabie.tv2.features.main.navigation.renderGallery
import com.rabie.tv2.features.main.ui.MainUi.showLoading
import com.rabie.tv2.features.sources.binding.MainStalkerLiveGroupsScope191

/** Same group list and gallery, independent portal per-genre route. */
internal fun MainStalkerLiveGroupsScope191.openStalkerLiveGroup186(name: String) {
    //148 loads all live channels once; opening a group only displays that catalogue.
    showLoading(false)
    renderGallery("root")
}

/** Refresh only credentials at the accepted API, not the catalogue or UI. */
internal fun MainStalkerLiveGroupsScope191.renewStalkerLive186(valid: () -> Boolean, done: (Boolean) -> Unit) {
    if (!valid()) return
    val api = stalkerApi9()
    val transport = stalkerDataPort191().transport(sourceRequests191.portalRequestQueue, sourceRequests191.requestTag, 15000) {
        HashMap(stalkerSessionState.headers).also { it["Cookie"] = stalkerSessionState.cookie }
    }
    val port = object : StalkerSessionPort {
        override val maxRetries = 1
        override fun request(url: String, timeoutMillis: Int, success: (String) -> Unit, error: () -> Unit) {
            transport.get(url, { if (valid()) success(it) }, { if (valid()) error() })
        }
        override fun later(delayMillis: Long, action: () -> Unit) { uiTasks191.handler.postDelayed({ if (valid()) action() }, delayMillis) }
        override fun acceptToken(token: String) {
            if (valid()) { stalkerSessionState.token = token; stalkerSessionState.headers["Authorization"] = "Bearer $token"; clearLinkCache() }
        }
        override fun complete(base: String, mac: String) { if (valid()) done(true) }
        override fun failed() { if (valid()) done(false) }
    }
    StalkerSessionCoordinator(port, { stalkerDataPort191().token(it) }, valid).handshake(api, stalkerSessionState.mac, 0)
}
