package com.rabie.tv2.features.favorites.storage

import com.rabie.tv2.domain.favorites.PersonalLibrary191
import com.rabie.tv2.domain.favorites.PersonalLibraryPersistence191
import com.rabie.tv2.domain.model.ChannelRecord

/** Feature-facing facade over the Domain persistence port; platform and serialization stay in Data. */
class PersonalLibraryPreferences191<T : ChannelRecord>(
    private val library: PersonalLibrary191<T>,
    private val persistence: PersonalLibraryPersistence191<T>
) {
    fun loadFavs() { library.favList = persistence.loadFavorites() }
    fun loadWatchHistory() { library.watchHistory = persistence.loadWatchHistory() }
    fun loadDeletedItems() {
        library.deletedItems = persistence.loadDeletedItems()
        library.deletedGroups = persistence.loadDeletedGroups()
    }

    fun saveFavs() = persistence.saveFavorites(library.favList)
    fun saveWatchHistory() = persistence.saveWatchHistory(library.watchHistory)
    fun saveDeletedItems() = persistence.saveDeletedState(library.deletedItems, library.deletedGroups)
}
