package com.rabie.tv2.domain.sources

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PendingPanelServerPolicy191Test {
    @Test fun preservesXtreamCredentialsAndName() {
        val decoded = PendingPanelServerPolicy191.decode(
            type = "xtream", name = "Account server", url = "https://x.test", portal = "",
            portalPresent = false, username = "user", password = "secret", mac = ""
        )!!
        assertEquals("Account server", decoded.name)
        assertEquals("https://x.test", decoded.url)
        assertEquals("user", decoded.username)
        assertEquals("secret", decoded.password)
        assertEquals(PendingPanelServer191.Protocol.XTREAM, decoded.protocol)
    }

    @Test fun macPortalFallbackRequiresPortalFieldAndOnlyRunsForEmptyUrl() {
        val fallback = PendingPanelServerPolicy191.decode(
            type = "mac", name = "MAC", url = "", portal = "https://portal.test", portalPresent = true,
            username = "", password = "", mac = "aa:bb"
        )!!
        assertEquals("https://portal.test", fallback.url)
        assertEquals("aa:bb", fallback.mac)
        assertEquals(PendingPanelServer191.Protocol.MAC, fallback.protocol)

        assertNull(PendingPanelServerPolicy191.decode(
            type = "mac", name = "MAC", url = "", portal = "", portalPresent = false,
            username = "", password = "", mac = "aa:bb"
        ))
        val explicitUrl = PendingPanelServerPolicy191.decode(
            type = "mac", name = "MAC", url = "https://direct.test", portal = "https://portal.test", portalPresent = true,
            username = "", password = "", mac = "aa:bb"
        )!!
        assertEquals("https://direct.test", explicitUrl.url)
    }

    @Test fun defaultsUnrecognizedTypesToM3uAndRejectsEmptyResolvedUrl() {
        val decoded = PendingPanelServerPolicy191.decode(
            type = "future-type", name = "Fallback", url = "https://list.test", portal = "",
            portalPresent = false, username = "", password = "", mac = ""
        )!!
        assertEquals(PendingPanelServer191.Protocol.M3U, decoded.protocol)
        assertEquals("Fallback", decoded.name)
        assertNull(PendingPanelServerPolicy191.decode(
            type = "m3u", name = "No URL", url = "", portal = "", portalPresent = false,
            username = "", password = "", mac = ""
        ))
    }
}
