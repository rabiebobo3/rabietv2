package com.rabie.tv2.domain.sources

import java.io.File
import java.io.InterruptedIOException

/** Minimal lease surface required by the M3U transport workflow. */
interface M3uRequestLease191 {
    fun isCurrent(): Boolean
    fun attachCancellation(cancel: () -> Unit): Boolean
    fun complete()
}

/**
 * Owns the protocol-neutral asynchronous M3U download lifecycle.
 * Thread creation and callback dispatch are injected so this class stays Android-free.
 * A downloaded temporary file is transferred to onDownloaded only while the lease is current;
 * stale results are deleted here. The callback that accepts a file owns deleting it afterwards.
 */
class M3uRemoteDownloadRunner191 {
    fun start(
        url: String,
        request: M3uRequestLease191,
        downloader: CancellablePlaylistDownloader191,
        executeWorker: (() -> Unit) -> Unit,
        dispatchCallback: (() -> Unit) -> Unit,
        onDownloaded: (File) -> Unit,
        onFailed: (Exception) -> Unit
    ) {
        if (!request.isCurrent()) return

        // A worker/dispatcher is an injected boundary and may throw or invoke its task
        // more than once. Only the first terminal delivery is allowed to reach the UI.
        val terminal = java.util.concurrent.atomic.AtomicBoolean(false)
        val workerStarted = java.util.concurrent.atomic.AtomicBoolean(false)
        fun finishFailure(error: Exception) {
            if (!terminal.compareAndSet(false, true)) return
            val delivery = {
                try {
                    if (request.isCurrent()) onFailed(error)
                } finally {
                    request.complete()
                }
            }
            try { dispatchCallback(delivery) } catch (_: Exception) { request.complete() }
        }

        val worker = worker@{
            if (terminal.get() || !workerStarted.compareAndSet(false, true)) return@worker
            if (!request.attachCancellation { downloader.cancel() }) {
                request.complete()
                terminal.compareAndSet(false, true)
                return@worker
            }
            var downloaded: File? = null
            try {
                downloaded = downloader.download(url) {
                    if (!request.isCurrent()) throw InterruptedIOException("Cancelled")
                }
                val file = downloaded
                val delivery = {
                    if (!terminal.compareAndSet(false, true)) {
                        // A duplicate callback may race the accepted consumer. It must not
                        // delete the same file while that consumer is parsing it.
                        Unit
                    } else {
                        try {
                            if (request.isCurrent()) onDownloaded(file) else file.delete()
                        } catch (error: Exception) {
                            file.delete()
                            throw error
                        } finally {
                            request.complete()
                        }
                    }
                }
                try {
                    dispatchCallback(delivery)
                } catch (error: Exception) {
                    file.delete()
                    if (terminal.compareAndSet(false, true)) request.complete()
                }
            } catch (error: Exception) {
                downloaded?.delete()
                finishFailure(error)
            }
        }

        try {
            executeWorker(worker)
        } catch (error: Exception) {
            finishFailure(error)
        }
    }
}
