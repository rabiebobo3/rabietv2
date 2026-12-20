package com.rabie.tv2.core.storage

import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.rabie.tv2.domain.favorites.PersonalLibrary191;
import com.rabie.tv2.domain.history.WatchHistoryPersistence191;
import com.rabie.tv2.domain.model.ChannelRecord;
import java.lang.reflect.Type;
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*

/** Exact legacy keys, JSON type and apply transaction boundaries; no eager reads or caching. */
internal class PersonalLibraryPreferences191<T : ChannelRecord>(
    private val library: PersonalLibrary191<T>,
    private val settings: () -> SharedPreferences,
    private val favourites: () -> SharedPreferences,
    private val channelListType: Type,
    private val watchHistoryPersistence: WatchHistoryPersistence191<T>? = null
) {
fun loadFavs() { var j: String = favourites().getString("f", "[]")!!; library.favList = Gson().fromJson(j, channelListType); if (library.favList == null) library.favList = ArrayList(); }

fun loadWatchHistory() { val persistence = watchHistoryPersistence; if (persistence != null) { library.watchHistory = persistence.load(); return; }; var j: String? = settings().getString(      "watch_history"      ,       "[]"      ) ?:     ""    ; library.watchHistory = Gson().fromJson(j, channelListType); if (library.watchHistory == null) library.watchHistory = ArrayList(); }

fun saveFavs() { favourites().edit().putString(      "f"      , Gson().toJson(library.favList)).apply(); }

fun saveWatchHistory() { val persistence = watchHistoryPersistence; if (persistence != null) persistence.save(library.watchHistory) else settings().edit().putString(      "watch_history"      , Gson().toJson(library.watchHistory)).apply(); }

fun loadDeletedItems() { var json: String? = settings().getString(      "deleted_items"      ,       "[]"      ) ?:     ""    ; library.deletedItems = Gson().fromJson(json, channelListType); if (library.deletedItems == null) library.deletedItems = ArrayList(); var groupsJson: String? = settings().getString(      "deleted_groups"      ,       "[]"      ) ?:     ""    ; library.deletedGroups = Gson().fromJson(groupsJson, object : TypeToken<List<String>>() {}.getType()); if (library.deletedGroups == null) library.deletedGroups = ArrayList(); }

fun saveDeletedItems() { settings().edit().putString(      "deleted_items"      , Gson().toJson(library.deletedItems)).putString(      "deleted_groups"      , Gson().toJson(library.deletedGroups)).apply(); }

}
