package com.rabie.tv2

import java.io.File;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.features.login.*

class CatalogueJson135Test {
    @Test fun xtreamArray() {
        val values = CatalogueJson135.elements("[{\"stream_id\":1},{\"stream_id\":2}]").toList()
        assertEquals(2, values.size)
        assertEquals(2, values[1].asJsonObject.get("stream_id").asInt)
    }
    @Test fun stalkerDirectArray() {
        assertEquals(1, CatalogueJson135.elements("{\"js\":[{\"id\":1}]}").count())
    }
    @Test fun stalkerDataEnvelopeAndMetadata() {
        val value = CatalogueJson135.elements("{\"status\":true,\"js\":{\"total_items\":1,\"data\":[{\"name\":\"قناة\"}]}}").single()
        assertEquals("قناة", value.asJsonObject.get("name").asString)
    }
    @Test fun emptyArray() {
        assertEquals(0, CatalogueJson135.elements("[]").count())
    }
    @Test fun invalidSpoolDeleted() {
        val file = File.createTempFile("invalid135", ".json")
        file.writeText("{broken")
        try { CatalogueJson135.elements("@catalogue135:" + file.absolutePath).count(); fail("Should reject invalid JSON") }
        catch (_: Exception) { }
        assertFalse(file.exists())
    }
    @Test fun largeCatalogueUnder96MiBHeap() {
        val file = File.createTempFile("large135", ".json")
        val count = 180000
        val description = "x".repeat(600)
        file.bufferedWriter().use { out ->
            out.write("[")
            repeat(count) { i ->
                if (i > 0) out.write(",")
                out.write("{\"stream_id\":$i,\"name\":\"قناة $i\",\"description\":\"$description\"}")
            }
            out.write("]")
        }
        val bytes = file.length()
        assertTrue(bytes > 100L * 1024 * 1024)
        assertEquals(count, CatalogueJson135.elements("@catalogue135:" + file.absolutePath).count())
        assertFalse(file.exists())
        println("STREAMING_STRESS_PASS bytes=$bytes entries=$count heap=" + Runtime.getRuntime().maxMemory())
    }
    @Test fun persistent145SnapshotIsNotDeleted() {
        val file = File.createTempFile("snapshot145", ".json")
        file.writeText("[{\"stream_id\":1}]")
        assertEquals(1, CatalogueJson135.elements("@catalogue145:" + file.absolutePath).count())
        assertTrue(file.exists())
        file.delete()
    }
}
