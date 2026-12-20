package com.rabie.tv2.domain.sources

import java.io.File;

/** Synchronous data boundary; presentation owns scheduling and lifecycle decisions. */
interface PlaylistDownloader {
    /** Caller owns and must delete returned file. Cancellation must throw on stale work. */
    fun download(url: String, checkCancelled: () -> Unit): File
}
