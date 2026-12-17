package com.rabie.tv2.domain.catalogue
import com.rabie.tv2.domain.account.*

/** One per-screen owner of refresh bookkeeping and completion decisions.
 * Platform effects remain supplied by the caller. No new leases or catches.
 */
class CatalogueRefreshState191 {
    var active = false
    var providerStarted = false
    var server = ""
    var generation = 0
    var rollback: (() -> Unit)? = null
    var panelCommit: (() -> Unit)? = null
    val expected = hashSetOf<String>()
    val done = hashSetOf<String>()

    /** Prepare all refresh rollback effects before publishing the rollback handle.
     * Captures are ordered and may throw. No catch, compensating action, or deep copy.
     * Only the epoch key/value are returned; provider credentials remain in undo closures.
     */
    fun <S> captureRollback191(readServers: () -> S, activeServer: () -> String,
        readLong: (String) -> Long, captureSession: () -> (() -> Unit),
        captureXtream: () -> (() -> Unit), captureCatalogue: () -> (() -> Unit),
        saveServers: (S) -> Unit, restoreTimes: (String, Long, String, Long) -> Unit): Pair<String, Long> {
        val oldServers = readServers()
        val pageEpochKey = "stalker_page_epoch_" + activeServer()
        val oldPageEpoch = readLong(pageEpochKey)
        val indexTimeKey = "stalker_index_time_" + activeServer()
        val oldIndexTime = readLong(indexTimeKey)
        val restoreSession = captureSession()
        val restoreXtream = captureXtream()
        val restoreCatalogue = captureCatalogue()
        rollback = {
            restoreCatalogue(); saveServers(oldServers)
            restoreTimes(pageEpochKey, oldPageEpoch, indexTimeKey, oldIndexTime)
            restoreSession()
            restoreXtream()
        }
        return Pair(pageEpochKey, oldPageEpoch)
    }

    /** Capture shallow catalogue copies in the original order. At rollback, use current
     * collection references per access, but restore auxiliary maps into their captured objects.
     * Do not combine monitors, deep-copy items or add rollback/error handling here.
     */
    fun <T> captureCatalogue191(database: () -> MutableList<T>, snapshotDatabase: () -> List<T>,
        live: () -> MutableMap<String, MutableList<T>>, movie: () -> MutableMap<String, MutableList<T>>,
        series: () -> MutableMap<String, MutableList<T>>,
        snapshotGroups: (Map<String, MutableList<T>>) -> Map<String, List<T>>,
        captureMaps: () -> List<() -> Unit>): () -> Unit {
        val oldDatabase = snapshotDatabase()
        val oldLive = snapshotGroups(live()); val oldMovie = snapshotGroups(movie()); val oldSeries = snapshotGroups(series())
        val restores = captureMaps()
        return {
            synchronized(database()) { database().clear(); database().addAll(oldDatabase) }
            synchronized(live()) { live().clear(); for ((k, v) in oldLive) live()[k] = ArrayList(v) }
            synchronized(movie()) { movie().clear(); for ((k, v) in oldMovie) movie()[k] = ArrayList(v) }
            synchronized(series()) { series().clear(); for ((k, v) in oldSeries) series()[k] = ArrayList(v) }
            restores.forEach { it() }
        }
    }

    fun <K, V> snapshotMap191(map: MutableMap<K, V>): () -> Unit {
        val copy = synchronized(map) { LinkedHashMap(map) }
        return { synchronized(map) { map.clear(); map.putAll(copy) } }
    }

    fun valid191(capturedGeneration: Int, activeServer: () -> String, finishing: () -> Boolean): Boolean =
        active && capturedGeneration == generation && activeServer() == server && !finishing()

    fun recordPart191(part: String, delivered: () -> Boolean,
        hasDatabase: () -> Boolean, finish: (Boolean) -> Unit) {
        if (part.isNotEmpty()) {
            if (!delivered()) finish(false)
            else { done.add(part); if (done.containsAll(expected)) finish(hasDatabase()) }
        }
    }

    fun finish191(success: Boolean, activeServer: () -> String, clearView: () -> Unit,
        trace: (String) -> Unit, succeeded: () -> Unit, failed: ((() -> Unit)?) -> Unit) {
        if (!active) return
        val same = server == activeServer()
        active = false; providerStarted = false; generation++
        val savedRollback = rollback; rollback = null
        val savedCommit = panelCommit; panelCommit = null
        if (!same) { clearView(); return }
        trace(if (success) "network_success" else "network_failed_rollback")
        if (success) { savedCommit?.invoke(); succeeded() }
        else { failed(savedRollback) }
    }
}
