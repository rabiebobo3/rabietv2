package com.rabie.tv2.core.settings

import android.content.SharedPreferences
import com.rabie.tv2.domain.settings.SettingValue191
import com.rabie.tv2.domain.settings.SettingsRepository191
import com.rabie.tv2.domain.settings.SettingsSnapshot191
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import java.lang.reflect.Proxy

class SettingsFeatureAccess191Test {
    @Test fun applicationFactoryReceivesLegacyPreferencesAndSessionRefreshesFromRepository() {
        val preferences = Proxy.newProxyInstance(
            SharedPreferences::class.java.classLoader,
            arrayOf(SharedPreferences::class.java)
        ) { _, method, _ -> error("Unexpected SharedPreferences call: ${method.name}") } as SharedPreferences
        val repository = MemorySettingsRepository191()
        var supplied: SharedPreferences? = null
        SettingsFeatureAccess191.installRepositoryFactory { supplied = it; repository }

        val session = SettingsFeatureAccess191.from(preferences)
        assertSame(preferences, supplied)
        assertEquals("persisted", session.snapshot().text("theme"))
        assertEquals(true, session.snapshot().kidsModeEnabled)

        session.set("theme", SettingValue191.Text("updated"))
        assertEquals("updated", repository.read().text("theme"))
        session.close()
    }

    private class MemorySettingsRepository191 : SettingsRepository191 {
        private var snapshot = SettingsSnapshot191(
            kidsModeEnabled = true,
            values = mapOf("theme" to SettingValue191.Text("persisted"))
        )

        override fun read() = snapshot
        override fun setKidsModeEnabled(enabled: Boolean) = snapshot.copy(kidsModeEnabled = enabled).also { snapshot = it }
        override fun write(key: String, value: SettingValue191) = snapshot.copy(values = snapshot.values + (key to value)).also { snapshot = it }
        override fun remove(key: String) = snapshot.copy(values = snapshot.values - key).also { snapshot = it }
        override fun observe(listener: (SettingsSnapshot191) -> Unit): AutoCloseable = AutoCloseable { }
    }
}
