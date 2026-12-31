package com.rabie.tv2.data.sources.stalker

import com.rabie.tv2.domain.sources.TextRequestTransport;
import java.io.File;
import java.security.MessageDigest;
import org.json.JSONArray;
import org.json.JSONObject;

/** Private source-separated category pages, never authentication or resolved playback URLs. */
class StalkerPageCacheTransport(
    private val upstream: TextRequestTransport,
    private val directory: File,
    private val sourceIdentity: String,
    private val ttlMillis: Long,
    private val valid: () -> Boolean,
    private val worker: (() -> Unit) -> Unit = { it() },
    private val now: () -> Long = { System.currentTimeMillis() }
) : TextRequestTransport {
    private val maxBytes = 2_000_000L
    override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
        if (!valid()) return
        if (!url.contains("action=get_ordered_list") || url.contains("action=create_link")) {
            upstream.get(url, onSuccess, onError); return
        }
        val key = sourceIdentity + "\n" + url
        val digest = MessageDigest.getInstance("SHA-256").digest(key.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it.toInt() and 255) }
        val file = File(directory, "$digest.json")
        worker lookup@{
            if (!valid()) return@lookup
            val cached = try {
                if (!file.isFile || file.length() > maxBytes) null else JSONObject(file.readText(Charsets.UTF_8))
            } catch (_: Exception) { null }
            val age = cached?.let { now() - it.optLong("saved", -1) } ?: -1
            val body = cached?.optString("body", "").orEmpty()
            if (ttlMillis > 0 && age >= 0 && age < ttlMillis && usable(body)) {
                if (valid()) onSuccess(body)
            } else {
                upstream.get(url, { response -> worker delivery@{
                    if (!valid()) return@delivery
                    if (usable(response) && response.toByteArray(Charsets.UTF_8).size < maxBytes / 2) {
                        try {
                            directory.mkdirs()
                            val temp = File.createTempFile("page-", ".tmp", directory)
                            try {
                                temp.writeText(JSONObject().put("saved", now()).put("body", response).toString(), Charsets.UTF_8)
                                java.io.RandomAccessFile(temp, "rw").use { it.fd.sync() }
                                if (valid() && !temp.renameTo(file)) throw java.io.IOException("Page cache replacement failed")
                            } finally { temp.delete() }
                            trim()
                        } catch (_: Exception) { }
                    }
                    if (valid()) {
                        if (usable(response)) onSuccess(response) else onError("invalid catalogue response")
                    }
                } }, { error ->
                    if (valid()) {
                        // Stale is explicitly bounded; no stale auth/create_link cache exists.
                        if (ttlMillis > 0 && age >= 0 && age < 30L * 86400000L && usable(body)) onSuccess(body)
                        else onError(error)
                    }
                })
            }
        }
    }
    private fun usable(body: String): Boolean = try {
        val js = JSONObject(body).opt("js")
        js is JSONArray || (js is JSONObject && !StalkerResponseStatus.hasError(js) && js.opt("data") is JSONArray)
    } catch (_: Exception) { false }
    private fun trim() {
        val files = directory.listFiles { f -> f.extension == "json" }?.sortedBy { it.lastModified() } ?: return
        var size = files.sumOf { it.length() }; var count = files.size
        for (file in files) {
            if (size <= 64_000_000L && count <= 256) break
            val length = file.length()
            if (file.delete()) { size -= length; count-- }
        }
    }
}
