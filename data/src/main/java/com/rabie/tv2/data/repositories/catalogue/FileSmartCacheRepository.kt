package com.rabie.tv2.data.repositories.catalogue

import com.rabie.tv2.domain.catalogue.SmartCacheCodec;
import com.rabie.tv2.domain.catalogue.SmartCacheRepository;
import com.rabie.tv2.domain.catalogue.SmartCacheSnapshot;
import java.io.File;
import java.io.FileReader;
import com.rabie.tv2.data.sources.*

/** Existing filenames, freshness checks and oversized-file handling, without Activity access. */
class FileSmartCacheRepository<T>(
    private val directory: File,
    private val codec: SmartCacheCodec<T>,
    private val nowMillis: () -> Long
) : SmartCacheRepository<T> {
    private fun file(serverId: String): File =
        File(directory, "smart_cache_" + serverId.ifEmpty { "default" } + ".json")

    override fun load(serverId: String, ttlMillis: Long, onReadError: (Throwable) -> Unit,
                      onOversized: () -> Unit): SmartCacheSnapshot<T>? {
        val file = file(serverId)
        if (!file.exists()) return null
        val age = nowMillis() - file.lastModified()
        if (age < 0 || age >= ttlMillis) return null
        if (file.length() > 45000000L) {
            try { file.delete() } catch (_: Exception) {}
            onOversized()
            return null
        }
        var failed = false
        val result = codec.read(FileReader(file)) { failed = true; onReadError(it) }
        return if (failed) null else result
    }

    override fun save(serverId: String, nextChunk: (Int, Int) -> MutableList<T>, categories: SmartCacheSnapshot<T>) {
        directory.mkdirs()
        val target = file(serverId)
        val temp = File.createTempFile("smart-cache-", ".tmp", directory)
        try {
            codec.write(temp.writer(Charsets.UTF_8), nextChunk, categories, nowMillis(), serverId)
            java.io.RandomAccessFile(temp, "rw").use { it.fd.sync() }
            if (!temp.renameTo(target)) throw java.io.IOException("Cache replacement failed")
        } finally { temp.delete() }
    }

    override fun delete(serverId: String) {
        val file = file(serverId)
        if (file.exists()) file.delete()
    }

    override fun isValid(serverId: String, ttlMillis: Long): Boolean {
        val file = file(serverId)
        if (!file.exists()) return false
        // Deliberately strict '<', while load uses '>'; retain the legacy boundary distinction.
        val age = nowMillis() - file.lastModified()
        if (age < 0 || age >= ttlMillis || file.length() > 45000000L) return false
        return load(serverId, ttlMillis, {}, {}) != null
    }
}
