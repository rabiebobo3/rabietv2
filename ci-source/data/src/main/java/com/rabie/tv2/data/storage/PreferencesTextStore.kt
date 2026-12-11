package com.rabie.tv2.data.storage

import android.content.SharedPreferences;
import com.rabie.tv2.domain.storage.TextStore;

/** Only this adapter knows Android preferences and asynchronous apply semantics. */
class PreferencesTextStore(private val preferences: SharedPreferences) : TextStore {
    override fun read(key: String, defaultValue: String?): String? =
        preferences.getString(key, defaultValue)

    override fun write(key: String, value: String) {
        preferences.edit().putString(key, value).apply()
    }
}
