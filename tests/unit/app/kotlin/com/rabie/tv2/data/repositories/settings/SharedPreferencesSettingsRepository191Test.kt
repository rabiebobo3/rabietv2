package com.rabie.tv2.data.repositories.settings

import android.content.Context
import com.rabie.tv2.domain.settings.SettingValue191
import com.rabie.tv2.domain.settings.SettingsFeatureSession191
import com.rabie.tv2.core.settings.SettingsFeatureAccess191
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class SharedPreferencesSettingsRepository191Test {
    @Before fun installSettingsAdapter() {
        SettingsFeatureAccess191.installRepositoryFactory { SharedPreferencesSettingsRepository191(it) }
    }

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

    @Test fun catalogueAndPlaybackLegacySettingsKeepTheirOriginalTypesAndContainsSemantics() {
        val context = RuntimeEnvironment.getApplication()
        val preferences = context.getSharedPreferences("settings_catalogue_compat_test", Context.MODE_PRIVATE)
        preferences.edit().clear()
            .putString("last_group_live", "News")
            .putString("namemap", "{\"m\":\"old\"}")
            .putString("shadow_mem9", "{\"sport\":\"News\"}")
            .putBoolean("tmdb_channel-1", false)
            .putLong("stalker_page_epoch_server-1", 9L)
            .commit()

        assertEquals("News", SettingsFeatureAccess191.readString(preferences, "last_group_live", ""))
        assertEquals("{\"m\":\"old\"}", SettingsFeatureAccess191.readString(preferences, "namemap", ""))
        assertEquals("{\"sport\":\"News\"}", SettingsFeatureAccess191.readString(preferences, "shadow_mem9", "{}"))
        assertTrue(SettingsFeatureAccess191.contains(preferences, "tmdb_channel-1"))
        assertFalse(SettingsFeatureAccess191.readBoolean(preferences, "tmdb_channel-1", true))
        assertEquals(9L, SettingsFeatureAccess191.readLong(preferences, "stalker_page_epoch_server-1", 0L))

        SettingsFeatureAccess191.write(preferences, "last_group_live", SettingValue191.Text("Sports"))
        SettingsFeatureAccess191.write(preferences, "tmdb_channel-1", SettingValue191.Flag(true))
        SettingsFeatureAccess191.write(preferences, "stalker_page_epoch_server-1", SettingValue191.Counter(10L))
        assertEquals("Sports", preferences.getString("last_group_live", null))
        assertTrue(preferences.getBoolean("tmdb_channel-1", false))
        assertEquals(10L, preferences.getLong("stalker_page_epoch_server-1", 0L))
        assertEquals("{\"m\":\"old\"}", preferences.getString("namemap", null))
        assertEquals("{\"sport\":\"News\"}", preferences.getString("shadow_mem9", null))
    }

    @Test fun multiKeySettingsWriteKeepsLongTypesAndUnrelatedValues() {
        val context = RuntimeEnvironment.getApplication()
        val preferences = context.getSharedPreferences("settings_batch_test", Context.MODE_PRIVATE)
        preferences.edit().clear().putString("unrelated", "keep").putLong("page_time", 1L).putLong("index_time", 2L).commit()

        SettingsFeatureAccess191.writeAll(preferences, linkedMapOf(
            "page_time" to SettingValue191.Counter(11L),
            "index_time" to SettingValue191.Counter(22L)
        ))

        assertEquals(11L, preferences.getLong("page_time", 0L))
        assertEquals(22L, preferences.getLong("index_time", 0L))
        assertEquals("keep", preferences.getString("unrelated", null))
    }

    @Test fun prayerAndOfflineResumePreferencesKeepSeparateNamespacesAndLegacyTypes() {
        val context = RuntimeEnvironment.getApplication()
        val prayer = context.getSharedPreferences("prayer_ui", Context.MODE_PRIVATE)
        val offline = context.getSharedPreferences("offline148", Context.MODE_PRIVATE)
        prayer.edit().clear().putString("city", "سطيف").putString("lat", "36.1911").putString("lon", "5.4137").commit()
        offline.edit().clear().putLong("pos_42", 54321L).commit()

        assertEquals("سطيف", SettingsFeatureAccess191.readString(prayer, "city", ""))
        assertEquals("36.1911", SettingsFeatureAccess191.readString(prayer, "lat", ""))
        assertEquals("5.4137", SettingsFeatureAccess191.readString(prayer, "lon", ""))
        assertEquals(54321L, SettingsFeatureAccess191.readLong(offline, "pos_42", 0L))

        SettingsFeatureAccess191.writeAll(prayer, linkedMapOf(
            "city" to SettingValue191.Text("الجزائر العاصمة"),
            "lat" to SettingValue191.Text("36.7538"),
            "lon" to SettingValue191.Text("3.0588")
        ))
        SettingsFeatureAccess191.write(offline, "pos_42", SettingValue191.Counter(98765L))
        assertEquals("الجزائر العاصمة", prayer.getString("city", null))
        assertEquals("36.7538", prayer.getString("lat", null))
        assertEquals("3.0588", prayer.getString("lon", null))
        assertEquals(98765L, offline.getLong("pos_42", 0L))
        assertFalse(prayer.contains("pos_42"))
        assertFalse(offline.contains("city"))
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
