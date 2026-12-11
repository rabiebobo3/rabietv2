package com.rabie.tv2.domain.catalogue

/** Storage boundary and save sequencing; snapshots own restoration policy, adapters own platform effects. */
interface SmartCacheRepository<T> {
    fun load(serverId: String, ttlMillis: Long, onReadError: (Throwable) -> Unit,
             onOversized: () -> Unit): SmartCacheSnapshot<T>?
    fun save(serverId: String, nextChunk: (Int, Int) -> MutableList<T>, categories: SmartCacheSnapshot<T>)
    fun delete(serverId: String)
    fun isValid(serverId: String, ttlMillis: Long): Boolean
    /** Save sequencing only. Platform collections, preferences and logging stay caller supplied. */
    interface SavePort<T> {
        val refreshing: Boolean
        val serverId: String
        fun categories(): SmartCacheSnapshot<T>
        fun repository(): SmartCacheRepository<T>
        fun chunk(start: Int, count: Int): MutableList<T>
        val preferencesReady: Boolean
        fun markSaved(cacheId: String)
        fun saved()
        fun failed(error: Throwable)
    }

    companion object {
        /** Load catches Throwable, while validity/deletion intentionally catch only Exception. */
        fun <T> load191(fresh: () -> Boolean, repository: () -> SmartCacheRepository<T>,
            serverId: () -> String, ttlMillis: () -> Long,
            onReadError: (Throwable) -> Unit, onOversized: () -> Unit,
            restore: (SmartCacheSnapshot<T>) -> Boolean, failed: (Throwable) -> Unit): Boolean {
            try {
                if (!fresh()) return false
                val restoredCache = repository().load(serverId(), ttlMillis(), onReadError, onOversized) ?: return false
                return restore(restoredCache)
            } catch (error: Throwable) { failed(error); return false }
        }

        fun <T> valid191(fresh: () -> Boolean, repository: () -> SmartCacheRepository<T>,
            serverId: () -> String, ttlMillis: () -> Long): Boolean = try {
            fresh() && repository().isValid(serverId(), ttlMillis())
        } catch (_: Exception) { false }

        fun <T> delete191(repository: () -> SmartCacheRepository<T>, serverId: () -> String,
            preferencesReady: () -> Boolean, removeTimestamp: (String) -> Unit) {
            try {
                repository().delete(serverId())
                val cacheId = serverId().ifEmpty { "default" }
                if (preferencesReady()) removeTimestamp(cacheId)
            } catch (_: Exception) {}
        }

        fun indexFresh191(isStalker: () -> Boolean, readTimestamp: () -> Long,
            nowMillis: () -> Long, ttlMillis: () -> Long): Boolean {
            if (!isStalker()) return true
            val fetched = readTimestamp()
            if (fetched <= 0L) return true
            val age = nowMillis() - fetched
            return age >= 0 && age < ttlMillis()
        }

        /** Original screen policy: live reads, lazy repository/chunks and no additional rollback. */
        fun <T> save191(port: SavePort<T>) {
            if (port.refreshing) return
            try {
                val cacheId = if (port.serverId.isEmpty()) "default" else port.serverId
                val categories = port.categories()
                port.repository().save(port.serverId, { start, count -> port.chunk(start, count) }, categories)
                if (port.preferencesReady) port.markSaved(cacheId)
                port.saved()
            } catch (error: Throwable) { port.failed(error) }
        }
    }

}
