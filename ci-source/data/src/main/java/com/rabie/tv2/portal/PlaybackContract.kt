package com.rabie.tv2.portal

import java.net.URI;
import java.util.Collections;

/** Destination-neutral result. Catalogue commands/IDs must never be sent as media URLs. */
enum class PlaybackDestination { LOCAL, CAST, DLNA }
enum class PortalMediaKind { LIVE, MOVIE, EPISODE }

data class SessionKey(val source: String, val api: String, val mac: String)
data class SessionLease(val key: SessionKey, val revision: Long)

class ResolvedMedia internal constructor(
    val lease: SessionLease,
    val selection: Long,
    val kind: PortalMediaKind,
    val url: String,
    headers: Map<String, String>,
    val expiresAt: Long,
    val rescue: Boolean
) {
    val headers: Map<String, String> = Collections.unmodifiableMap(LinkedHashMap(headers))
}

/** A resolver supplies media headers deliberately; API headers are not implicitly inherited.
 * Cookie/Bearer authorization across origins requires explicit adapter policy, not a copy-all.
 * This is a security boundary, not a claim about every Ultimate network stack. */
object MediaContract {
    private fun origin(url: String): Triple<String, String, Int>? = try {
        val u = URI(url)
        val scheme = u.scheme?.lowercase().orEmpty()
        if (scheme !in setOf("http", "https") || u.host.isNullOrEmpty() || u.rawUserInfo != null) null
        else Triple(scheme, u.host.lowercase(), if (u.port >= 0) u.port else if (scheme == "https") 443 else 80)
    } catch (_: Exception) { null }

    fun resolved(lease: SessionLease, selection: Long, kind: PortalMediaKind, url: String,
                 headers: Map<String, String>, expiresAt: Long, rescue: Boolean = false,
                 allowCredentialsForOrigin: (String) -> Boolean = { false }): ResolvedMedia {
        val actual = origin(url) ?: throw IllegalArgumentException("Not a resolved HTTP media URL")
        require(URI(url).host.lowercase() !in setOf("localhost", "127.0.0.1", "[::1]", "::1")) { "Unresolved loopback command" }
        val trusted = actual == origin(lease.key.api) || allowCredentialsForOrigin(url)
        val filtered = LinkedHashMap<String, String>()
        for ((name, value) in headers) {
            require(!name.contains('\r') && !name.contains('\n') && !value.contains('\r') && !value.contains('\n'))
            val k = name.lowercase()
            if (k in setOf("host", "range", "connection", "content-length")) continue
            if ((rescue || !trusted) && k in setOf("cookie", "authorization", "proxy-authorization")) continue
            if (rescue && k in setOf("referer", "x-user-agent")) continue
            filtered[name] = value
        }
        return ResolvedMedia(lease, selection, kind, url, filtered, expiresAt, rescue)
    }
}

/** A sink receives precisely the same resolved URL, headers and lease as every other sink.
 * Chromecast/DLNA adapters may relay these headers on the phone; this does not assume
 * a receiver can attach credentials itself. A new destination does not re-resolve the ID. */
fun interface PlaybackSink { fun accept(media: ResolvedMedia) }

class PlaybackHandoff(
    private val current: () -> SessionLease?,
    private val selection: () -> Long,
    private val now: () -> Long,
    private val sinks: Map<PlaybackDestination, PlaybackSink>
) {
    fun send(destination: PlaybackDestination, media: ResolvedMedia): Boolean {
        if (media.lease != current() || media.selection != selection() || now() >= media.expiresAt) return false
        val sink = sinks[destination] ?: return false
        sink.accept(media)
        return true
    }
}
