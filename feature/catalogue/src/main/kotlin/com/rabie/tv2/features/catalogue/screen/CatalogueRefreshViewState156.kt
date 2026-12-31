package com.rabie.tv2.features.catalogue.screen

/** Screen-scoped owner for the browse snapshot kept while a catalogue refresh is in flight. */
class CatalogueRefreshViewState156 {
    var snapshot: RefreshView156? = null
        private set

    /** Captures the exact current browse context; callers provide only platform-derived view facts. */
    fun capture(
        mode: String,
        category: String,
        parentId: String,
        parents: List<String>,
        firstItem: Int,
        focusedGroup: Boolean
    ): RefreshView156 = RefreshView156(
        mode = mode,
        category = category,
        pid = parentId,
        parents = parents.toList(),
        firstItem = firstItem.coerceAtLeast(0),
        focusedGroup = focusedGroup
    ).also { snapshot = it }

    /** Consumes a snapshot exactly once, preserving the legacy clear-before-restore ordering. */
    fun take(): RefreshView156? = snapshot.also { snapshot = null }

    fun clear() {
        snapshot = null
    }
}
