package com.rabie.tv2.features.sources.stalker

import com.rabie.tv2.features.sources.binding.MainStalkerLiveGroupsScope191

import com.rabie.tv2.domain.sources.*;
import com.rabie.tv2.domain.sources.StalkerRequestCallbackOwner191
import com.rabie.tv2.features.catalogue.screen.*

/** Same group list and gallery, independent portal per-genre route. */
internal fun MainStalkerLiveGroupsScope191.openStalkerLiveGroup186(name: String) {
    //148 loads all live channels once; opening a group only displays that catalogue.
    showLoading(false)
    renderGallery("root")
}

/** Refresh only credentials at the accepted API, not the catalogue or UI. */
internal fun MainStalkerLiveGroupsScope191.renewStalkerLive186(valid: () -> Boolean, done: (Boolean) -> Unit) {
    // A stale caller must not retire a valid refresh from the currently active source.
    if (!valid()) return
    val refreshLease = liveGroupRefreshOwnership191.begin()
    val current = { valid() && liveGroupRefreshOwnership191.isCurrent(refreshLease) }
    if (!current()) return
    val api = stalkerApi9()
    val transport = stalkerTransportPort191().portalTransport(sourceRequests191.requestTag, 15000) {
        HashMap(stalkerSessionState.headers).also { it["Cookie"] = stalkerSessionState.cookie }
    }
    // A refresh can traverse handshake/profile/settings, but each wire request and
    // the overall refresh must have exactly one accepted terminal callback.
    val refreshTerminal = StalkerRequestCallbackOwner191()
    val port = object : StalkerSessionPort {
        override val maxRetries = 1
        override fun request(url: String, timeoutMillis: Int, success: (String) -> Unit, error: () -> Unit) {
            val requestTerminal = StalkerRequestCallbackOwner191()
            try {
                transport.get(url,
                    { response -> if (current() && requestTerminal.claim()) success(response) },
                    { if (current() && requestTerminal.claim()) error() })
            } catch (failure: RuntimeException) {
                // Do not turn an exception thrown by an already accepted callback
                // into a second transport failure callback.
                if (current() && requestTerminal.claim()) error() else throw failure
            }
        }
        override fun later(delayMillis: Long, action: () -> Unit) { uiTasks191.handler.postDelayed({ if (current()) action() }, delayMillis) }
        override fun acceptToken(token: String) {
            if (current()) { stalkerSessionState.token = token; stalkerSessionState.headers["Authorization"] = "Bearer $token"; clearLinkCache() }
        }
        override fun complete(base: String, mac: String) { if (current() && refreshTerminal.claim()) done(true) }
        override fun failed() { if (current() && refreshTerminal.claim()) done(false) }
    }
    StalkerSessionCoordinator(port, { stalkerSessionDataPort191().token(it) }, current).handshake(api, stalkerSessionState.mac, 0)
}
