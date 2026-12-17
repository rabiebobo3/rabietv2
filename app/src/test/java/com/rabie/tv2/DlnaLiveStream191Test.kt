package com.rabie.tv2

import com.rabie.tv2.features.dlna.live.DlnaLiveStream191;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.net.HttpURLConnection;
import java.net.Socket;
import java.net.URL;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.features.dlna.live.*
import com.rabie.tv2.features.login.*
import com.rabie.tv2.core.storage.*

class DlnaLiveStream191Test {
    private class Connection(url: String, private val bytes: ByteArray) : HttpURLConnection(URL(url)) {
        var disconnected = false
        override fun connect() {}
        override fun disconnect() { disconnected = true }
        override fun usingProxy() = false
        override fun getInputStream() = ByteArrayInputStream(bytes)
    }
    private class Client(request: String) : Socket() {
        val response = ByteArrayOutputStream()
        private val input = ByteArrayInputStream(request.toByteArray())
        override fun setSoTimeout(timeout: Int) { assertEquals(8000, timeout) }
        override fun getInputStream() = input
        override fun getOutputStream() = response
    }
    @Test fun rawPipingPreservesBytesAndUsesOriginalUrlForPolicy() {
        val bytes = ByteArray(40000) { (it % 251).toByte() }
        val connection = Connection("http://media/a.ts", bytes)
        val stream = DlnaLiveStream191({ original, target -> assertEquals("http://media/a.ts", original); assertEquals(original, target); connection })
        val out = ByteArrayOutputStream(); stream.pipeRaw("http://media/a.ts", out)
        assertArrayEquals(bytes, out.toByteArray()); assertTrue(connection.disconnected)
    }
    @Test fun invalidRequestReturns404WithoutOpeningNetwork() {
        val stream = DlnaLiveStream191({ _, _ -> error("Must not open") })
        val client = Client("GET /bad HTTP/1.1\r\n\r\n"); stream.serve(client)
        assertEquals("HTTP/1.1 404 Not Found\r\nConnection: close\r\n\r\n", client.response.toString("UTF-8"))
    }
    @Test fun validRawRequestKeepsLegacyResponseHeadersAndDecodedUrl() {
        val url = "http://media/a.ts?key=a&b=2"
        val stream = DlnaLiveStream191({ original, target -> assertEquals(url, original); assertEquals(url, target); Connection(url, "DATA".toByteArray()) })
        val client = Client("GET /ts?u=" + java.net.URLEncoder.encode(url, "UTF-8") + " HTTP/1.1\r\n\r\n")
        stream.serve(client)
        assertEquals("HTTP/1.1 200 OK\r\nContent-Type: video/mp2t\r\nCache-Control: no-store\r\nConnection: close\r\n\r\nDATA", client.response.toString("UTF-8"))
    }
    @Test fun endListResolvesSegmentsAgainstRedirectedPlaylistAndKeepsCredentialOrigin() {
        val original = "http://media/live.m3u8"
        val requested = arrayListOf<String>()
        val stream = DlnaLiveStream191({ origin, target ->
            assertEquals(original, origin); requested.add(target)
            if (target == original) Connection("http://cdn/path/list.m3u8", "#EXTM3U\nseg.ts\n#EXT-X-ENDLIST".toByteArray())
            else Connection(target, "TS".toByteArray())
        }, sleep = { fail("Must not sleep after ENDLIST") })
        val out = ByteArrayOutputStream(); stream.pipeHls(original, out)
        assertEquals(listOf(original, "http://cdn/path/seg.ts"), requested); assertEquals("TS", out.toString("UTF-8"))
    }
    @Test fun masterPlaylistKeepsFirstVariantBehavior() {
        val original = "http://media/master.m3u8"
        val requested = arrayListOf<String>()
        val stream = DlnaLiveStream191({ origin, target ->
            assertEquals(original, origin); requested.add(target)
            val text = if (target == original) "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=1\nfirst.m3u8\n#EXT-X-STREAM-INF:BANDWIDTH=2\nsecond.m3u8" else "#EXTM3U\n#EXT-X-ENDLIST"
            Connection(target, text.toByteArray())
        })
        stream.pipeHls(original, ByteArrayOutputStream())
        assertEquals(listOf(original, "http://media/first.m3u8"), requested)
    }
    @Test fun failedHlsRequestsKeepBoundedRetryPolicy() {
        var attempts = 0; val sleeps = arrayListOf<Long>()
        val stream = DlnaLiveStream191({ _, _ -> attempts++; throw java.io.IOException("offline") }, clock = { 0L }, sleep = { sleeps.add(it) })
        stream.pipeHls("http://media/live.m3u8", ByteArrayOutputStream())
        assertEquals(26, attempts); assertEquals(25, sleeps.size); assertTrue(sleeps.all { it == 1200L })
    }
    @Test fun downstreamWriteFailureStillDisconnectsRawUpstream() {
        val connection = Connection("http://media/raw", ByteArray(100))
        val stream = DlnaLiveStream191({ _, _ -> connection })
        stream.pipeRaw("http://media/raw", object : java.io.OutputStream() {
            override fun write(value: Int) { throw java.io.IOException("client closed") }
        })
        assertTrue(connection.disconnected)
    }
    @Test fun playlistReadFailureStillDisconnectsEveryAttempt() {
        val connections = arrayListOf<HttpURLConnection>()
        val stream = DlnaLiveStream191({ _, target ->
            object : HttpURLConnection(URL(target)) {
                override fun connect() { }
                override fun usingProxy() = false
                override fun disconnect() { connections.add(this) }
                override fun getInputStream(): java.io.InputStream { throw java.io.IOException("read failed") }
            }
        }, clock = { 0L }, sleep = { })
        stream.pipeHls("http://media/list.m3u8", ByteArrayOutputStream())
        assertEquals(26, connections.size)
    }
}
