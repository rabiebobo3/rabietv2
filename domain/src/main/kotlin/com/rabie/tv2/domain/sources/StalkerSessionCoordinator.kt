package com.rabie.tv2.domain.sources
interface StalkerSessionPort {
    val maxRetries: Int
    fun request(url: String, timeoutMillis: Int, success: (String) -> Unit, error: () -> Unit)
    fun later(delayMillis: Long, action: () -> Unit)
    fun acceptToken(token: String)
    fun acceptEndpoint(api: String) {}
    fun complete(base: String, mac: String)
    fun failed()
}

class StalkerSessionCoordinator(
    private val port: StalkerSessionPort,
    private val readToken: (String) -> String?,
    private val valid: () -> Boolean
) {
    constructor(port: StalkerSessionPort, readToken: (String) -> String?) : this(port, readToken, { true })
    fun handshake(base: String, mac: String, attempt: Int) {
        if (!valid()) return
        val paths = listOf("/server/load.php", "/stalker_portal/server/load.php", "/portal.php", "/c/server/load.php", "/stalker_portal/c/server/load.php")
        if (attempt >= port.maxRetries) { port.failed(); return }
        val api = if (base.endsWith(".php")) StalkerApiUrl.endpoint(base) else base.trimEnd('/') + paths[attempt % paths.size]
        fun retry() { if (valid()) port.later(500L) { handshake(base, mac, attempt + 1) } }
        port.request(api + "?type=stb&action=handshake&token=&JsHttpRequest=1-xml", 15000, { response ->
            if (!valid()) return@request
            val token = try { readToken(response) } catch (_: Exception) { null }
            if (!valid()) return@request
            if (token.isNullOrBlank()) retry() else {
                port.acceptToken(token); port.acceptEndpoint(api); profileAt(base, api, mac, 0)
            }
        }, { retry() })
    }
    fun profile(base: String, mac: String, attempt: Int) = profileAt(base, StalkerApiUrl.endpoint(base), mac, attempt)
    private fun profileAt(base: String, api: String, mac: String, attempt: Int) {
        if (!valid()) return
        port.request(api + "?type=stb&action=get_profile&JsHttpRequest=1-xml", 15000,
            { if (valid()) settingsAt(base, api, mac) }, {
                if (valid()) {
                    if (attempt == 0) port.later(500L) { profileAt(base, api, mac, 1) } else port.failed()
                }
            })
    }
    fun settings(base: String, mac: String) = settingsAt(base, StalkerApiUrl.endpoint(base), mac)
    private fun settingsAt(base: String, api: String, mac: String) {
        if (!valid()) return
        val done = { if (valid()) port.complete(base, mac) }
        port.request(api + "?type=account_info&action=get_main_info&JsHttpRequest=1-xml", 15000, { done() }, { done() })
    }

}

/** Actual191 per-screen session state and transition owner. No new normalization, revision or lifecycle policy.
 * Effects are caller supplied; pending callbacks and lazy Volley headers read CURRENT mutable values.
 * Do not make this a data class: generated credential-bearing toString/copy are not wanted.
 */
class StalkerSessionState191 {
    var maxRetries: Int = 3
    var pendingContent: java.util.concurrent.atomic.AtomicInteger = java.util.concurrent.atomic.AtomicInteger(0)
    var acceptedApi: String = ""
    var apiServer: String = ""
    var apiRoot: String = ""
    var apiMac: String = ""
    var catalogueHealthy: Boolean = true
    var catalogueComplete: Boolean = false
    var cataloguePartial: Boolean = false

        fun bootstrap191(online: () -> Boolean, offline: () -> Unit,
            loading: () -> Unit, clearDebug: () -> Unit,
            prepare: () -> StalkerPortalEndpoint.Endpoint, invalid: (Exception) -> Unit, connect: (String, String) -> Unit,
            retireSource: () -> Unit, resetPages: () -> Unit) {
            clearAcceptedEndpoint191()
            retireSource()
            resetCatalogueHealth191()
            resetPages()
            if (!online()) { offline(); return }
            loading()
            clearCredentials191()
            clearDebug()
            val endpoint = try { prepare() } catch (e: Exception) { invalid(e); return }
            prepareInitial191(endpoint.base, endpoint.mac, endpoint.host)
            connect(endpoint.base, endpoint.mac)
        }
        fun profile191(base: String, attempt: Int,
            request: (String, (String) -> Unit, () -> Unit) -> Unit,
            settings: () -> Unit) {
            var paths: MutableList<String>? = arrayListOf(      "/server/load.php"      ,       "/stalker_portal/server/load.php"      ,       "/portal.php"      ); var profileUrl: String = base + paths!![attempt % paths!!.size] +       "?type=stb&action=get_profile&JsHttpRequest=1-xml"      ; request(profileUrl, { settings() }, {
                if (attempt < paths!!.size - 1) profile191(base, attempt + 1, request, settings) else settings()
            })
        }

        fun handshake191(base: String, attempt: Int,
            request: (String, (String) -> Unit, () -> Unit) -> Unit,
            readToken: (String) -> String?,
            requestSession: (String, (String) -> Unit, () -> Unit) -> Unit,
            finishReconnect: () -> Unit, content: () -> Unit,
            later: (Long, () -> Unit) -> Unit, failed: () -> Unit) {
            val retry = { later(500L) { handshake191(base, attempt + 1, request, readToken, requestSession, finishReconnect, content, later, failed) } }
            if (attempt >= maxRetries) { failed(); return }
            var paths: MutableList<String>? = arrayListOf(      "/server/load.php"      ,       "/stalker_portal/server/load.php"      ,       "/portal.php"      ,       "/c/server/load.php"      ,       "/stalker_portal/c/server/load.php"      ); var handshakeUrl: String = base + paths!![attempt % paths!!.size] +       "?type=stb&action=handshake&token=&JsHttpRequest=1-xml"      ; request(handshakeUrl, { response ->
                try {
                    val token = readToken(response)
                    if (token != null && !token.isEmpty()) { acceptToken191(token); profile191(base, 0, requestSession) { settings191(base, requestSession, finishReconnect, content) } }
                    else retry()
                } catch (_: Exception) { retry() }
            }, { retry() })
        }

    /** Read CURRENT reconnect flag on either response; preserve clear-before-finish and no catch. */
    fun settings191(base: String,
            request: (String, (String) -> Unit, () -> Unit) -> Unit,
            finishReconnect: () -> Unit, content: () -> Unit) {
        val settingsUrl = base + "/server/load.php?type=stb&action=get_settings&JsHttpRequest=1-xml"
        val complete = {
            if (reconnectOnly) { reconnectOnly = false; finishReconnect() }
            else content()
        }
        request(settingsUrl, { complete() }, { complete() })
    }

    /** Compatibility adapter retained for existing callers and regression suites; policy is Domain-owned. */
    fun reconnect191(force: Boolean, isServer: () -> Boolean,
                     clearCache: () -> Unit, prepare: () -> StalkerPortalEndpoint.Endpoint?,
                     start: (String, String) -> Unit) {
        StalkerReconnectCoordinator191().reconnect191(force, object : StalkerReconnectCoordinator191.Port {
            override val reconnectOnly: Boolean get() = this@StalkerSessionState191.reconnectOnly
            override val basePath: String get() = this@StalkerSessionState191.basePath
            override val token: String get() = this@StalkerSessionState191.token
            override fun isStalkerServer(): Boolean = isServer()
            override fun clearToken() { this@StalkerSessionState191.token = "" }
            override fun clearCache() = clearCache.invoke()
            override fun prepareEndpoint(): StalkerPortalEndpoint.Endpoint? = prepare()
            override fun prepareReconnect(endpoint: StalkerPortalEndpoint.Endpoint) {
                prepareReconnect191(endpoint.base, endpoint.mac, endpoint.host)
            }
            override fun start(base: String, mac: String) = start.invoke(base, mac)
            override fun clearReconnectOnly() { this@StalkerSessionState191.reconnectOnly = false }
        })
    }

    /** Resolve current accepted identity, retaining short-circuit ordering and live server read. */
    fun api191(base: String?, activeServer: () -> String): String =
        if (apiServer == activeServer() && apiRoot == base && apiMac == mac && acceptedApi.isNotEmpty())
            acceptedApi else StalkerApiUrl.endpoint(base)

    /** Retire prior endpoint identity only; callers retain host cancellation/order. */
    fun clearAcceptedEndpoint191() {
        acceptedApi = ""; apiServer = ""; apiRoot = ""; apiMac = ""
    }

    /** Original191 catalogue flags only; no collection/page/lifecycle reset. */
    fun resetCatalogueHealth191() {
        catalogueHealthy = true; cataloguePartial = false; catalogueComplete = false
    }

    var token: String = ""
    var cookie: String = ""
    var headers: MutableMap<String, String> = HashMap<String, String>()
    var basePath: String = ""
    var mac: String = ""
    var reconnectOnly: Boolean = false

    /** Initial setup only: no extra clear and no reconnect flag policy. */
    fun prepareInitial191(base: String, address: String, host: String?) {
        configureEndpoint191(base, address)
        configureHeaders191(host, base)
    }

    /** Reconnect-only ordered transition; intentionally no rollback on failed header writes. */
    fun prepareReconnect191(base: String, address: String, host: String?) {
        configureEndpoint191(base, address)
        headers.clear()
        configureHeaders191(host, base)
        reconnectOnly = true
    }

    /** Original191 endpoint writes in order, without credential/header reset or normalization. */
    fun configureEndpoint191(base: String, address: String) {
        basePath = base
        mac = address
        cookie = "mac=" + address + "; stb_lang=ar; timezone=Europe/London"
    }

    /** Original191 ordered header writes only; clearing remains the caller's distinct policy. */
    fun configureHeaders191(host: String?, base: String) {
        headers.put(      "User-Agent"      ,       "Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/534.12 (KHTML, like Gecko) Safari/534.12"      ); headers.put(      "Accept"      ,       "*/*"      ); headers.put(      "Accept-Language"      ,       "ar,en;q=0.9"      ); headers.put(      "X-User-Agent"      ,       "Model: MAG250; Link: WiFi"      ); headers.put(      "Host"      , host!!); headers.put(      "Referer"      , base +       "/"      )
    }

    /** Original191 successful handshake writes, in order; caller still validates and owns retries. */
    fun acceptToken191(value: String) {
        token = value
        headers.put("Authorization", "Bearer " + value)
    }

    /** Fresh request-use snapshot; read cookie AFTER copying current headers, not at dispatch. */
    fun requestHeaders191(): MutableMap<String, String> =
        HashMap(headers).also { it["Cookie"] = cookie }

    /** Refresh-only shallow snapshot, kept in a closure rather than a credential-bearing data class.
     * Restore into CURRENT headers with the original ordered writes and no catch or rollback.
     * Reconnect flags, health and pending counters are intentionally not included.
     */
    fun captureRefreshRollback191(): () -> Unit {
        val oldApi = acceptedApi; val oldApiRoot = apiRoot; val oldApiServer = apiServer; val oldApiMac = apiMac
        val oldToken = token; val oldCookie = cookie; val oldBase = basePath; val oldMac = mac; val oldHeaders = HashMap(headers)
        return {
            acceptedApi = oldApi; apiRoot = oldApiRoot; apiServer = oldApiServer; apiMac = oldApiMac
            token = oldToken; cookie = oldCookie; basePath = oldBase; mac = oldMac; headers.clear(); headers.putAll(oldHeaders)
        }
    }

    /** Original191 bootstrap reset only; do not reset base/MAC/reconnect flags or replace headers. */
    fun clearCredentials191() {
        token = ""
        cookie = ""
        headers.clear()
    }
}
