package com.rabie.tv2.core.storage

import android.content.Context
import android.content.SharedPreferences
import com.rabie.tv2.data.settings.SharedPreferencesSettingsRepository191
import com.rabie.tv2.domain.settings.SettingValue191
import com.rabie.tv2.domain.settings.SettingsFeatureSession191

/** Composition boundary for a legacy preference namespace. */
object SettingsFeatureAccess191 {
    fun from(preferences: SharedPreferences): SettingsFeatureSession191 =
        SettingsFeatureSession191(SharedPreferencesSettingsRepository191(preferences)).also { it.refresh() }

    fun from(context: Context): SettingsFeatureSession191 = from(
        context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
    )

    fun readBoolean(preferences: SharedPreferences, key: String, default: Boolean): Boolean =
        runCatching { preferences.getBoolean(key, default) }.getOrNull() ?: default

    fun readInt(preferences: SharedPreferences, key: String, default: Int): Int =
        runCatching { preferences.getInt(key, default) }.getOrNull() ?: default

    fun readLong(preferences: SharedPreferences, key: String, default: Long): Long =
        runCatching { preferences.getLong(key, default) }.getOrNull() ?: default

    fun readString(preferences: SharedPreferences, key: String, default: String): String =
        runCatching { preferences.getString(key, default) }.getOrNull() ?: default

    fun readFloat(preferences: SharedPreferences, key: String, default: Float): Float =
        runCatching { preferences.getFloat(key, default) }.getOrNull() ?: default

    fun readStringSet(preferences: SharedPreferences, key: String, default: Set<String>): Set<String> =
        runCatching { preferences.getStringSet(key, default)?.toSet() }.getOrNull() ?: default

    fun observe(preferences: SharedPreferences, listener: (com.rabie.tv2.domain.settings.SettingsSnapshot191) -> Unit): AutoCloseable {
        val session = from(preferences)
        val registration = session.observe(listener = listener)
        return AutoCloseable {
            registration.close()
            session.close()
        }
    }

    fun write(preferences: SharedPreferences, key: String, value: SettingValue191) {
        from(preferences).set(key, value)
    }

    fun remove(preferences: SharedPreferences, key: String) {
        from(preferences).remove(key)
    }
}
