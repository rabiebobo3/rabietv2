package com.rabie.tv2.data.settings

import android.content.Context
import com.rabie.tv2.domain.settings.SettingValue191
import com.rabie.tv2.domain.settings.SettingsFeatureSession191
import com.rabie.tv2.core.storage.SettingsFeatureAccess191
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class SharedPreferencesSettingsRepository191Test {
    @Test fun readsAndWritesLegacyKidsModeKeyWithoutClearingOtherSettings() {
        val context = RuntimeEnvironment.getApplication()
        val preferences = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        preferences.edit().putString("namemap", "legacy-value").apply()
        val repository = SharedPreferencesSettingsRepository191(preferences)

        assertEquals(false, repository.read().kidsModeEnabled)
        assertTrue(repository.setKidsModeEnabled(true).kidsModeEnabled)
        assertEquals("legacy-value", preferences.getString("namemap", null))
        assertTrue(preferences.getBoolean("kids_mode", false))
    }

    @Test fun externalPreferenceChangesArePublishedAndCanBeUnregistered() {
        val context = RuntimeEnvironment.getApplication()
        val preferences = context.getSharedPreferences("settings_observer_test", Context.MODE_PRIVATE)
        val repository = SharedPreferencesSettingsRepository191(preferences)
        var observed: com.rabie.tv2.domain.settings.SettingsSnapshot191? = null
        val registration = repository.observe { observed = it }
        preferences.edit().putBoolean("kids_mode", true).commit()
        assertTrue(observed?.kidsModeEnabled == true)
        registration.close()
        observed = null
        preferences.edit().putBoolean("kids_mode", false).commit()
        assertNull(observed)
    }

    @Test fun serverSelectionAndAssignmentKeepTheirOriginalPreferenceNamespaces() {
        val context = RuntimeEnvironment.getApplication()
        val serverPreferences = context.getSharedPreferences("servers", Context.MODE_PRIVATE)
        val appPreferences = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        SettingsFeatureAccess191.write(serverPreferences, "active_server", SettingValue191.Text("server-17"))
        SettingsFeatureAccess191.write(appPreferences, "assigned_ids", SettingValue191.Text("server-17,server-22"))
        assertEquals("server-17", SettingsFeatureAccess191.readString(serverPreferences, "active_server", ""))
        assertEquals("server-17,server-22", SettingsFeatureAccess191.readString(appPreferences, "assigned_ids", ""))
        assertFalse(appPreferences.contains("active_server"))
        assertFalse(serverPreferences.contains("assigned_ids"))
    }

    @Test fun sessionReceivesExternalChangesAndReleasesSharedPreferencesListener() {
        val context = RuntimeEnvironment.getApplication()
        val preferences = context.getSharedPreferences("settings_session_observer_test", Context.MODE_PRIVATE)
        val session = SettingsFeatureSession191(SharedPreferencesSettingsRepository191(preferences))
        session.refresh()
        val seen = mutableListOf<Boolean>()
        val registration = session.observe { seen.add(it.flag("external", false)) }
        preferences.edit().putBoolean("external", true).commit()
        assertEquals(listOf(false, true), seen)
        registration.close()
        preferences.edit().putBoolean("external", false).commit()
        assertEquals(listOf(false, true), seen)
        session.close()
    }

    @Test fun dlnaRememberedTargetAndPlaybackResumeKeepLegacyKeysAndTypes() {
        val context = RuntimeEnvironment.getApplication()
        val preferences = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        preferences.edit().clear()
            .putString("dlna_last_name", "Living room")
            .putString("dlna_last_abs", "http://192.168.1.9/control")
            .putString("dlna_last_svc", "urn:schemas-upnp-org:service:AVTransport:1")
            .putLong("pos_channel-7", 987654L)
            .commit()

        assertEquals("Living room", SettingsFeatureAccess191.readString(preferences, "dlna_last_name", ""))
        assertEquals("http://192.168.1.9/control", SettingsFeatureAccess191.readString(preferences, "dlna_last_abs", ""))
        assertEquals("urn:schemas-upnp-org:service:AVTransport:1", SettingsFeatureAccess191.readString(preferences, "dlna_last_svc", ""))
        assertEquals(987654L, SettingsFeatureAccess191.readLong(preferences, "pos_channel-7", 0L))

        SettingsFeatureAccess191.write(preferences, "pos_channel-7", SettingValue191.Counter(123456L))
        assertEquals(123456L, preferences.getLong("pos_channel-7", 0L))
        assertTrue(preferences.contains("dlna_last_name"))
        assertTrue(preferences.contains("dlna_last_abs"))
        assertTrue(preferences.contains("dlna_last_svc"))
    }

    @Test fun typedSettingsRoundTripWithoutChangingLegacyKeysOrTypes() {
        val context = RuntimeEnvironment.getApplication()
        val preferences = context.getSharedPreferences("settings_typed_test", Context.MODE_PRIVATE)
        preferences.edit().clear().putString("legacy_text", "preserve").putLong("legacy_position", 4200L).apply()
        val repository = SharedPreferencesSettingsRepository191(preferences)
        repository.write("data_saver", SettingValue191.Flag(true))
        repository.write("user_q", SettingValue191.Whole(3))
        repository.write("aspect_mode", SettingValue191.Text("zoom"))
        repository.write("recent_set", SettingValue191.TextSet(setOf("a", "b")))

        val snapshot = repository.read()
        assertEquals(SettingValue191.Flag(true), snapshot.value("data_saver"))
        assertEquals(SettingValue191.Whole(3), snapshot.value("user_q"))
        assertEquals(SettingValue191.Text("zoom"), snapshot.value("aspect_mode"))
        assertEquals(SettingValue191.TextSet(setOf("a", "b")), snapshot.value("recent_set"))
        assertEquals("preserve", preferences.getString("legacy_text", null))
        assertEquals(4200L, preferences.getLong("legacy_position", 0L))

        repository.remove("data_saver")
        assertFalse(preferences.contains("data_saver"))
        assertTrue(preferences.contains("user_q"))
    }
}
