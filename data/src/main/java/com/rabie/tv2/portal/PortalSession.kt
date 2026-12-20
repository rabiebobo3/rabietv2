package com.rabie.tv2.portal

import java.net.URI;
import java.net.URLEncoder;

/** Explicit portal options retained across browsing/resolution. API UA is not player UA.
 * Evidence: Ultimate n6.a and tvstyle.onCreate/g8; no fabricated serial/signature fields. */
data class PortalOptions(
    val key: SessionKey,
    val portalRoot: String,
    val timezone: String,
    val apiUserAgentRequired: Boolean,
    val playerUserAgent: String = "Ultimate IPTV"
)

class SessionContext internal constructor(val options: PortalOptions, val lease: SessionLease, private val token: String) {
    internal fun tokenParameter(): String = URLEncoder.encode(token, "UTF-8")
    fun apiHeaders(): Map<String, String> = headers(true)
    fun mediaHeaders(): Map<String, String> = headers(false)
    private fun headers(api: Boolean): Map<String, String> {
        val h = linkedMapOf("Accept" to "*/*", "X-User-Agent" to "Model: MAG322; Link: Ethernet",
            "Referer" to options.portalRoot.trimEnd('/') + "/c/",
            "Cookie" to "mac=" + URLEncoder.encode(options.key.mac, "UTF-8") + "; stb_lang=en; timezone=" + options.timezone.replace("/", "%2F") + ";")
        if (!api) h["User-Agent"] = options.playerUserAgent
        else if (options.apiUserAgentRequired) h["User-Agent"] = "Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/533.3 (KHTML, like Gecko) MAG200 stbapp ver: 2 rev: 250 Safari/533.3"
        if (token.isNotEmpty()) h["Authorization"] = "Bearer $token"
        return h.toMap()
    }
    override fun toString(): String = "SessionContext(redacted, revision=${lease.revision})"
}

/** One owner for the accepted endpoint and credential revision. Never use Activity fields
 * to reconstruct a playback session independently in Cast/DLNA. */
class PortalSessionStore {
    private var revision = 0L
    private var context: SessionContext? = null
    @Synchronized fun activate(options: PortalOptions, token: String): SessionContext {
        val api = URI(options.key.api)
        require(api.scheme in setOf("http", "https") && !api.host.isNullOrEmpty() && api.rawQuery == null && api.rawFragment == null)
        val root = URI(options.portalRoot)
        require(root.scheme == api.scheme && root.host.equals(api.host, true) && root.port == api.port)
        return SessionContext(options, SessionLease(options.key, ++revision), token).also { context = it }
    }
    @Synchronized fun renew(expected: SessionLease, token: String): SessionContext? {
        val old = context ?: return null
        if (old.lease != expected || token.isBlank()) return null
        return SessionContext(old.options, SessionLease(old.lease.key, ++revision), token).also { context = it }
    }
    @Synchronized fun current(): SessionContext? = context
    @Synchronized fun invalidate() { revision++; context = null }
}
