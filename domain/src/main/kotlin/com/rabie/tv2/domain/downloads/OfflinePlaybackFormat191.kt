package com.rabie.tv2.domain.downloads

/**
 * Pure-JVM offline playback time formatting and seek-bar progress calculation extracted from
 * OfflinePlayerPresentation191 (continuation 101).
 */
object OfflinePlaybackFormat191 {
    fun formatTime(ms: Long): String {
        val seconds = ms.coerceAtLeast(0L) / 1000L
        return if (seconds >= 3600L) {
            "%d:%02d:%02d".format(seconds / 3600L, seconds / 60L % 60L, seconds % 60L)
        } else {
            "%02d:%02d".format(seconds / 60L, seconds % 60L)
        }
    }

    fun progressPermille(positionMs: Long, durationMs: Long): Int =
        if (durationMs > 0L) (positionMs.coerceAtLeast(0L) * 1000L / durationMs).toInt().coerceIn(0, 1000) else 0
}
