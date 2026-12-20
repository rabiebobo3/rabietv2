package com.rabie.tv2.data.database

import android.content.Context
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import com.rabie.tv2.domain.model.ChannelRecord
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@RunWith(RobolectricTestRunner::class)
class WatchHistoryDatabase191Test {
    private lateinit var context: Context
    private lateinit var preferences: android.content.SharedPreferences

    @Before fun resetState() {
        context = RuntimeEnvironment.getApplication()
        preferences = context.getSharedPreferences("watch-history-test", Context.MODE_PRIVATE)
        context.deleteDatabase("rabietv2_library.db")
        preferences.edit().clear().commit()
    }

    @After fun cleanUp() {
        preferences.edit().clear().commit()
        context.deleteDatabase("rabietv2_library.db")
    }

    @Test fun firstReadMigratesLegacyJsonAndSubsequentReadsPreferDatabase() {
        preferences.edit().putString("watch_history", """[{"n":"legacy","u":"url"}]""").commit()
        val store = WatchHistoryDatabase191(context, preferences)
        try {
            assertEquals("legacy", store.load().single().n)
            preferences.edit().putString("watch_history", "[]").commit()
            assertEquals("legacy", store.load().single().n)
        } finally {
            store.close()
        }
    }

    @Test fun saveUpdatesDatabaseAndKeepsLegacyRollbackCopy() {
        preferences.edit().putString("unrelated", "preserve-me").commit()
        val store = WatchHistoryDatabase191(context, preferences)
        val row = ChannelRecord().apply { n = "saved"; u = "saved-url"; watchedAt = 88L }

        try {
            store.save(listOf(row))

            assertEquals("saved", store.load().single().n)
            assertEquals(88L, store.load().single().watchedAt)
            assertTrue(preferences.getString("watch_history", "")!!.contains("saved-url"))
            assertNotNull(preferences.getString("watch_history", null))
            assertEquals("preserve-me", preferences.getString("unrelated", null))
        } finally {
            store.close()
        }
    }
}
