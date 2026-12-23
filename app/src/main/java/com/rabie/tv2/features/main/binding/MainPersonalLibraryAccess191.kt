package com.rabie.tv2.features.main.binding

/** Main-only persistence capability; the Favorites implementation is selected by App composition. */
internal interface MainPersonalLibraryAccess191 {
    fun loadDeletedItems()
    fun saveDeletedItems()
}
