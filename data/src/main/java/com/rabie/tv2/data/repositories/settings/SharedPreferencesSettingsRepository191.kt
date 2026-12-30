package com.rabie.tv2.data.repositories.settings

import android.content.SharedPreferences
import com.rabie.tv2.domain.settings.SettingValue191
import com.rabie.tv2.domain.settings.SettingsRepository191
import com.rabie.tv2.domain.settings.SettingsSnapshot191

/** Android adapter for legacy preference namespaces; key names and stored types are not rewritten. */
class SharedPreferencesSettingsRepository191(
    private val preferences: SharedPreferences
) : SettingsRepository191 {
    override fun read(): SettingsSnapshot191 {
        val values = LinkedHashMap<String, SettingValue191>()
        preferences.all.forEach { (key, raw) -> toDomainValue(raw)?.let { values[key] = it } }
        val kids = (values[KEY_KIDS_MODE] as? SettingValue191.Flag)?.value ?: false
        return SettingsSnapshot191(kidsModeEnabled = kids, values = values)
    }

    override fun setKidsModeEnabled(enabled: Boolean): SettingsSnapshot191 =
        write(KEY_KIDS_MODE, SettingValue191.Flag(enabled))

    override fun write(key: String, value: SettingValue191): SettingsSnapshot191 {
        require(key.isNotBlank()) { "Setting key must not be blank" }
        val editor = preferences.edit()
        put(editor, key, value)
        editor.apply()
        return read()
    }

    /** One Editor/apply preserves legacy multi-key mutation atomicity. */
    override fun writeAll(values: Map<String, SettingValue191>): SettingsSnapshot191 {
        require(values.keys.all { it.isNotBlank() }) { "Setting keys must not be blank" }
        val editor = preferences.edit()
        values.forEach { (key, value) -> put(editor, key, value) }
        editor.apply()
        return read()
    }

    override fun remove(key: String): SettingsSnapshot191 {
        preferences.edit().remove(key).apply()
        return read()
    }

    override fun observe(listener: (SettingsSnapshot191) -> Unit): AutoCloseable {
        val observer = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> listener(read()) }
        preferences.registerOnSharedPreferenceChangeListener(observer)
        return AutoCloseable { preferences.unregisterOnSharedPreferenceChangeListener(observer) }
    }

    private fun put(editor: SharedPreferences.Editor, key: String, value: SettingValue191) {
        when (value) {
            is SettingValue191.Text -> editor.putString(key, value.value)
            is SettingValue191.Flag -> editor.putBoolean(key, value.value)
            is SettingValue191.Whole -> editor.putInt(key, value.value)
            is SettingValue191.Counter -> editor.putLong(key, value.value)
            is SettingValue191.Decimal -> editor.putFloat(key, value.value)
            is SettingValue191.TextSet -> editor.putStringSet(key, value.value.toSet())
        }
    }

    private fun toDomainValue(raw: Any?): SettingValue191? = when (raw) {
        is String -> SettingValue191.Text(raw)
        is Boolean -> SettingValue191.Flag(raw)
        is Int -> SettingValue191.Whole(raw)
        is Long -> SettingValue191.Counter(raw)
        is Float -> SettingValue191.Decimal(raw)
        is Set<*> -> if (raw.all { it is String }) SettingValue191.TextSet(raw.filterIsInstance<String>().toSet()) else null
        else -> null
    }

    private companion object { const val KEY_KIDS_MODE = "kids_mode" }
}
