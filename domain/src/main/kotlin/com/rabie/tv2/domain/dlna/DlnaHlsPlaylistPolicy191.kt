package com.rabie.tv2.domain.dlna

import java.net.URI

/**
 * Pure-JVM HLS master-variant selection, relative segment resolution, and target-duration
 * parsing extracted from DlnaLiveStream191 (continuation 99).
 */
object DlnaHlsPlaylistPolicy191 {
    data class MediaPlaylist(
        val targetDurationSeconds: Int,
        val segments: List<String>,
        val ended: Boolean
    )

    fun resolveUrl(baseUrl: String, ref: String): String {
        if (ref.startsWith("http")) return ref
        val uri = URI(baseUrl)
        val base = uri.scheme + "://" + uri.host + if (uri.port > 0) ":" + uri.port else ""
        return if (ref.startsWith("/")) {
            base + ref
        } else {
            val path = uri.path ?: "/"
            base + path.substring(0, path.lastIndexOf('/') + 1) + ref
        }
    }

    fun selectVariant(playlistText: String, playlistUrl: String): String? {
        if (!playlistText.contains("#EXT-X-STREAM-INF")) return null
        var pending = false
        for (line in playlistText.split("\n")) {
            val trimmed = line.trim()
            if (trimmed.startsWith("#EXT-X-STREAM-INF")) {
                pending = true
            } else if (trimmed.isNotEmpty() && !trimmed.startsWith("#") && pending) {
                return resolveUrl(playlistUrl, trimmed)
            }
        }
        return ""
    }

    fun parseMediaSegments(
        playlistText: String,
        playlistUrl: String,
        seen: MutableSet<String>,
        onInvalidDuration: (Exception) -> Unit = {}
    ): MediaPlaylist {
        var target = 6
        val segments = ArrayList<String>()
        for (line in playlistText.split("\n")) {
            val trimmed = line.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                if (trimmed.startsWith("#EXT-X-TARGETDURATION:")) {
                    try {
                        target = trimmed.substring(22).trim().toIntOrNull() ?: 6
                    } catch (e: Exception) {
                        onInvalidDuration(e)
                    }
                }
                continue
            }
            if (seen.add(trimmed)) {
                segments.add(resolveUrl(playlistUrl, trimmed))
            }
        }
        return MediaPlaylist(target, segments, playlistText.contains("#EXT-X-ENDLIST"))
    }
}
