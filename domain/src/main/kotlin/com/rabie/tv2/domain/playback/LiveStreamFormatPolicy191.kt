package com.rabie.tv2.domain.playback

/** Chooses the legacy alternate transport extension for compatible live URLs. */
object LiveStreamFormatPolicy191 {
    fun alternateLiveUrl(url: String): String {
        val normalized = url.toLowerCase()
        if (!normalized.contains("/live/")) return url
        val hlsIndex = normalized.indexOf(".m3u8")
        if (hlsIndex >= 0) return url.substring(0, hlsIndex) + ".ts" + url.substring(hlsIndex + 5)
        val transportIndex = normalized.indexOf(".ts")
        if (transportIndex >= 0) return url.substring(0, transportIndex) + ".m3u8" + url.substring(transportIndex + 3)
        return url
    }
}
