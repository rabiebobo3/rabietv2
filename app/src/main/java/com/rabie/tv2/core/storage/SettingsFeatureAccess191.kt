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
        try { preferences.getBoolean(key, default) } catch (_: ClassCastException) { default }

    fun readInt(preferences: SharedPreferences, key: String, default: Int): Int =
        try { preferences.getInt(key, default) } catch (_: ClassCastException) { default }

    fun readLong(preferences: SharedPreferences, key: String, default: Long): Long =
        try { preferences.getLong(key, default) } catch (_: ClassCastException) { default }

    fun readString(preferences: SharedPreferences, key: String, default: String): String =
        try { preferences.getString(key, default) ?: default } catch (_: ClassCastException) { default }

    fun readFloat(preferences: SharedPreferences, key: String, default: Float): Float =
        try { preferences.getFloat(key, default) } catch (_: ClassCastException) { default }

    fun readStringSet(preferences: SharedPreferences, key: String, default: Set<String>): Set<String> =
        try { preferences.getStringSet(key, default) ?: default } catch (_: ClassCastException) { default }

    fun observe(preferences: SharedPreferences, listener: (com.rabie.tv2.domain.settings.SettingsSnapshot191) -> Unit): AutoCloseable {
        val session = from(preferences)
        val registration = session.observe(listener = listener)
        return AutoCloseable {
            registration.close()
            session.close()
        }
    }

    fun write(preferences: SharedPreferences, key: String, value: SettingValue191) {
        require(key.isNotBlank())
        val editor = preferences.edit()
        when (value) {
            is SettingValue191.Text -> editor.putString(key, value.value)
            is SettingValue191.Flag -> editor.putBoolean(key, value.value)
            is SettingValue191.Whole -> editor.putInt(key, value.value)
            is SettingValue191.Counter -> editor.putLong(key, value.value)
            is SettingValue191.Decimal -> editor.putFloat(key, value.value)
            is SettingValue191.TextSet -> editor.putStringSet(key, value.value.toSet())
        }
        editor.apply()
    }

    fun remove(preferences: SharedPreferences, key: String) {
        require(key.isNotBlank())
        preferences.edit().remove(key).apply()
    }
}
