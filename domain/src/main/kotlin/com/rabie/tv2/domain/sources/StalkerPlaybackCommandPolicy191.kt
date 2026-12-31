package com.rabie.tv2.domain.sources

/** Legacy command classification shared by Stalker playback and failover adapters. */
object StalkerPlaybackCommandPolicy191 {
    /** Keep the historical case-sensitive prefix checks; provider strings are not normalized here. */
    fun isDirectPlaybackCommand(command: String?): Boolean =
        command != null && (
            command.startsWith("http") ||
                command.startsWith("ffmpeg") ||
                command.startsWith("rtmp") ||
                command.startsWith("mms")
            )

    /**
     * Resolve only the legacy failover fallback forms. An `ffmpeg ` prefix is stripped and its
     * remainder trimmed; plain `http` values are returned unchanged, as before.
     */
    fun failoverFallbackUrl(command: String?, fallbackUrl: String?): String? {
        var candidate = if (!command.isNullOrEmpty()) command else fallbackUrl.orEmpty()
        if (candidate.startsWith("ffmpeg ")) candidate = candidate.substring(7).trim()
        return candidate.takeIf { it.startsWith("http") }
    }
}
