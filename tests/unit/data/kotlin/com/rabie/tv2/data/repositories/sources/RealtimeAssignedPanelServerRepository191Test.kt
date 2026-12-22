package com.rabie.tv2.data.repositories.sources

import com.rabie.tv2.domain.sources.AssignedPanelServer191
import java.io.IOException
import java.util.concurrent.TimeUnit
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RealtimeAssignedPanelServerRepository191Test {
    private fun repository(server: MockWebServer) =
        RealtimeAssignedPanelServerRepository191(server.url("/").toString().trimEnd('/'))

    @Test fun resolvesCurrentAssignmentAndPreservesServerFields() {
        val server = MockWebServer()
        server.enqueue(MockResponse().setBody("{\"server_id\":\"srv-1\"}"))
        server.enqueue(MockResponse().setBody("{\"name\":\"Panel name\",\"url\":\"\",\"portal\":\"https://portal.example\",\"username\":\"u\",\"password\":\"p\",\"mac\":\"m\",\"type\":\"mac\"}"))
        server.start()
        try {
            val result = repository(server).fetchAssigned(" user ", "Existing name")
            assertEquals("srv-1", result.remoteId)
            assertEquals("Panel name", result.name)
            assertEquals("https://portal.example", result.url)
            assertEquals("u", result.username)
            assertEquals("p", result.password)
            assertEquals("m", result.mac)
            assertEquals(AssignedPanelServer191.Protocol.MAC, result.protocol)
            assertEquals("/users/user.json", server.takeRequest(2, TimeUnit.SECONDS)!!.path)
            assertEquals("/servers/srv-1.json", server.takeRequest(2, TimeUnit.SECONDS)!!.path)
        } finally { server.shutdown() }
    }

    @Test fun numericAssignmentFallsBackToLegacyServerKey() {
        val server = MockWebServer()
        server.enqueue(MockResponse().setBody("{\"server_id\":\"42\"}"))
        server.enqueue(MockResponse().setBody("null"))
        server.enqueue(MockResponse().setBody("{\"type\":\"m3u\",\"url\":\"https://playlist.example/list.m3u\"}"))
        server.start()
        try {
            val result = repository(server).fetchAssigned("user", "Legacy name")
            assertEquals("Legacy name", result.name)
            assertEquals(AssignedPanelServer191.Protocol.M3U, result.protocol)
            assertEquals("/users/user.json", server.takeRequest(2, TimeUnit.SECONDS)!!.path)
            assertEquals("/servers/42.json", server.takeRequest(2, TimeUnit.SECONDS)!!.path)
            assertEquals("/servers/server42.json", server.takeRequest(2, TimeUnit.SECONDS)!!.path)
        } finally { server.shutdown() }
    }

    @Test fun blockedAccountAndMissingAssignmentAreRejected() {
        val blocked = MockWebServer()
        blocked.enqueue(MockResponse().setBody("{\"blocked\":\"TRUE\",\"server_id\":\"1\"}"))
        blocked.start()
        try {
            val error = runCatching { repository(blocked).fetchAssigned("user", "name") }.exceptionOrNull()
            assertTrue(error is IOException)
            assertEquals("Panel account blocked", error!!.message)
        } finally { blocked.shutdown() }

        val missing = MockWebServer()
        missing.enqueue(MockResponse().setBody("{}"))
        missing.start()
        try {
            val error = runCatching { repository(missing).fetchAssigned("user", "name") }.exceptionOrNull()
            assertTrue(error is IOException)
            assertEquals("Panel assignment missing", error!!.message)
        } finally { missing.shutdown() }
    }

    @Test fun rejectsInvalidCredentialsAndUnsupportedOrMissingServer() {
        val invalid = MockWebServer()
        invalid.start()
        try {
            val error = runCatching { repository(invalid).fetchAssigned("  ", "name") }.exceptionOrNull()
            assertTrue(error is IOException)
            assertEquals("Missing panel account", error!!.message)
            assertEquals(0, invalid.requestCount)
        } finally { invalid.shutdown() }

        val unsupported = MockWebServer()
        unsupported.enqueue(MockResponse().setBody("{\"server_id\":\"one\"}"))
        unsupported.enqueue(MockResponse().setBody("{\"type\":\"unknown\",\"url\":\"https://server.example\"}"))
        unsupported.start()
        try {
            val error = runCatching { repository(unsupported).fetchAssigned("user", "name") }.exceptionOrNull()
            assertTrue(error is IOException)
            assertEquals("Unsupported panel server", error!!.message)
            assertNotNull(unsupported.takeRequest(2, TimeUnit.SECONDS))
        } finally { unsupported.shutdown() }

        val missingServer = MockWebServer()
        missingServer.enqueue(MockResponse().setBody("{\"server_id\":\"gone\"}"))
        missingServer.enqueue(MockResponse().setBody("null"))
        missingServer.start()
        try {
            val error = runCatching { repository(missingServer).fetchAssigned("user", "name") }.exceptionOrNull()
            assertTrue(error is IOException)
            assertEquals("Panel server missing", error!!.message)
        } finally { missingServer.shutdown() }

        val httpFailure = MockWebServer()
        httpFailure.enqueue(MockResponse().setResponseCode(503).setBody("unavailable"))
        httpFailure.start()
        try {
            val error = runCatching { repository(httpFailure).fetchAssigned("user", "name") }.exceptionOrNull()
            assertTrue(error is IOException)
            assertEquals("Panel HTTP error", error!!.message)
        } finally { httpFailure.shutdown() }

        val emptyUrl = MockWebServer()
        emptyUrl.enqueue(MockResponse().setBody("{\"server_id\":\"empty\"}"))
        emptyUrl.enqueue(MockResponse().setBody("{\"type\":\"xtream\"}"))
        emptyUrl.start()
        try {
            val error = runCatching { repository(emptyUrl).fetchAssigned("user", "name") }.exceptionOrNull()
            assertTrue(error is IOException)
            assertEquals("Empty panel server", error!!.message)
        } finally { emptyUrl.shutdown() }
    }
}
