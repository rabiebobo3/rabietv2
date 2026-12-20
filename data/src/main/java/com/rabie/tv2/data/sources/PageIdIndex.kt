package com.rabie.tv2.data.sources

/** One response's duplicate index, seeded lazily at delivery (not at request dispatch).
 * A later queued page must see IDs emitted by earlier pages. Owned by one parser worker.
 */
class PageIdIndex(private val existing: () -> Iterable<String>) {
    private var ids: HashSet<String>? = null
    fun isDuplicate(id: String): Boolean {
        val current = ids ?: HashSet<String>().also { set ->
            set.addAll(existing())
            ids = set
        }
        return !current.add(id)
    }
}
