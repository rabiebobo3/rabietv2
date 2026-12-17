package com.rabie.tv2.presentation.catalogue

import java.util.Stack;
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.domain.account.*

/**
 * One mutable catalogue presentation owner per screen. Not domain or persisted application state.
 * Keeps legacy values, mutable collection identity and independent assignments without navigation,
 * validation, reset, copy, lifecycle or threading policy. Rendering remains the adapter's job.
 */
class CatalogueScreenState<T> {
    /** Progress belongs to this screen instance, never a retained provider session.
     * Preserve original integer arithmetic (including overflow) and independent assignments.
     * The caller owns guards, UI updates, callbacks and the 140/260ms scheduling.
     */
    val loading = LoadingProgress191()

    class LoadingProgress191 {
        var shown = 0
        var cap = 32
        var bumps = 0

        fun begin() { shown = 0; cap = 32; bumps = 0 }
        fun bump() { bumps++; cap = Math.min(92, 32 + bumps * 12) }
        fun complete() { shown = 100 }
        fun advance(): Boolean {
            if (shown < cap) {
                shown += Math.max(1, (cap - shown) / 5)
                if (shown > cap) shown = cap
                return true
            }
            return false
        }
    }

    var items: MutableList<T> = ArrayList()
    var history: Stack<String> = Stack()
    var category: String = ""
    var mode: String = "live"
    var parentId: String = "root"

    /** Search owns one immutable-in-time snapshot of the visible list for the duration
     * of a search interaction. Repeated keystrokes must not replace that first snapshot.
     * The list elements themselves are intentionally not cloned (legacy item identity).
     */
    var searchActive: Boolean = false
        private set
    private var preSearchItems: MutableList<T> = ArrayList()

    fun beginSearch(currentItems: List<T>) {
        if (!searchActive) preSearchItems = ArrayList(currentItems)
        searchActive = true
    }

    /** Returns a fresh mutable presentation list, then releases the saved references. */
    fun restoreSearch(): MutableList<T>? {
        if (!searchActive) return null
        // An empty snapshot is still a real snapshot; null means no active search to restore.
        val restored = ArrayList(preSearchItems)
        preSearchItems.clear()
        searchActive = false
        return restored
    }

    /** Leaving the catalogue/search context discards the snapshot without rendering it. */
    fun clearSearch() {
        preSearchItems.clear()
        searchActive = false
    }
}
