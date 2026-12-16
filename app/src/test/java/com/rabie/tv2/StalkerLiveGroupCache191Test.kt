package com.rabie.tv2

import com.rabie.tv2.data.sources.StalkerLiveGroupCache191
import com.rabie.tv2.domain.model.ChannelRecord
import java.nio.file.Files
import javax.crypto.KeyGenerator
import org.junit.Assert.*
import org.junit.Test

class StalkerLiveGroupCache191Test {
    private fun entry(id: String) = ChannelRecord().apply {
        this.id = id; n = "channel-$id"; cmd = "secret-command-$id"; u = "secret-url-$id"; l = "logo-$id"
    }
    private fun inDirectory(block: (java.io.File) -> Unit) {
        val dir = Files.createTempDirectory("group-cache-test").toFile()
        try { block(dir) } finally { dir.deleteRecursively() }
    }
    private fun key() = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()

    @Test fun encryptedCompleteSnapshotRoundTripsAndContainsNoPlaintext() = inDirectory { dir ->
        val secret = key(); val cache = StalkerLiveGroupCache191(dir, { secret }, { 1000 }, 60000)
        assertTrue(cache.writeComplete("sourceA-groupA", listOf(entry("1"), entry("2"))))
        val raw = dir.listFiles()!!.single().readBytes().toString(Charsets.ISO_8859_1)
        assertFalse(raw.contains("secret-command")); assertFalse(raw.contains("secret-url")); assertFalse(raw.contains("channel-1"))
        val result = cache.read("sourceA-groupA", "g", "Group")!!
        assertEquals(listOf("1", "2"), result.map { it.id }); assertEquals("secret-command-1", result[0].cmd)
        assertTrue(result.all { it.g == "Group" && it.categoryId == "g" && it.pid == "root" })
    }
    @Test fun sourceAndGroupAreSeparatedAndCiphertextCannotBeSwapped() = inDirectory { dir ->
        val secret = key(); val cache = StalkerLiveGroupCache191(dir, { secret }, { 1000 }, 60000)
        assertTrue(cache.writeComplete("sourceA-groupA", listOf(entry("1"))))
        assertNull(cache.read("sourceB-groupA", "g", "Group")); assertNull(cache.read("sourceA-groupB", "g", "Group"))
        assertTrue(cache.writeComplete("sourceB-groupA", listOf(entry("2"))))
        val files = dir.listFiles()!!.toList(); files[0].copyTo(files[1], overwrite = true)
        assertTrue(cache.read("sourceA-groupA", "g", "G") == null || cache.read("sourceB-groupA", "g", "G") == null)
    }
    @Test fun expiredFutureCorruptOrWrongKeyNeverReturnsSnapshot() = inDirectory { dir ->
        val secret = key(); var clock = 1000L
        val cache = StalkerLiveGroupCache191(dir, { secret }, { clock }, 100)
        assertTrue(cache.writeComplete("scope", listOf(entry("1"))))
        clock = 1100; assertNull(cache.read("scope", "g", "G"))
        clock = 999; assertNull(cache.read("scope", "g", "G"))
        clock = 1050; assertNull(StalkerLiveGroupCache191(dir, { key() }, { clock }, 100).read("scope", "g", "G"))
        val f = dir.listFiles()!!.single(); val bytes = f.readBytes(); bytes[bytes.lastIndex] = (bytes.last().toInt() xor 1).toByte(); f.writeBytes(bytes)
        assertNull(cache.read("scope", "g", "G"))
    }
    @Test fun invalidOrDuplicateRowsCannotReplaceValidCompleteSnapshot() = inDirectory { dir ->
        val secret = key(); val cache = StalkerLiveGroupCache191(dir, { secret }, { 1000 }, 1000)
        assertTrue(cache.writeComplete("scope", listOf(entry("safe"))))
        assertFalse(cache.writeComplete("scope", listOf(entry("dup"), entry("dup"))))
        assertFalse(cache.writeComplete("scope", listOf(entry(""))))
        assertEquals("safe", cache.read("scope", "g", "G")!!.single().id)
    }
    @Test fun emptyCompleteGroupIsDifferentFromCacheMiss() = inDirectory { dir ->
        val secret = key(); val cache = StalkerLiveGroupCache191(dir, { secret }, { 1000 }, 1000)
        assertNull(cache.read("scope", "g", "G")); assertTrue(cache.writeComplete("scope", emptyList()))
        assertEquals(emptyList<ChannelRecord>(), cache.read("scope", "g", "G"))
    }
}
