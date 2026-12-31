package com.rabie.tv2.features.downloads.core

import android.content.Context
import com.rabie.tv2.core.settings.SettingsFeatureAccess191
import com.rabie.tv2.domain.settings.SettingValue191
import com.rabie.tv2.domain.settings.SettingsRepository191
import com.rabie.tv2.domain.settings.SettingsSnapshot191
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class OfflinePlaybackSession148Test {
    private val context: Context = RuntimeEnvironment.getApplication()

    @Test fun resumeWritesKeepTypedValueAndOriginalOfflineNamespace() {
        val repository = MemorySettingsRepository()
        var receivedPreferences: android.content.SharedPreferences? = null
        SettingsFeatureAccess191.installRepositoryFactory { preferences ->
            receivedPreferences = preferences
            repository
        }
        val session = OfflinePlaybackSession148(context)

        session.savePosition(23L, 9_500L, playbackEnded = false)
        assertEquals(SettingValue191.Counter(9_500L), repository.read().value("pos_23"))
        assertSame(context.getSharedPreferences("offline148", Context.MODE_PRIVATE), receivedPreferences)

        session.savePosition(23L, 12_000L, playbackEnded = true)
        assertEquals(SettingValue191.Counter(0L), repository.read().value("pos_23"))
    }

    @Test fun kidsModePreventsResolvingAnOfflinePlaybackEntry() {
        val repository = MemorySettingsRepository(SettingsSnapshot191(kidsModeEnabled = true))
        SettingsFeatureAccess191.installRepositoryFactory { repository }

        val error = try {
            OfflinePlaybackSession148(context).resolve(404L)
            null
        } catch (caught: java.io.IOException) {
            caught
        }

        assertEquals("ألغِ وضع الأطفال بالرقم السري قبل فتح تنزيلاتي", error?.message)
    }

    private class MemorySettingsRepository(initial: SettingsSnapshot191 = SettingsSnapshot191()) : SettingsRepository191 {
        private var snapshot = initial
        override fun read() = snapshot
        override fun setKidsModeEnabled(enabled: Boolean): SettingsSnapshot191 = snapshot.copy(kidsModeEnabled = enabled).also { snapshot = it }
        override fun write(key: String, value: SettingValue191): SettingsSnapshot191 = snapshot.copy(values = snapshot.values + (key to value)).also { snapshot = it }
        override fun remove(key: String): SettingsSnapshot191 = snapshot.copy(values = snapshot.values - key).also { snapshot = it }
        override fun observe(listener: (SettingsSnapshot191) -> Unit): AutoCloseable = AutoCloseable { }
    }
}
