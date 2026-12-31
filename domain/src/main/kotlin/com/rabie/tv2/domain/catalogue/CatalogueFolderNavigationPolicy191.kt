package com.rabie.tv2.domain.catalogue

/** Pure navigation values applied by the Android host when a catalogue folder is opened. */
object CatalogueFolderNavigationPolicy191 {
    data class Entry(
        val modeAfterEnter: String?,
        val categoryToSelect: String?,
        val parentIdToPush: String,
    )

    fun enter(
        currentMode: String,
        contentType: () -> String?,
        category: String?,
        parentId: String?,
    ): Entry = Entry(
        modeAfterEnter = if (currentMode == "fav" || currentMode == "history") {
            if (contentType() == "movie") "movie" else "series"
        } else null,
        categoryToSelect = category,
        parentIdToPush = parentId ?: "root",
    )
}
