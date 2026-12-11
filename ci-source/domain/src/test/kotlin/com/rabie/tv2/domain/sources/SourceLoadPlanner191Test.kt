package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.model.ServerRecord
import org.junit.Assert.*
import org.junit.Test

class SourceLoadPlanner191Test {
    private fun server() = ServerRecord().apply {
        url = "https://portal.example/path?token=x"
        username = "user/raw"
        password = "p@ss:word"
        mac = "00:1A:2B:3C:4D:5E"
        filePath = "content://provider/item/7"
    }

    @Test fun playlistCommandKeepsUrlVerbatim() {
        val source = server()
        assertEquals(SourceLoadCommand191.Playlist(source.url), SourceLoadPlanner191.plan(SourceLoadCoordinator191.Kind.PLAYLIST, source))
    }

    @Test fun localCommandUsesThePersistedPathVerbatim() {
        val source = server()
        assertEquals(SourceLoadCommand191.LocalFile(source.filePath), SourceLoadPlanner191.plan(SourceLoadCoordinator191.Kind.LOCAL, source))
    }

    @Test fun emptyLocalPathProducesNoCommand() {
        val source = server().apply { filePath = "" }
        assertNull(SourceLoadPlanner191.plan(SourceLoadCoordinator191.Kind.LOCAL, source))
    }

    @Test fun xtreamCommandPreservesCredentialsExactly() {
        val source = server()
        assertEquals(SourceLoadCommand191.Xtream(source.url, source.username, source.password), SourceLoadPlanner191.plan(SourceLoadCoordinator191.Kind.XTREAM, source))
    }

    @Test fun stalkerCommandPreservesExistingQueryAndRawMac() {
        val source = server()
        assertEquals(SourceLoadCommand191.Stalker(source.url + "&mac=" + source.mac), SourceLoadPlanner191.plan(SourceLoadCoordinator191.Kind.MAC, source))
    }

    @Test fun stalkerCommandAddsFirstQueryDelimiterWhenNeeded() {
        val source = server().apply { url = "https://portal.example/c" }
        assertEquals(SourceLoadCommand191.Stalker(source.url + "?mac=" + source.mac), SourceLoadPlanner191.plan(SourceLoadCoordinator191.Kind.MAC, source))
    }

    @Test fun unknownProtocolDoesNotCreateACommand() {
        assertNull(SourceLoadPlanner191.plan(SourceLoadCoordinator191.Kind.UNKNOWN, server()))
    }
    @Test fun commandsNeverExposeCredentialsOrUrlsInDiagnostics() {
        val commands = listOf(
            SourceLoadCommand191.Playlist("https://host/user/secret"),
            SourceLoadCommand191.LocalFile("content://private/secret"),
            SourceLoadCommand191.Xtream("https://host/secret", "user", "password"),
            SourceLoadCommand191.Stalker("https://host/?mac=secret")
        )
        commands.forEach { command ->
            val text = command.toString()
            assertFalse(text.contains("secret"))
            assertFalse(text.contains("password"))
            assertFalse(text.contains("user"))
            assertTrue(text.contains("[redacted]"))
        }
    }
}
