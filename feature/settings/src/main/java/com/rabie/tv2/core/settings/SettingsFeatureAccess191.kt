package com.rabie.tv2.core.settings

import android.content.Context
import android.content.SharedPreferences
import com.rabie.tv2.domain.settings.SettingValue191
import com.rabie.tv2.domain.settings.SettingsFeatureSession191
import com.rabie.tv2.domain.settings.SettingsRepository191

/** Composition boundary for a legacy preference namespace. */
object SettingsFeatureAccess191 {
    @Volatile private var repositoryFactory: ((SharedPreferences) -> SettingsRepository191)? = null

    /** Installed once by the Android application composition root; keeps the Settings feature independent of Data. */
    fun installRepositoryFactory(factory: (SharedPreferences) -> SettingsRepository191) {
        repositoryFactory = factory
    }

    fun from(preferences: SharedPreferences): SettingsFeatureSession191 =
        SettingsFeatureSession191(
            checkNotNull(repositoryFactory) { "Settings repository factory was not installed by the application" }
                .invoke(preferences)
        ).also { it.refresh() }

    fun from(context: Context): SettingsFeatureSession191 = from(
        context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
    )

    /** Preserve SharedPreferences.contains semantics even for unsupported/legacy value types. */
    fun contains(preferences: SharedPreferences, key: String): Boolean = preferences.contains(key)

    fun readBoolean(preferences: SharedPreferences, key: String, default: Boolean): Boolean =
        (from(preferences).value(key) as? SettingValue191.Flag)?.value ?: default

    fun readInt(preferences: SharedPreferences, key: String, default: Int): Int =
        (from(preferences).value(key) as? SettingValue191.Whole)?.value ?: default

    fun readLong(preferences: SharedPreferences, key: String, default: Long): Long =
        (from(preferences).value(key) as? SettingValue191.Counter)?.value ?: default

    fun readString(preferences: SharedPreferences, key: String, default: String): String =
        (from(preferences).value(key) as? SettingValue191.Text)?.value ?: default

    fun readFloat(preferences: SharedPreferences, key: String, default: Float): Float =
        (from(preferences).value(key) as? SettingValue191.Decimal)?.value ?: default

    fun readStringSet(preferences: SharedPreferences, key: String, default: Set<String>): Set<String> =
        (from(preferences).value(key) as? SettingValue191.TextSet)?.value ?: default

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

    fun writeAll(preferences: SharedPreferences, values: Map<String, SettingValue191>) {
        from(preferences).setAll(values)
    }

    fun remove(preferences: SharedPreferences, key: String) {
        from(preferences).remove(key)
    }
}
