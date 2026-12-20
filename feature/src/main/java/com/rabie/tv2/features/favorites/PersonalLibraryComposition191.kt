package com.rabie.tv2.features.favorites

import com.rabie.tv2.features.favorites.binding.PersonalLibraryComposition191Scope191

import com.rabie.tv2.domain.model.ChannelRecord
import com.google.gson.reflect.TypeToken
import android.content.Context.MODE_PRIVATE
import com.rabie.tv2.features.favorites.storage.PersonalLibraryPreferences191

internal fun PersonalLibraryComposition191Scope191.libraryPreferences191() = com.rabie.tv2.features.favorites.storage.PersonalLibraryPreferences191(
    personalLibrary191, { screenPreferences191.settingsPref }, { getSharedPreferences("p", MODE_PRIVATE) },
    object : TypeToken<List<ChannelRecord>>() {}.type,
    watchHistoryPersistence191()
)
