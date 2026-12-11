package com.rabie.tv2.domain.sources

import java.net.URI;

object StalkerPlaybackCommand {
    fun direct(command: String): String? {
        val clean = command.trim().removePrefix("ffmpeg ").trim()
        val uri = try { URI(clean) } catch (_: Exception) { return null }
        if (uri.scheme?.lowercase() !in setOf("http", "https")) return null
        val host = uri.host?.lowercase() ?: return null
        if (host in setOf("localhost", "127.0.0.1", "[::1]", "::1")) return null
        return clean
    }
}
