package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.model.ServerRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InlinePanelServerPolicy191Test {
    @Test
    fun persistsOnlyNewIdsAndMergesFailoverByCandidateIdWithoutRepeatedObjects() {
        val retained = ServerRecord().apply { id = "active" }
        val candidate = ServerRecord().apply { id = "panel-id" }
        val sameIdOtherRecord = ServerRecord().apply { id = "panel-id" }
        val unrelated = ServerRecord().apply { id = "other" }

        assertTrue(InlinePanelServerPolicy191.shouldPersist(listOf(retained), "panel-id"))
        assertFalse(InlinePanelServerPolicy191.shouldPersist(listOf(candidate), "panel-id"))
        val merged = InlinePanelServerPolicy191.mergeFailoverServers(
            listOf(retained, candidate), listOf(candidate, sameIdOtherRecord, unrelated), "panel-id"
        )
        assertEquals(listOf(retained, candidate, sameIdOtherRecord), merged)
    }

    @Test
    fun preservesLegacyHttpHostAndIdentityDerivation() {
        for (url in listOf("https://portal.example/path", "http://portal.example/path", "ftp://panel.example/path")) {
            val value = InlinePanelServerPolicy191.fromUrl(url)!!
            val expectedHost = url.replace("https://", "").replace("http://", "").split("/").first()
            assertEquals("panel_" + url.hashCode().toString().replace("-", "n"), value.id)
            assertEquals(expectedHost, value.name)
            assertEquals(url, value.url)
        }
    }

    @Test
    fun preservesExistingLooseValidationForQueryAndBareAuthorityInputs() {
        assertEquals("portal.example?x=1", InlinePanelServerPolicy191.fromUrl("http://portal.example?x=1")!!.name)
        assertEquals(":", InlinePanelServerPolicy191.fromUrl("://host/path")!!.name)
        assertNull(InlinePanelServerPolicy191.fromUrl("portal.example/path"))
    }
}
