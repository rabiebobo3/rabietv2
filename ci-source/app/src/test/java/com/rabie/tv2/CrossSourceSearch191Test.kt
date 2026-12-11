package com.rabie.tv2

import com.rabie.tv2.data.sources.CrossSourceSearch191
import com.rabie.tv2.domain.model.ServerRecord
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import org.junit.Assert.*
import org.junit.Test

class CrossSourceSearch191Test {
    private fun server(url: String, id: String = "other", name: String = "backup") = ServerRecord().apply {
        this.id = id; this.name = name; type = "xtream"; this.url = url; username = "user"; password = "pass"
    }
    private fun search() = CrossSourceSearch191({ it.trim() }, { _, _ -> 0f }, { throw AssertionError(it) }, { it })
    @Test fun rejectsActiveAndWrongTypeWithoutNetwork() {
        val wrong = server("http://unused").apply { type = "mac" }
        assertTrue(search().find(listOf(server("http://unused", "active"), wrong), "active", "xtream", "sport", "", 3) { true }.isEmpty())
    }
    @Test fun staleOrZeroCapacityDoesNotConnect() {
        assertTrue(search().find(listOf(server("http://unused")), "active", "xtream", "sport", "", 3) { false }.isEmpty())
        assertTrue(search().find(listOf(server("http://unused")), "active", "xtream", "sport", "", 0) { true }.isEmpty())
    }
    @Test fun exactStreamProducesLegacyUrlAndCapacity() {
        val http = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        val queries = arrayListOf<String>()
        http.createContext("/player_api.php") { exchange ->
            queries.add(exchange.requestURI.rawQuery)
            val bytes = "[{\"stream_id\":\"42\",\"name\":\"sport\"}]".toByteArray()
            exchange.sendResponseHeaders(200, bytes.size.toLong()); exchange.responseBody.use { it.write(bytes) }; exchange.close()
        }
        http.start()
        try {
            val base = "http://127.0.0.1:${http.address.port}"
            val result = search().find(listOf(server(base)), "active", "xtream", "sport", "", 1) { true }
            assertEquals(1, result.size); assertEquals("$base/live/user/pass/42.m3u8", result.single().u)
            assertEquals(result.single().u, result.single().cmd); assertEquals("backup", result.single().g)
            assertTrue(queries.single().contains("action=get_live_streams&search=sport"))
        } finally { http.stop(0) }
    }
    @Test fun missingCredentialsAreSkipped() { assertTrue(search().find(listOf(server("http://unused").apply { password = "" }), "active", "xtream", "sport", "", 3) { true }.isEmpty()) }
}
