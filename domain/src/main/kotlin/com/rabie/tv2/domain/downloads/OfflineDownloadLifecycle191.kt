package com.rabie.tv2.domain.downloads

/** Platform-neutral lifecycle vocabulary for an offline download. */
enum class OfflineDownloadStatus191 { PENDING, RUNNING, PAUSED, SUCCEEDED, FAILED, MISSING, UNKNOWN }

enum class OfflineDownloadFailure191 { NONE, INSUFFICIENT_SPACE, CANNOT_RESUME, NETWORK, STORAGE, UNKNOWN }

data class OfflineDownloadSnapshot191(
    val id: Long,
    val status: OfflineDownloadStatus191,
    val downloadedBytes: Long,
    val totalBytes: Long,
    val failure: OfflineDownloadFailure191 = OfflineDownloadFailure191.NONE
) {
    val progressPercent: Int
        get() = if (totalBytes > 0L) ((downloadedBytes.coerceAtLeast(0L) * 100L) / totalBytes).coerceIn(0L, 100L).toInt() else 0
}

/**
 * Gives each enqueue attempt an explicit owner. A completion may commit only while its
 * token remains current; invalidating a key prevents late workers from resurrecting it.
 */
class OfflineDownloadOperationOwner191 {
    data class Token internal constructor(val key: String, val generation: Long)

    private val generations = HashMap<String, Long>()
    private val active = HashMap<String, Token>()
    private var nextGeneration = 1L

    @Synchronized fun begin(key: String): Token? {
        require(key.isNotBlank())
        if (active.containsKey(key)) return null
        val token = Token(key, nextGeneration++)
        generations[key] = token.generation
        active[key] = token
        return token
    }

    @Synchronized fun owns(token: Token): Boolean =
        active[token.key] == token && generations[token.key] == token.generation

    @Synchronized fun finish(token: Token): Boolean {
        if (!owns(token)) return false
        active.remove(token.key)
        return true
    }

    @Synchronized fun <T> whileOwned(token: Token, action: () -> T): T? =
        if (owns(token)) action() else null

    @Synchronized fun invalidate(key: String) {
        generations[key] = nextGeneration++
        active.remove(key)
    }
}

/** Commands exposed to the feature facade; Android execution is supplied by a data adapter. */
interface OfflineDownloadPlatform191 {
    fun enqueue(url: String, title: String, filename: String, headers: Map<String, String>): Long
    fun snapshots(ids: List<Long>): Map<Long, OfflineDownloadSnapshot191>
    fun remove(id: Long)
}

/** Pure command coordinator shared by production orchestration and JVM tests. */
class OfflineDownloadLifecycle191(
    private val platform: OfflineDownloadPlatform191,
    val operationOwner: OfflineDownloadOperationOwner191 = OfflineDownloadOperationOwner191()
) {
    fun enqueue(token: OfflineDownloadOperationOwner191.Token, url: String, title: String, filename: String, headers: Map<String, String>): Long {
        check(operationOwner.owns(token)) { "Download operation is no longer owned" }
        val id = platform.enqueue(url, title, filename, headers)
        return id
    }

    fun snapshots(ids: List<Long>): Map<Long, OfflineDownloadSnapshot191> = platform.snapshots(ids)

    /** Invalidates an in-flight enqueue owner without touching persisted history. */
    fun cancel(key: String) { operationOwner.invalidate(key) }

    /** Deletes the platform transfer; the feature repository owns record/file deletion. */
    fun delete(id: Long) = platform.remove(id)
}
