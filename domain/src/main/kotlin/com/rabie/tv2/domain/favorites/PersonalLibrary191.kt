package com.rabie.tv2.domain.favorites

import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.history.WatchHistory191
/** Screen-scoped personal library, independent of Activity, Android and serialization.
 * Legacy identity/copy/dedup/100-entry behavior is intentional; persistence happens after mutation.
 */
class PersonalLibrary191<T : ChannelRecord>(
    private val create: () -> T,
    private val saveFavs: () -> Unit,
    private val saveWatchHistory: () -> Unit,
    private val now: () -> Long = System::currentTimeMillis,
    historyOwner: WatchHistory191<T>? = null
) {
    var favList: MutableList<T> = ArrayList()
    private val historyOwner = historyOwner ?: WatchHistory191(create, saveWatchHistory, now)
    var watchHistory: MutableList<T>
        get() = historyOwner.items
        set(value) { historyOwner.items = value }
    var deletedItems: MutableList<T> = ArrayList()
    var deletedGroups: MutableList<String> = ArrayList()

    fun addToWatchHistory(c: T) = historyOwner.record(c)

fun favKey(c: T): String { if (c == null) return       ""      ; if (c.id != null && !c.id.isEmpty()) return c.id; if (c.u != null && !c.u.isEmpty()) return       "u:"       + c.u; if (c.n != null) return       "n:"       + c.n; return       ""      ; }

fun isFav(c: T): Boolean { var k: String = favKey(c); if (k.isEmpty()) return false; for (f in favList) if (k.equals(favKey(f))) return true; return false; }

fun toggleFavFor(c: T): Boolean { if (c == null) return false; var added: Boolean = false; var k: String = favKey(c); var idx: Int = -1; for (i in 0 until favList.size) if (k.equals(favKey(favList.get(i)))) { idx = i; break; }; if (idx != -1) { favList.removeAt(idx); added = false; } else { var copy: T = create(); copy.n = c.n; copy.u =(if (c.u != null) c.u else     ""    ); copy.g = c.g; copy.l = c.l; copy.id = c.id; copy.pid = c.pid; copy.isF = c.isF; copy.streamType = c.streamType; copy.streamId = c.streamId; copy.desc = c.desc; copy.rating = c.rating; copy.year = c.year; copy.movieId = c.movieId; copy.seasonId = c.seasonId; copy.cmd = c.cmd; favList.add(copy); added = true; }; saveFavs(); return added; }

    fun hideItem(item: T) { item.isDeleted = true; deletedItems.add(item) }

    fun isGroupDeleted(groupName: String): Boolean = deletedGroups.contains(groupName)

    // Long-press uses the original live list and permits duplicate references in deletedItems.
    fun hideGroup(groupName: String, target: () -> Map<String, MutableList<T>>) {
        if (!deletedGroups.contains(groupName)) deletedGroups.add(groupName)
        val targetItems = target().get(groupName)
        if (targetItems != null) for (item in targetItems) if (!item.isDeleted) {
            item.isDeleted = true; deletedItems.add(item)
        }
    }

    // Multi-hide used a snapshot and guarded deletedItems.contains: do not unify these semantics.
    fun hideGroupSnapshot(groupName: String, target: () -> Map<String, MutableList<T>>) {
        if (!deletedGroups.contains(groupName)) deletedGroups.add(groupName)
        val targetItems = target().get(groupName) ?: ArrayList<T>()
        for (item in ArrayList(targetItems)) if (!item.isDeleted) {
            item.isDeleted = true; if (!deletedItems.contains(item)) deletedItems.add(item)
        }
    }

    fun restoreGroup(groupName: String, snapshot: () -> List<T>): Int? {
        if (groupName == null || groupName.isEmpty()) return null
        deletedGroups.remove(groupName)
        val toRestore: MutableList<T> = ArrayList()
        for (item in ArrayList(deletedItems)) if (groupName.equals(item.g)) {
            item.isDeleted = false; toRestore.add(item)
        }
        deletedItems.removeAll(toRestore)
        for (c in snapshot()) if (groupName.equals(c.g)) c.isDeleted = false
        return toRestore.size
    }

    fun restoreItem(item: T, database: () -> MutableList<T>, type: (T) -> String,
                    target: (String) -> MutableMap<String, MutableList<T>>) {
        deletedItems.remove(item); item.isDeleted = false; database().add(item)
        val kind = type(item)
        target(kind).getOrPut(item.g) { ArrayList() }.add(item)
    }

    fun restoreAll(snapshot: () -> List<T>) {
        for (item in ArrayList(deletedItems)) item.isDeleted = false
        deletedItems.clear(); deletedGroups.clear()
        for (c in snapshot()) c.isDeleted = false
    }
}
