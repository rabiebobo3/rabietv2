package com.rabie.tv2.domain.favorites

import com.rabie.tv2.domain.model.ChannelRecord

/** Persistence port for the user's personal library. Implementations belong to Data. */
interface PersonalLibraryPersistence191<T : ChannelRecord> {
    fun loadFavorites(): MutableList<T>
    fun saveFavorites(items: List<T>)
    fun loadWatchHistory(): MutableList<T>
    fun saveWatchHistory(items: List<T>)
    fun loadDeletedItems(): MutableList<T>
    fun loadDeletedGroups(): MutableList<String>
    /** Implementations preserve the legacy single-editor write transaction. */
    fun saveDeletedState(items: List<T>, groups: List<String>)
}
