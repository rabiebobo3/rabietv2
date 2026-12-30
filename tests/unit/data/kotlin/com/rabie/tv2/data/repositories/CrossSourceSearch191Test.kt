package com.rabie.tv2

import com.rabie.tv2.data.repositories.CrossSourceSearch191
import com.rabie.tv2.domain.model.ServerRecord
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

class CrossSourceSearch191Test {
    private fun server(url: String, id: String = "other", name: String = "backup") = ServerRecord().apply {
        this.id = id; this.name = name; type = "xtream"; this.url = url; username = "user"; password = "pass"
    }
    private fun search(
        ratio: (String, String) -> Float = { _, _ -> 0f }
    ) = CrossSourceSearch191({ it.trim() }, ratio, { throw AssertionError(it) }, { it })

    @Test fun rejectsActiveAndWrongTypeWithoutNetwork() {
        val wrong = server("http://unused").apply { type = "mac" }
        assertTrue(search().find(listOf(server("http://unused", "active"), wrong), "active", "xtream", "sport", "", 3) { true }.isEmpty())
    }

    @Test fun staleOrZeroCapacityDoesNotConnect() {
        assertTrue(search().find(listOf(server("http://unused")), "active", "xtream", "sport", "", 3) { false }.isEmpty())
        assertTrue(search().find(listOf(server("http://unused")), "active", "xtream", "sport", "", 0) { true }.isEmpty())
    }

    @Test fun exactStreamProducesLegacyUrlAndCapacity() {
        val http = MockWebServer()
        http.enqueue(MockResponse().setResponseCode(200).setBody("[{\"stream_id\":\"42\",\"name\":\"sport\"}]"))
        http.start()
        try {
            val base = http.url("/").toString().trimEnd('/')
            val result = search().find(listOf(server(base)), "active", "xtream", "sport", "", 1) { true }
            assertEquals(1, result.size); assertEquals("$base/live/user/pass/42.m3u8", result.single().u)
            assertEquals(result.single().u, result.single().cmd); assertEquals("backup", result.single().g)
            val request = http.takeRequest(5, TimeUnit.SECONDS)
            assertNotNull(request)
            assertTrue(request!!.path!!.contains("action=get_live_streams&search=sport"))
        } finally { http.shutdown() }
    }

    @Test fun missingCredentialsAreSkipped() {
        assertTrue(search().find(listOf(server("http://unused").apply { password = "" }), "active", "xtream", "sport", "", 3) { true }.isEmpty())
    }

    @Test fun emptyRememberedServerDoesNotProbeTheSameProviderTwice() {
        val http = MockWebServer()
        http.enqueue(MockResponse().setBody("[{\"stream_id\":\"42\",\"name\":\"sport\"}]"))
        http.enqueue(MockResponse().setBody("[{\"stream_id\":\"43\",\"name\":\"sport\"}]"))
        http.start()
        try {
            val result = search().find(listOf(server(http.url("/").toString().trimEnd('/'))), "active", "xtream", "sport", "", 3) { true }
            assertEquals(1, result.size)
            assertNotNull(http.takeRequest(3, TimeUnit.SECONDS))
            assertNull("provider should only be queried once without remembered-server priority", http.takeRequest(250, TimeUnit.MILLISECONDS))
        } finally { http.shutdown() }
    }

    @Test fun cancellationDuringResponseBodyDisconnectsAndReturnsNoResults() {
        val http = MockWebServer()
        http.enqueue(MockResponse().setBody("[{\"stream_id\":\"42\",\"name\":\"sport\"}]")
            .setBodyDelay(1, TimeUnit.SECONDS))
        http.start()
        val cancellation = CrossSourceSearch191.Cancellation()
        val result = AtomicReference<List<com.rabie.tv2.domain.model.ChannelRecord>>()
        val worker = Thread {
            result.set(search().find(listOf(server(http.url("/").toString().trimEnd('/'))), "active", "xtream", "sport", "", 2, cancellation, { true }))
        }
        try {
            worker.start()
            assertNotNull(http.takeRequest(3, TimeUnit.SECONDS))
            cancellation.cancel()
            worker.join(2500)
            assertFalse("cancelled source worker must stop promptly", worker.isAlive)
            assertTrue(result.get().isEmpty())
        } finally { cancellation.cancel(); worker.interrupt(); http.shutdown() }
    }

    @Test fun cancellationDuringEntryScoringPreventsPublication() {
        val http = MockWebServer()
        http.enqueue(MockResponse().setBody("[{\"stream_id\":\"42\",\"name\":\"sports\"}]") )
        http.start()
        val scoring = CountDownLatch(1)
        val continueScoring = CountDownLatch(1)
        val cancellation = CrossSourceSearch191.Cancellation()
        val result = AtomicReference<List<com.rabie.tv2.domain.model.ChannelRecord>>()
        val worker = Thread {
            result.set(search { _, _ -> scoring.countDown(); continueScoring.await(2, TimeUnit.SECONDS); 1f }
                .find(listOf(server(http.url("/").toString().trimEnd('/'))), "active", "xtream", "sport", "", 2, cancellation, { true }))
        }
        try {
            worker.start()
            assertTrue(scoring.await(3, TimeUnit.SECONDS))
            cancellation.cancel()
            continueScoring.countDown()
            worker.join(2500)
            assertFalse(worker.isAlive)
            assertTrue("a result must not be admitted after cancellation", result.get().isEmpty())
        } finally { cancellation.cancel(); continueScoring.countDown(); worker.interrupt(); http.shutdown() }
    }

    @Test fun staleGenerationCannotPublishAfterNewerGenerationCompletes() {
        val oldHttp = MockWebServer()
        val newHttp = MockWebServer()
        oldHttp.enqueue(MockResponse().setBody("[{\"stream_id\":\"old\",\"name\":\"sports\"}]"))
        newHttp.enqueue(MockResponse().setBody("[{\"stream_id\":\"new\",\"name\":\"sport\"}]"))
        oldHttp.start(); newHttp.start()
        val oldCurrent = AtomicBoolean(true)
        val oldScoring = CountDownLatch(1)
        val releaseOld = CountDownLatch(1)
        val oldResult = AtomicReference<List<com.rabie.tv2.domain.model.ChannelRecord>>()
        val oldWorker = Thread {
            oldResult.set(search { _, _ -> oldScoring.countDown(); releaseOld.await(3, TimeUnit.SECONDS); 1f }
                .find(listOf(server(oldHttp.url("/").toString().trimEnd('/'))), "active", "xtream", "sport", "", 2) { oldCurrent.get() })
        }
        try {
            oldWorker.start()
            assertNotNull(oldHttp.takeRequest(3, TimeUnit.SECONDS))
            assertTrue(oldScoring.await(3, TimeUnit.SECONDS))
            val newResult = search().find(listOf(server(newHttp.url("/").toString().trimEnd('/'))), "active", "xtream", "sport", "", 2) { true }
            assertEquals("new", newResult.single().u.substringAfterLast('/').substringBefore('.'))
            oldCurrent.set(false)
            releaseOld.countDown()
            oldWorker.join(2500)
            assertFalse(oldWorker.isAlive)
            assertTrue("older generation must not return publishable results", oldResult.get().isEmpty())
        } finally { oldCurrent.set(false); releaseOld.countDown(); oldWorker.interrupt(); oldHttp.shutdown(); newHttp.shutdown() }
    }

    @Test fun cancellingOneSourceDisconnectsItAndContinuesWithRemainingSources() {
        val slow = MockWebServer()
        val healthy = MockWebServer()
        slow.enqueue(MockResponse().setBody("[{\"stream_id\":\"old\",\"name\":\"sport\"}]").setBodyDelay(5, TimeUnit.SECONDS))
        healthy.enqueue(MockResponse().setBody("[{\"stream_id\":\"77\",\"name\":\"sport\"}]"))
        slow.start(); healthy.start()
        val cancellation = CrossSourceSearch191.Cancellation()
        val result = AtomicReference<List<com.rabie.tv2.domain.model.ChannelRecord>>()
        val worker = Thread {
            result.set(search().find(
                listOf(server(slow.url("/").toString().trimEnd('/'), id = "slow", name = "slow"),
                    server(healthy.url("/").toString().trimEnd('/'), id = "healthy", name = "healthy")),
                "active", "xtream", "sport", "", 1, cancellation, { true }))
        }
        try {
            worker.start()
            assertNotNull(slow.takeRequest(3, TimeUnit.SECONDS))
            cancellation.cancelSource("slow")
            worker.join(3500)
            assertFalse("cancelled provider must not hold the multi-source search", worker.isAlive)
            assertEquals(1, result.get().size)
            assertEquals("healthy", result.get().single().g)
            assertNotNull(healthy.takeRequest(2, TimeUnit.SECONDS))
        } finally { cancellation.cancel(); worker.interrupt(); slow.shutdown(); healthy.shutdown() }
    }

    @Test fun failedSourceDoesNotPreventLaterSourcesFromReturningResults() {
        val failed = MockWebServer()
        val healthy = MockWebServer()
        failed.enqueue(MockResponse().setResponseCode(503))
        healthy.enqueue(MockResponse().setBody("[{\"stream_id\":\"77\",\"name\":\"sport\"}]"))
        failed.start(); healthy.start()
        try {
            val results = search().find(
                listOf(server(failed.url("/").toString().trimEnd('/'), name = "first"), server(healthy.url("/").toString().trimEnd('/'), name = "second")),
                "active", "xtream", "sport", "", 3
            ) { true }
            assertEquals(1, results.size)
            assertEquals("second", results.single().g)
        } finally { failed.shutdown(); healthy.shutdown() }
    }
}
