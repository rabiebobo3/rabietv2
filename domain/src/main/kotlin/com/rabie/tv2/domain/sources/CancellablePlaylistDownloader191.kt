package com.rabie.tv2.domain.sources

/** Cancellable M3U transport boundary; the request owner controls cancellation timing. */
interface CancellablePlaylistDownloader191 : PlaylistDownloader {
    fun cancel()
}
