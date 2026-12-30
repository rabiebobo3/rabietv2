package com.rabie.tv2

import com.rabie.tv2.data.sources.m3u.HttpPlaylistDownloader;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.features.login.*

class PlaylistDownloaderTest {
    private class Connection(private val status: Int, private val body: InputStream) : HttpURLConnection(URL("http://fixture/")) {
        var disconnected = false
        override fun getResponseCode() = status
        override fun getInputStream() = body
        override fun disconnect() { disconnected = true; try { body.close() } catch (_: IOException) {} }
        override fun usingProxy() = false
        override fun connect() {}
    }
    private fun withDirectory(test: (File) -> Unit) {
        val directory = Files.createTempDirectory("playlist-test").toFile()
        try { test(directory) } finally { directory.deleteRecursively() }
    }
    @Test fun successKeepsFileForCallerAndDisconnects() = withDirectory { dir ->
        val bytes = "#EXTM3U\n#EXTINF:-1,قناة\nhttp://fixture/live".toByteArray(Charsets.UTF_8)
        val connection = Connection(200, ByteArrayInputStream(bytes))
        var requested = ""; var checks = 0
        val file = HttpPlaylistDownloader(dir) { requested = it; connection }.download("  http://fixture/list  ") { checks++ }
        assertArrayEquals(bytes, file.readBytes()); assertTrue(connection.disconnected)
        assertEquals("http://fixture/list", requested); assertTrue(checks > 0)
        assertEquals(15000, connection.connectTimeout); assertEquals(25000, connection.readTimeout)
        assertTrue(connection.instanceFollowRedirects)
        assertEquals("identity", connection.getRequestProperty("Accept-Encoding"))
    }
    @Test fun httpErrorDoesNotCreateFile() = withDirectory { dir ->
        val connection = Connection(500, ByteArrayInputStream(byteArrayOf()))
        try { HttpPlaylistDownloader(dir) { connection }.download("http://fixture/") {}; fail() }
        catch (e: IOException) { assertEquals("HTTP 500", e.message) }
        assertTrue(connection.disconnected); assertEquals(0, dir.listFiles()!!.size)
    }
    @Test fun cancelledGenerationCleansFileAndClosesInput() = withDirectory { dir ->
        var closed = false
        val input = object : ByteArrayInputStream(ByteArray(32000)) { override fun close() { closed = true; super.close() } }
        val connection = Connection(200, input)
        try {
            HttpPlaylistDownloader(dir) { connection }.download("http://fixture/") { throw InterruptedIOException("Cancelled") }
            fail()
        } catch (_: InterruptedIOException) {}
        assertTrue(closed); assertTrue(connection.disconnected); assertEquals(0, dir.listFiles()!!.size)
    }
    @Test fun explicitCancelDisconnectsAnActiveBlockedRead() = withDirectory { dir ->
        val reading = java.util.concurrent.CountDownLatch(1)
        val closed = java.util.concurrent.CountDownLatch(1)
        val release = java.util.concurrent.CountDownLatch(1)
        val input = object : InputStream() {
            override fun read(): Int { reading.countDown(); release.await(); return -1 }
            override fun close() { release.countDown(); closed.countDown() }
        }
        val connection = Connection(200, input)
        val downloader = HttpPlaylistDownloader(dir) { connection }
        val executor = java.util.concurrent.Executors.newSingleThreadExecutor()
        val result = executor.submit<File> { downloader.download("http://fixture/") {} }
        assertTrue(reading.await(2, java.util.concurrent.TimeUnit.SECONDS))
        downloader.cancel()
        try { result.get(2, java.util.concurrent.TimeUnit.SECONDS); fail("cancelled read must not return a file") }
        catch (_: java.util.concurrent.ExecutionException) {}
        assertTrue(closed.await(2, java.util.concurrent.TimeUnit.SECONDS))
        assertTrue(connection.disconnected)
        assertEquals(0, dir.listFiles()!!.size)
        executor.shutdownNow()
    }
    @Test fun brokenStreamCleansFileAndDisconnects() = withDirectory { dir ->
        val input = object : InputStream() { override fun read(): Int = throw IOException("broken stream") }
        val connection = Connection(200, input)
        try { HttpPlaylistDownloader(dir) { connection }.download("http://fixture/") {}; fail() }
        catch (e: IOException) { assertEquals("broken stream", e.message) }
        assertTrue(connection.disconnected); assertEquals(0, dir.listFiles()!!.size)
    }
    @Test fun emptyResponseRetainsLegacyEmptyFileBehaviour() = withDirectory { dir ->
        val connection = Connection(204, ByteArrayInputStream(byteArrayOf()))
        var cancellationChecks = 0
        val file = HttpPlaylistDownloader(dir) { connection }.download("http://fixture/") { cancellationChecks++ }
        assertTrue(cancellationChecks > 0)
        assertEquals(0L, file.length()); assertTrue(file.exists()); assertTrue(connection.disconnected)
    }
    @Test fun responseLargerThanConfiguredLimitDeletesPartialFile() = withDirectory { dir ->
        val input = object : InputStream() {
            private var remaining = 80
            override fun read(): Int { if (remaining <= 0) return -1; remaining--; return 'x'.code }
            override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
                if (remaining <= 0) return -1
                val count = minOf(length, remaining)
                java.util.Arrays.fill(buffer, offset, offset + count, 'x'.code.toByte())
                remaining -= count
                return count
            }
        }
        val connection = Connection(200, input)
        try { HttpPlaylistDownloader(dir, { connection }, 32).download("http://fixture/") {}; fail("oversize response must fail") }
        catch (e: IOException) { assertEquals("Playlist too large", e.message) }
        assertTrue(connection.disconnected); assertEquals(0, dir.listFiles()!!.size)
    }

    @Test fun cancelClosesAllConcurrentConnectionsAndRejectsNewDownloads() = withDirectory { dir ->
        val reading = java.util.concurrent.CountDownLatch(2)
        val released = java.util.concurrent.CountDownLatch(1)
        val connections = java.util.Collections.synchronizedList(mutableListOf<Connection>())
        val downloader = HttpPlaylistDownloader(dir) {
            val body = object : InputStream() {
                override fun read(): Int { reading.countDown(); released.await(); return -1 }
                override fun close() { released.countDown() }
            }
            Connection(200, body).also { connections.add(it) }
        }
        val executor = java.util.concurrent.Executors.newFixedThreadPool(2)
        try {
            val tasks = (1..2).map { executor.submit<File> { downloader.download("http://fixture/") {} } }
            assertTrue(reading.await(5, java.util.concurrent.TimeUnit.SECONDS))
            downloader.cancel()
            tasks.forEach { future ->
                try { future.get(5, java.util.concurrent.TimeUnit.SECONDS); fail("cancelled download succeeded") }
                catch (_: java.util.concurrent.ExecutionException) {}
            }
            assertEquals(2, connections.size)
            assertTrue(connections.all { it.disconnected })
            assertEquals(0, dir.listFiles()!!.size)
            try { downloader.download("http://fixture/") {}; fail("cancelled owner reused") }
            catch (_: InterruptedIOException) {}
        } finally { released.countDown(); executor.shutdownNow() }
    }
}
