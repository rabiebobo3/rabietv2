package com.rabie.tv2.domain.cast

import java.net.URI

/**
 * Pure-JVM Live Cast URL planning policy extracted from LiveCast142 (continuation 97).
 * Never changes the original URL or the player's state.
 */
object LiveCastUrlPlanner191 {
    data class PlannedSource(val url: String, val mime: String)

    fun sources(url: String): List<PlannedSource> {
        val uri = try { URI(url) } catch (e: Exception) { return emptyList() }
        if (uri.scheme?.lowercase() !in listOf("http", "https") || uri.host.isNullOrEmpty()) return emptyList()
        val path = uri.rawPath ?: ""
        val out = ArrayList<PlannedSource>()
        // Xtream-style live endpoints commonly offer HLS. Keep signed query bytes unchanged.
        if (Regex("^/live/[^/]+/[^/]+/[^/]+\\.ts$", RegexOption.IGNORE_CASE).matches(path)) {
            val start = url.indexOf(path, url.indexOf("://") + 3)
            if (start >= 0) {
                val hls = url.substring(0, start) + path.dropLast(3) + ".m3u8" + url.substring(start + path.length)
                out.add(PlannedSource(hls, "application/x-mpegURL"))
            }
        }
        val mime = when {
            path.endsWith(".m3u8", true) -> "application/x-mpegURL"
            path.endsWith(".mpd", true) -> "application/dash+xml"
            path.endsWith(".mp4", true) -> "video/mp4"
            else -> "video/mp2t"
        }
        out.add(PlannedSource(url, mime))
        return out.distinctBy { it.url }
    }
}
