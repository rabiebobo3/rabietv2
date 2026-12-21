package com.rabie.tv2.data.repositories.favorites

import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.rabie.tv2.domain.favorites.PersonalLibraryPersistence191
import com.rabie.tv2.domain.history.WatchHistoryPersistence191
import com.rabie.tv2.domain.model.ChannelRecord
import java.lang.reflect.Type

/**
 * Data adapter for the legacy favourites, hidden items/groups, and watch-history stores.
 * Keeps the old preference names, JSON shape, lazy reads, and apply transaction boundaries.
 */
class SharedPreferencesPersonalLibraryStore191<T : ChannelRecord>(
    private val settings: () -> SharedPreferences,
    private val favourites: () -> SharedPreferences,
    private val channelListType: Type,
    private val watchHistoryPersistence: WatchHistoryPersistence191<T>? = null
) : PersonalLibraryPersistence191<T> {
    override fun loadFavorites(): MutableList<T> =
        decode(favourites().getString(KEY_FAVOURITES, EMPTY_JSON)!!)

    override fun saveFavorites(items: List<T>) {
        favourites().edit().putString(KEY_FAVOURITES, Gson().toJson(items)).apply()
    }

    override fun loadWatchHistory(): MutableList<T> {
        val persistence = watchHistoryPersistence
        if (persistence != null) return persistence.load()
        return decode(settings().getString(KEY_WATCH_HISTORY, EMPTY_JSON) ?: "")
    }

    override fun saveWatchHistory(items: List<T>) {
        val persistence = watchHistoryPersistence
        if (persistence != null) persistence.save(items)
        else settings().edit().putString(KEY_WATCH_HISTORY, Gson().toJson(items)).apply()
    }

    override fun loadDeletedItems(): MutableList<T> =
        decode(settings().getString(KEY_DELETED_ITEMS, EMPTY_JSON) ?: "")

    override fun loadDeletedGroups(): MutableList<String> =
        // The former non-null list assignment raised NPE when legacy JSON decoded to null.
        Gson().fromJson<MutableList<String>?>(settings().getString(KEY_DELETED_GROUPS, EMPTY_JSON) ?: "", STRING_LIST_TYPE)
            ?: throw NullPointerException("Legacy deleted-groups JSON decoded to null")

    override fun saveDeletedState(items: List<T>, groups: List<String>) {
        settings().edit()
            .putString(KEY_DELETED_ITEMS, Gson().toJson(items))
            .putString(KEY_DELETED_GROUPS, Gson().toJson(groups))
            .apply()
    }

    private fun decode(json: String): MutableList<T> =
        // Preserve the legacy NPE boundary instead of silently repairing null/empty documents.
        Gson().fromJson<MutableList<T>?>(json, channelListType)
            ?: throw NullPointerException("Legacy personal-library JSON decoded to null")

    private companion object {
        const val KEY_FAVOURITES = "f"
        const val KEY_WATCH_HISTORY = "watch_history"
        const val KEY_DELETED_ITEMS = "deleted_items"
        const val KEY_DELETED_GROUPS = "deleted_groups"
        const val EMPTY_JSON = "[]"
        val STRING_LIST_TYPE: Type = object : TypeToken<List<String>>() {}.type
    }
}
