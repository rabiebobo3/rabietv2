package com.rabie.tv2.data.sources

import com.rabie.tv2.domain.model.ChannelRecord
import java.io.File
import java.io.RandomAccessFile
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import org.json.JSONArray
import org.json.JSONObject

/** Complete group snapshots only. All on-disk content, including stream commands, is encrypted.
 * The key is supplied by the platform adapter; filenames contain only a scope digest. */
class StalkerLiveGroupCache191(
    private val directory: File,
    private val key: () -> SecretKey,
    private val now: () -> Long = System::currentTimeMillis,
    private val ttlMillis: Long = 10 * 60 * 1000L
) {
    private val maxFileBytes = 8_000_000L
    private val maxRecords = 100_000
    private fun digest(scope: String): ByteArray = MessageDigest.getInstance("SHA-256").digest(scope.toByteArray(Charsets.UTF_8))
    private fun file(scope: String): File = File(directory, digest(scope).joinToString("") { "%02x".format(it.toInt() and 255) } + ".group")

    fun read(scope: String, genre: String, name: String): List<ChannelRecord>? {
        return try {
        if (ttlMillis <= 0) return null
        val target = file(scope)
        if (!target.isFile || target.length() !in 30..maxFileBytes) return null
        val data = target.readBytes()
        if (data.size < 30 || data[0] != 1.toByte()) return null
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, data.copyOfRange(1, 13)))
        cipher.updateAAD(digest(scope))
        val json = JSONObject(String(cipher.doFinal(data, 13, data.size - 13), Charsets.UTF_8))
        if (json.optInt("version", -1) != 1) return null
        val saved = json.optLong("saved", -1); val age = now() - saved
        if (saved < 0 || age < 0 || age >= ttlMillis) return null
        val rows = json.getJSONArray("rows")
        if (rows.length() > maxRecords) return null
        val ids = HashSet<String>()
        val result = ArrayList<ChannelRecord>(rows.length())
        for (i in 0 until rows.length()) {
            val row = rows.getJSONObject(i)
            fun text(field: String, max: Int): String {
                if (!row.has(field) || row.isNull(field) || row.opt(field) !is String) throw IllegalArgumentException("invalid group cache")
                return row.getString(field).also { if (it.length > max) throw IllegalArgumentException("invalid group cache") }
            }
            val id = text("id", 2048)
            if (id.isBlank() || !ids.add(id)) return null
            result.add(ChannelRecord().apply {
                this.id = id; n = text("name", 4096); cmd = text("cmd", 16384)
                u = text("url", 16384); l = text("logo", 16384)
                g = name; categoryId = genre; pid = "root"; isF = "0"; streamType = "live"
            })
        }
        result
        } catch (_: Exception) { null }
    }

    /** Call only after every page has validated successfully; never write provisional snapshots. */
    fun writeComplete(scope: String, entries: List<ChannelRecord>): Boolean {
        return try {
        if (ttlMillis <= 0 || entries.size > maxRecords || scope.isBlank()) return false
        val rows = JSONArray(); val ids = HashSet<String>()
        for (c in entries) {
            if (c.id.isBlank() || c.id.length > 2048 || !ids.add(c.id) || c.n.length > 4096 ||
                c.cmd.length > 16384 || c.u.length > 16384 || c.l.length > 16384) return false
            rows.put(JSONObject().put("id", c.id).put("name", c.n).put("cmd", c.cmd).put("url", c.u).put("logo", c.l))
        }
        val plain = JSONObject().put("version", 1).put("saved", now()).put("rows", rows).toString().toByteArray(Charsets.UTF_8)
        if (plain.size + 29L > maxFileBytes) return false
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key()); cipher.updateAAD(digest(scope))
        val iv = cipher.iv
        if (iv.size != 12) return false
        val encoded = byteArrayOf(1) + iv + cipher.doFinal(plain)
        if (!directory.exists() && !directory.mkdirs()) return false
        val temp = File.createTempFile("group-", ".tmp", directory)
        try {
            RandomAccessFile(temp, "rw").use { it.write(encoded); it.fd.sync() }
            if (!temp.renameTo(file(scope))) return false
        } finally { temp.delete() }
        trim(); true
        } catch (_: Exception) { false }
    }

    private fun trim() {
        val files = directory.listFiles { f -> f.isFile && f.extension == "group" }?.sortedBy { it.lastModified() } ?: return
        var size = files.sumOf { it.length() }; var count = files.size
        for (file in files) {
            if (size <= 32_000_000L && count <= 128) break
            val length = file.length()
            if (file.delete()) { size -= length; count-- }
        }
    }
}
