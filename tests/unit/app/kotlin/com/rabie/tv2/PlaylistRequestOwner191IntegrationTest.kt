package com.rabie.tv2
import com.rabie.tv2.di.composition.main.MainScreenComposition191

import com.rabie.tv2.domain.sources.PlaylistRequestOwner191
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import com.rabie.tv2.features.login.*
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.data.sources.m3u.HttpPlaylistDownloader
import com.rabie.tv2.domain.sources.SourceCancellation191
import com.rabie.tv2.features.sources.m3u.*

/** Exercises the same owner + downloader composition used by MainM3u.fetchM3U. */
class PlaylistRequestOwner191IntegrationTest {
    private class BlockingConnection(private val input: java.io.InputStream) : java.net.HttpURLConnection(java.net.URL("http://fixture/")) {
        @Volatile var disconnected = false
        override fun getResponseCode() = 200
        override fun getInputStream() = input
        override fun disconnect() { disconnected = true; try { input.close() } catch (_: Exception) {} }
        override fun usingProxy() = false
        override fun connect() {}
    }

    @Test fun replacementCancelsOldDownloadButOldWorkerCannotCancelNewOwner() {
        val dir = Files.createTempDirectory("m3u-owner-integration").toFile()
        val owner = PlaylistRequestOwner191(); val generation = AtomicInteger(1)
        val oldReading = CountDownLatch(1); val oldClosed = CountDownLatch(1); val releaseOld = CountDownLatch(1)
        val oldInput = object : java.io.InputStream() {
            override fun read(): Int { oldReading.countDown(); releaseOld.await(); return -1 }
            override fun close() { releaseOld.countDown(); oldClosed.countDown() }
        }
        val oldConnection = BlockingConnection(oldInput)
        val oldRequest = owner.begin(1, generation::get) { true }
        val oldDownloader = com.rabie.tv2.data.sources.m3u.HttpPlaylistDownloader(dir, { oldConnection })
        assertTrue(oldRequest.attachCancellation { oldDownloader.cancel() })
        val executor = Executors.newSingleThreadExecutor()
        val oldFuture = executor.submit<File> { oldDownloader.download("http://fixture/old") { if (!oldRequest.isCurrent()) throw java.io.InterruptedIOException("stale") } }
        try {
            assertTrue(oldReading.await(2, TimeUnit.SECONDS))
            generation.set(2)
            val newRequest = owner.begin(2, generation::get) { true }
            assertTrue(oldClosed.await(2, TimeUnit.SECONDS))
            val newCancelled = AtomicInteger()
            assertTrue(newRequest.attachCancellation { newCancelled.incrementAndGet() })
            try { oldFuture.get(2, TimeUnit.SECONDS); fail("old read must terminate") } catch (_: ExecutionException) { }
            oldRequest.complete()
            assertTrue(newRequest.isCurrent())
            assertEquals(0, newCancelled.get())
            owner.cancelCurrent()
            assertEquals(1, newCancelled.get())
        } finally {
            owner.cancelCurrent(); executor.shutdownNow(); dir.deleteRecursively()
        }
    }

    private fun productionFile(relative: String): File {
        val roots = listOf("../feature/src/main/java", "feature/src/main/java", "../app/src/main/java", "app/src/main/java", "src/main/java")
        return roots.asSequence().map { File(it, "com/rabie/tv2/$relative") }.firstOrNull { it.isFile }
            ?: File(roots[1], "com/rabie/tv2/$relative")
    }

    @Test fun productionFetchAndSourceCancellationUseTheSameOwner() {
        val fetch = productionFile("features/sources/m3u/MainM3u.kt").readText()
        val activity = productionFile("features/main/MainActivity.kt").readText()
        assertTrue(fetch.contains("sourceRequests191.coordinator.beginM3uPlaylist"))
        assertTrue(fetch.contains("request.attachCancellation"))
        assertTrue(fetch.contains("request.isCurrent()"))
        assertTrue(fetch.contains("request.complete()"))
        val wiring = productionFile("features/sources/runtime/SourceCancellationComposition191.kt").readText()
        assertFalse(activity.contains("sourceCancellation191 by lazy"))
        assertTrue(productionFile("di/composition/main/MainScreenComposition191.kt").readText().contains("private val sourceCancellation191 by lazy"))
        assertTrue(wiring.contains("SourceCancellation191("))
        assertTrue(wiring.contains("sourceCancellation191.cancel()"))
        assertTrue(wiring.contains("sourceRequests191.playlist.cancelCurrent()"))
        assertFalse(activity.contains("activePlaylistDownloader191"))
    }
}
