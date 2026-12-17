package com.rabie.tv2.domain.sources

import java.io.File
import java.io.IOException
import org.junit.Assert.*
import org.junit.Test

class M3uRemoteDownloadRunner191Test {
    private class Lease(var current: Boolean = true) : M3uRequestLease191 {
        var completed = false
        var cancellation: (() -> Unit)? = null
        override fun isCurrent() = current
        override fun attachCancellation(cancel: () -> Unit): Boolean {
            if (!current) { cancel(); return false }
            cancellation = cancel
            return true
        }
        override fun complete() { completed = true }
    }

    @Test fun transfersCurrentDownloadAndCompletesLease() {
        val lease = Lease()
        val file = File.createTempFile("m3u-runner", ".m3u")
        var received: File? = null
        val callbacks = mutableListOf<() -> Unit>()
        M3uRemoteDownloadRunner191().start(
            "https://example.invalid/list.m3u", lease,
            object : CancellablePlaylistDownloader191 {
                override fun cancel() = Unit
                override fun download(url: String, checkCancelled: () -> Unit): File {
                    checkCancelled(); return file
                }
            },
            executeWorker = { it() }, dispatchCallback = { callbacks += it },
            onDownloaded = { received = it }, onFailed = { fail(it.toString()) }
        )
        assertEquals(1, callbacks.size)
        callbacks.single().invoke()
        assertSame(file, received)
        assertTrue(lease.completed)
        file.delete()
    }

    @Test fun staleDownloadIsDeletedWithoutPublishingResult() {
        val lease = Lease()
        val file = File.createTempFile("m3u-stale", ".m3u")
        val callbacks = mutableListOf<() -> Unit>()
        var published = false
        M3uRemoteDownloadRunner191().start(
            "https://example.invalid/list.m3u", lease,
            object : CancellablePlaylistDownloader191 {
                override fun cancel() = Unit
                override fun download(url: String, checkCancelled: () -> Unit) = file
            },
            executeWorker = { it() }, dispatchCallback = { callbacks += it },
            onDownloaded = { published = true }, onFailed = { fail(it.toString()) }
        )
        lease.current = false
        callbacks.single().invoke()
        assertFalse(published)
        assertFalse(file.exists())
        assertTrue(lease.completed)
    }

    @Test fun downloadFailureIsDispatchedAndLeaseIsCompleted() {
        val lease = Lease()
        val callbacks = mutableListOf<() -> Unit>()
        var failure: Exception? = null
        M3uRemoteDownloadRunner191().start(
            "https://example.invalid/list.m3u", lease,
            object : CancellablePlaylistDownloader191 {
                override fun cancel() = Unit
                override fun download(url: String, checkCancelled: () -> Unit): File = throw IOException("offline")
            },
            executeWorker = { it() }, dispatchCallback = { callbacks += it },
            onDownloaded = { fail("unexpected file") }, onFailed = { failure = it }
        )
        callbacks.single().invoke()
        assertEquals("offline", failure?.message)
        assertTrue(lease.completed)
    }

    @Test fun duplicateCallbackCannotDeliverOrCompleteTwice() {
        val lease = Lease()
        val file = File.createTempFile("m3u-duplicate", ".m3u")
        val callbacks = mutableListOf<() -> Unit>()
        var delivered = 0
        M3uRemoteDownloadRunner191().start(
            "https://example.invalid/list.m3u", lease,
            object : CancellablePlaylistDownloader191 {
                override fun cancel() = Unit
                override fun download(url: String, checkCancelled: () -> Unit) = file
            },
            executeWorker = { it() }, dispatchCallback = { callbacks += it },
            onDownloaded = { delivered++; it.delete() }, onFailed = { fail(it.toString()) }
        )
        callbacks.single().invoke()
        callbacks.single().invoke()
        assertEquals(1, delivered)
        assertTrue(lease.completed)
        assertFalse(file.exists())
    }

    @Test fun workerSubmissionFailureReleasesRequestAndDispatchesFailure() {
        val lease = Lease()
        var failure: Exception? = null
        M3uRemoteDownloadRunner191().start(
            "https://example.invalid/list.m3u", lease,
            object : CancellablePlaylistDownloader191 {
                override fun cancel() = Unit
                override fun download(url: String, checkCancelled: () -> Unit): File = error("must not run")
            },
            executeWorker = { throw IllegalStateException("executor rejected") },
            dispatchCallback = { it() },
            onDownloaded = { fail("unexpected") }, onFailed = { failure = it }
        )
        assertEquals("executor rejected", failure?.message)
        assertTrue(lease.completed)
    }

    @Test fun callbackDispatchFailureReleasesRequestAndDeletesDownloadedFile() {
        val lease = Lease()
        val file = File.createTempFile("m3u-dispatch-failure", ".m3u")
        M3uRemoteDownloadRunner191().start(
            "https://example.invalid/list.m3u", lease,
            object : CancellablePlaylistDownloader191 {
                override fun cancel() = Unit
                override fun download(url: String, checkCancelled: () -> Unit) = file
            },
            executeWorker = { it() }, dispatchCallback = { throw IllegalStateException("main looper rejected") },
            onDownloaded = { fail("must not be delivered") }, onFailed = { fail(it.toString()) }
        )
        assertTrue(lease.completed)
        assertFalse(file.exists())
    }

    @Test fun duplicateWorkerInvocationDoesNotStartSecondDownload() {
        val lease = Lease()
        val callbacks = mutableListOf<() -> Unit>()
        var downloads = 0
        M3uRemoteDownloadRunner191().start(
            "https://example.invalid/list.m3u", lease,
            object : CancellablePlaylistDownloader191 {
                override fun cancel() = Unit
                override fun download(url: String, checkCancelled: () -> Unit): File {
                    downloads++
                    return File.createTempFile("m3u-worker-once", ".m3u")
                }
            },
            executeWorker = { it(); it() }, dispatchCallback = { callbacks += it },
            onDownloaded = { it.delete() }, onFailed = { fail(it.toString()) }
        )
        assertEquals(1, downloads)
        callbacks.single().invoke()
        assertTrue(lease.completed)
    }

}
