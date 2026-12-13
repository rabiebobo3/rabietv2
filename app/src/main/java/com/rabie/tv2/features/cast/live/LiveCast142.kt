package com.rabie.tv2.features.cast.live

import java.net.URI;
import com.rabie.tv2.core.memory.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.domain.sources.*
import com.rabie.tv2.presentation.adapters.*

/** Live-only URL planning; never changes the original URL or the player's state. */
object LiveCast142 {
    data class Source(val url: String, val mime: String)
    fun sources(url: String): List<Source> {
        val uri = try { URI(url) } catch (e: Exception) { return emptyList() }
        if (uri.scheme?.lowercase() !in listOf("http", "https") || uri.host.isNullOrEmpty()) return emptyList()
        val path = uri.rawPath ?: ""
        val out = ArrayList<Source>()
        // Xtream-style live endpoints commonly offer HLS. Keep signed query bytes unchanged.
        if (Regex("^/live/[^/]+/[^/]+/[^/]+\\.ts$", RegexOption.IGNORE_CASE).matches(path)) {
            val start = url.indexOf(path, url.indexOf("://") + 3)
            if (start >= 0) {
                val hls = url.substring(0, start) + path.dropLast(3) + ".m3u8" + url.substring(start + path.length)
                out.add(Source(hls, "application/x-mpegURL"))
            }
        }
        val mime = when {
            path.endsWith(".m3u8", true) -> "application/x-mpegURL"
            path.endsWith(".mpd", true) -> "application/dash+xml"
            path.endsWith(".mp4", true) -> "video/mp4"
            else -> "video/mp2t"
        }
        out.add(Source(url, mime))
        return out.distinctBy { it.url }
    }
}
