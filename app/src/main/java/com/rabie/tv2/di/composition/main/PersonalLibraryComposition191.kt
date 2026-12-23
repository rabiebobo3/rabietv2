package com.rabie.tv2.di.composition.main

import android.content.Context.MODE_PRIVATE
import com.google.gson.reflect.TypeToken
import com.rabie.tv2.data.repositories.favorites.SharedPreferencesPersonalLibraryStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.features.favorites.binding.PersonalLibraryComposition191Scope191
import com.rabie.tv2.features.favorites.storage.PersonalLibraryPreferences191
import com.rabie.tv2.features.main.binding.MainPersonalLibraryAccess191
import com.rabie.tv2.features.favorites.storage.PersonalLibraryPreferences191

/** Android/Data adapter construction is kept at the Main composition boundary. */
internal fun PersonalLibraryComposition191Scope191.libraryPreferences191() = PersonalLibraryPreferences191(
    personalLibrary191,
    SharedPreferencesPersonalLibraryStore191(
        { screenPreferences191.settingsPref },
        { getSharedPreferences("p", MODE_PRIVATE) },
        object : TypeToken<List<ChannelRecord>>() {}.type,
        watchHistoryPersistence191()
    )
)

internal fun PersonalLibraryComposition191Scope191.mainLibraryAccess191(): MainPersonalLibraryAccess191 {
    val preferences = libraryPreferences191()
    return object : MainPersonalLibraryAccess191 {
        override fun loadDeletedItems() = preferences.loadDeletedItems()
        override fun saveDeletedItems() = preferences.saveDeletedItems()
    }
}
