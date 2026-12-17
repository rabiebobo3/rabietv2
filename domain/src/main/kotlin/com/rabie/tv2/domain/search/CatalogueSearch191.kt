package com.rabie.tv2.domain.search

import com.rabie.tv2.domain.model.ChannelRecord;
import com.rabie.tv2.domain.sources.*
/** Search filtering and voice selection policy. UI owns only rendering, messages and dispatch. */
class CatalogueSearch191<T : ChannelRecord>(
    private val session: SearchSession191,
    private val diagnostics: (Exception) -> Unit = {}
) {
    enum class Notice { NONE, PLAY, SUGGESTIONS, NOT_FOUND, CHOOSE }
    data class Decision<T>(val matches: MutableList<T>, val suggestions: MutableList<T>?,
        val pick: T?, val notice: Notice, val clearAfter: Long?)

    fun source(mode: String, favorites: List<T>, history: List<T>, groups: Collection<List<T>>, database: List<T>): List<T> {
        if (mode == "fav") return favorites
        if (mode == "history") return history
        val source = arrayListOf<T>()
        groups.forEach { source.addAll(it) }
        for (entry in database) if (entry.pid != null && entry.pid != "root" && !source.contains(entry)) source.add(entry)
        return source
    }

    fun search(query: String, source: List<T>, voice: Boolean, current: () -> Boolean = { true },
               allow: (T) -> Boolean): Decision<T> {
        fun stale() = Decision<T>(arrayListOf(), null, null, Notice.NONE, null)
        if (!current()) return stale()
        val q = session.normAr(query.trim())
        val tokens = if (q.contains(" ")) q.split(" ") else emptyList()
        val filtered = arrayListOf<T>()
        for (c in source) {
            if (!current()) return stale()
            if (c.isDeleted || !allow(c)) continue
            var matches = false
            if (c.n != null) {
                val name = session.normAr(c.n)
                if (name.isNotEmpty()) {
                    if (name.contains(q)) matches = true
                    else if (tokens.size > 1) matches = tokens.all { it.length < 2 || name.contains(it) }
                }
            }
            if (!matches && c.g != null && session.normAr(c.g).contains(q)) matches = true
            if (matches) filtered.add(c)
        }
        if (!current()) return stale()
        if (!voice) return Decision(filtered, null, null, Notice.NONE, null)
        if (filtered.isEmpty()) {
            val latin = session.arToLat(q)
            var best: T? = null; var ratio = 0f
            val suggestions = arrayListOf<T>()
            try {
                for (c in source) {
                    if (!current()) return stale()
                    if (c.isDeleted || c.n == null || !allow(c)) continue
                    val r = if (latin.isEmpty()) 0f else session.latBest(c, latin)
                    if (r > ratio) { ratio = r; best = c }
                    if (r >= 0.45f && suggestions.size < 12) suggestions.add(c)
                }
            } catch (error: Exception) { diagnostics(error) }
            if (!current()) return stale()
            if (best != null && ratio >= 0.70f) return Decision(filtered, null, best, Notice.PLAY, 900)
            if (suggestions.isNotEmpty()) return Decision(filtered, suggestions, null, Notice.SUGGESTIONS, 1600)
            return Decision(filtered, null, null, Notice.NOT_FOUND, 1600)
        }
        if (!current()) return stale()
        var pick: T? = null
        if (filtered.size == 1) pick = filtered[0]
        else {
            pick = filtered.firstOrNull { session.normAr(it.n) == q }
            if (pick == null) {
                var starts = 0
                for (c in filtered) if (session.normAr(c.n).startsWith(q)) { starts++; pick = c }
                if (starts != 1) pick = null
            }
        }
        return if (pick != null) Decision(filtered, null, pick, Notice.PLAY, 900)
        else Decision(filtered, null, null, Notice.CHOOSE, null)
    }
}
