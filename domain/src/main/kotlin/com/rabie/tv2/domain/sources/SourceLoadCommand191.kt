package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.model.ServerRecord

/**
 * Protocol-neutral description of one source load. This is deliberately a domain value:
 * it contains no Android, Volley, Activity, or UI callback references.
 */
sealed class SourceLoadCommand191 {
    data class Playlist(val url: String) : SourceLoadCommand191() {
        override fun toString() = "Playlist([redacted])"
    }
    data class LocalFile(val path: String) : SourceLoadCommand191() {
        override fun toString() = "LocalFile([redacted])"
    }
    data class Xtream(val url: String, val username: String, val password: String) : SourceLoadCommand191() {
        override fun toString() = "Xtream([redacted])"
    }
    data class Stalker(val portalUrl: String) : SourceLoadCommand191() {
        override fun toString() = "Stalker([redacted])"
    }
}

/** Converts the selected server record into an explicit protocol command without performing I/O. */
object SourceLoadPlanner191 {
    fun plan(kind: SourceLoadCoordinator191.Kind, server: ServerRecord): SourceLoadCommand191? =
        when (kind) {
            SourceLoadCoordinator191.Kind.PLAYLIST -> SourceLoadCommand191.Playlist(server.url)
            SourceLoadCoordinator191.Kind.LOCAL -> server.filePath
                .takeIf { it.isNotEmpty() }
                ?.let(SourceLoadCommand191::LocalFile)
            SourceLoadCoordinator191.Kind.XTREAM -> SourceLoadCommand191.Xtream(
                server.url, server.username, server.password
            )
            SourceLoadCoordinator191.Kind.MAC -> SourceLoadCommand191.Stalker(
                server.url + (if (server.url.contains("?")) "&" else "?") + "mac=" + server.mac
            )
            SourceLoadCoordinator191.Kind.UNKNOWN -> null
        }
}
