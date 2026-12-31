package com.rabie.tv2.features.sources.servers

import org.junit.Assert.assertEquals
import org.junit.Test

class ServerItemTest {
    @Test fun serverRowPreservesMutableFieldsForTheHostAdapter() {
        val row = ServerItem("Primary", "xtream", "https://example.invalid", "00:11", "portal")

        assertEquals("Primary", row.name)
        assertEquals("xtream", row.type)
        assertEquals("https://example.invalid", row.host)
        assertEquals("00:11", row.mac)
        assertEquals("portal", row.appType)

        row.name = "Backup"
        assertEquals("Backup", row.name)
    }
}
