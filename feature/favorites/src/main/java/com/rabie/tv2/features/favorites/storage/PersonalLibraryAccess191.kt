package com.rabie.tv2.features.favorites.storage

/** Main-only persistence capability; the Favorites implementation is selected by App composition. */
interface PersonalLibraryAccess191 {
    fun loadDeletedItems()
    fun saveDeletedItems()
}
