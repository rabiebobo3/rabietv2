package com.rabie.tv2.domain.sources

/** Owns the legacy 191 Stalker bootstrap request sequence without Android dependencies.
 * The caller supplies transport, token persistence, scheduling and terminal effects.
 * Retry order, timeouts and the final get_settings request intentionally match 191.
 */
class StalkerBootstrapCoordinator191(
    private val port: StalkerSessionPort,
    private val readToken: (String) -> String?,
    private val valid: () -> Boolean
) {
    fun start(base: String, mac: String, attempt: Int = 0) {
        if (!valid()) return
        if (attempt >= port.maxRetries) { if (valid()) port.failed(); return }
        val paths = listOf("/server/load.php", "/stalker_portal/server/load.php", "/portal.php", "/c/server/load.php", "/stalker_portal/c/server/load.php")
        val api = if (base.endsWith(".php")) StalkerApiUrl.endpoint(base) else base.trimEnd('/') + paths[attempt % paths.size]
        val retry = { if (valid()) port.later(500L) { start(base, mac, attempt + 1) } }
        requestOnce("$api?type=stb&action=handshake&token=&JsHttpRequest=1-xml", 5000, { response ->
            if (!valid()) return@requestOnce
            val token = try { readToken(response) } catch (_: Exception) { null }
            if (!valid()) return@requestOnce
            if (token.isNullOrEmpty()) retry() else {
                port.acceptToken(token)
                if (!valid()) return@requestOnce
                profile(base, mac, 0)
            }
        }, { retry() })
    }

    private fun profile(base: String, mac: String, attempt: Int) {
        if (!valid()) return
        val paths = listOf("/server/load.php", "/stalker_portal/server/load.php", "/portal.php")
        val url = base + paths[attempt % paths.size] + "?type=stb&action=get_profile&JsHttpRequest=1-xml"
        requestOnce(url, 300000, { if (valid()) settings(base, mac) }, {
            if (!valid()) return@requestOnce
            if (attempt < paths.lastIndex) profile(base, mac, attempt + 1) else settings(base, mac)
        })
    }

    private fun settings(base: String, mac: String) {
        if (!valid()) return
        val url = base + "/server/load.php?type=stb&action=get_settings&JsHttpRequest=1-xml"
        val complete = { if (valid()) port.complete(base, mac) }
        requestOnce(url, 300000, { complete() }, { complete() })
    }

    /** A transport must deliver at most one terminal outcome per request, even if a
     * cancellation/error race or a faulty adapter invokes both callbacks. */
    private fun requestOnce(
        url: String,
        timeoutMillis: Int,
        success: (String) -> Unit,
        error: () -> Unit
    ) {
        val delivered = java.util.concurrent.atomic.AtomicBoolean(false)
        port.request(url, timeoutMillis, { response ->
            if (delivered.compareAndSet(false, true) && valid()) success(response)
        }, {
            if (delivered.compareAndSet(false, true) && valid()) error()
        })
    }
}
