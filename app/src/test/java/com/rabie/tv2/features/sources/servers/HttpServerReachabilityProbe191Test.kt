package com.rabie.tv2.features.sources.servers

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.net.ServerSocket
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

class HttpServerReachabilityProbe191Test {
    @Test fun preservesHeadAndGetProbeMethodsAndReportsStatus() {
        ServerSocket(0).use { server ->
            val requests = mutableListOf<String>()
            val serving = Thread {
                repeat(2) {
                    server.accept().use { socket ->
                        val reader = socket.getInputStream().bufferedReader()
                        val line = reader.readLine()
                        synchronized(requests) { requests.add(line) }
                        while (reader.readLine()?.isNotEmpty() == true) Unit
                        socket.getOutputStream().write(
                            "HTTP/1.1 200 OK\r\nContent-Length: 0\r\nConnection: close\r\n\r\n".toByteArray()
                        )
                        socket.getOutputStream().flush()
                    }
                }
            }.apply { isDaemon = true; start() }

            val probe = HttpServerReachabilityProbe191()
            try {
                val latch = CountDownLatch(2)
                val statuses = mutableListOf<Int?>()
                val base = "http://127.0.0.1:${server.localPort}/health"
                probe.probe(base, "HEAD", 2000, 2000) { synchronized(statuses) { statuses.add(it) }; latch.countDown() }
                probe.probe(base, "GET", 2000, 2000) { synchronized(statuses) { statuses.add(it) }; latch.countDown() }
                assertEquals(true, latch.await(5, TimeUnit.SECONDS))
                serving.join(1000)
                assertEquals(setOf("HEAD /health HTTP/1.1", "GET /health HTTP/1.1"), synchronized(requests) { requests.toSet() })
                assertEquals(listOf(200, 200), synchronized(statuses) { statuses.toList().map { it ?: -1 }.sorted() })
            } finally {
                probe.close()
            }
        }
    }

    @Test fun closeCancelsInFlightConnectionAndSuppressesLateCallback() {
        ServerSocket(0).use { server ->
            val accepted = CountDownLatch(1)
            val releaseResponse = CountDownLatch(1)
            val serving = Thread {
                server.accept().use { socket ->
                    val reader = socket.getInputStream().bufferedReader()
                    reader.readLine()
                    while (reader.readLine()?.isNotEmpty() == true) Unit
                    accepted.countDown()
                    releaseResponse.await(3, TimeUnit.SECONDS)
                    try {
                        socket.getOutputStream().write("HTTP/1.1 200 OK\r\nContent-Length: 0\r\nConnection: close\r\n\r\n".toByteArray())
                        socket.getOutputStream().flush()
                    } catch (_: Exception) { }
                }
            }.apply { isDaemon = true; start() }
            val probe = HttpServerReachabilityProbe191()
            val callbackCalled = AtomicReference(false)
            probe.probe("http://127.0.0.1:${server.localPort}/slow", "GET", 2000, 5000) {
                callbackCalled.set(true)
            }
            assertEquals(true, accepted.await(3, TimeUnit.SECONDS))
            probe.close()
            releaseResponse.countDown()
            serving.join(1000)
            assertFalse(callbackCalled.get())
        }
    }

    @Test fun closeRejectsSubsequentProbeSubmission() {
        val probe = HttpServerReachabilityProbe191()
        probe.close()
        val called = AtomicReference(false)
        probe.probe("http://127.0.0.1/never", "GET", 10, 10) { called.set(true) }
        assertFalse(called.get())
    }
}
