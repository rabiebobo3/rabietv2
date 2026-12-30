package com.rabie.tv2.features.home

import com.rabie.tv2.features.home.HomePreferences191

import android.content.Context
import android.content.SharedPreferences
import com.rabie.tv2.core.settings.SettingsFeatureAccess191
import com.rabie.tv2.core.storage.HomePicksPreferences191
import com.rabie.tv2.domain.settings.SettingValue191
import com.rabie.tv2.domain.settings.SettingsFeatureSession191
import com.rabie.tv2.domain.settings.SettingsRepository191
import com.rabie.tv2.domain.settings.SettingsSnapshot191
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [28])
class HomePreferences191Test {
    private class SharedPreferencesRepository(private val store: SharedPreferences) : SettingsRepository191 {
        override fun read(): SettingsSnapshot191 = SettingsSnapshot191(values = store.all.mapNotNull { (key, raw) ->
            val value = when (raw) {
                is String -> SettingValue191.Text(raw)
                is Boolean -> SettingValue191.Flag(raw)
                is Int -> SettingValue191.Whole(raw)
                is Long -> SettingValue191.Counter(raw)
                is Float -> SettingValue191.Decimal(raw)
                is Set<*> -> SettingValue191.TextSet(raw.filterIsInstance<String>().toSet())
                else -> null
            }
            value?.let { key to it }
        }.toMap())

        override fun setKidsModeEnabled(enabled: Boolean) = write("kids_mode", SettingValue191.Flag(enabled))
        override fun write(key: String, value: SettingValue191): SettingsSnapshot191 {
            val editor = store.edit()
            when (value) {
                is SettingValue191.Text -> editor.putString(key, value.value)
                is SettingValue191.Flag -> editor.putBoolean(key, value.value)
                is SettingValue191.Whole -> editor.putInt(key, value.value)
                is SettingValue191.Counter -> editor.putLong(key, value.value)
                is SettingValue191.Decimal -> editor.putFloat(key, value.value)
                is SettingValue191.TextSet -> editor.putStringSet(key, value.value)
            }
            editor.commit()
            return read()
        }
        override fun remove(key: String): SettingsSnapshot191 { store.edit().remove(key).commit(); return read() }
        override fun observe(listener: (SettingsSnapshot191) -> Unit): AutoCloseable = AutoCloseable { }
    }

    private lateinit var context: Context

    @Before fun setUp() {
        context = RuntimeEnvironment.getApplication()
        SettingsFeatureAccess191.installRepositoryFactory { SharedPreferencesRepository(it) }
        context.getSharedPreferences("home_ui", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("fb_session", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test fun backgroundAndSavedPicksKeepLegacyKeysAndValues() {
        val preferences = HomePreferences191(context)
        assertEquals(0, preferences.background())
        preferences.chooseBackground(4)
        assertEquals(4, preferences.background())
        preferences.setCustomBackground()
        assertEquals(-1, preferences.background())
        preferences.savePicks(setOf("movie-1", "series-2"))
        assertEquals(setOf("movie-1", "series-2"), preferences.savedPicks())
        preferences.clearPicks()
        assertTrue(preferences.savedPicks().isEmpty())
    }

    @Test fun categoryPinsPreserveDualFormatAndToggleSemantics() {
        val preferences = context.getSharedPreferences("home_ui", Context.MODE_PRIVATE)
        preferences.edit().putStringSet("picks", linkedSetOf("live|news"))
            .putString("picks_str", "legacy,mirror").commit()
        val pins = HomePicksPreferences191(preferences)
        assertTrue(pins.contains("live", "news"))
        assertTrue(pins.toggle("movie", "comedy"))
        assertEquals(setOf("live|news", "movie|comedy"), preferences.getStringSet("picks", emptySet()))
        assertEquals(setOf("live|news", "movie|comedy"), preferences.getString("picks_str", null)!!.split(",").toSet())
        assertFalse(pins.toggle("live", "news"))
        assertEquals(setOf("movie|comedy"), preferences.getStringSet("picks", emptySet()))
    }

    @Test fun homePathsAndSignedInUserUseExistingAppLocations() {
        context.getSharedPreferences("fb_session", Context.MODE_PRIVATE).edit().putString("username", "samir").commit()
        val preferences = HomePreferences191(context)
        assertEquals("home_summary.json", preferences.summaryFile().name)
        assertEquals("home_bg_custom.jpg", preferences.customBackgroundFile().name)
        assertEquals("samir", preferences.signedInUser())
    }
}
