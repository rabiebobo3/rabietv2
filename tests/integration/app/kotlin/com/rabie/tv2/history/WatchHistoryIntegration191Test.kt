package com.rabie.tv2.history

import android.content.Context
import com.rabie.tv2.data.database.WatchHistoryDatabase191
import com.rabie.tv2.domain.history.WatchHistory191
import com.rabie.tv2.domain.model.ChannelRecord
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** Cross-layer contract: Domain record policy persists and reloads through the Data adapter. */
@RunWith(RobolectricTestRunner::class)
class WatchHistoryIntegration191Test {
    private lateinit var context: Context
    private lateinit var preferences: android.content.SharedPreferences
    private lateinit var persistence: WatchHistoryDatabase191

    @Before fun setUp() {
        context = RuntimeEnvironment.getApplication()
        preferences = context.getSharedPreferences("watch-history-integration", Context.MODE_PRIVATE)
        preferences.edit().clear().commit()
        context.deleteDatabase("rabietv2_library.db")
        persistence = WatchHistoryDatabase191(context, preferences)
    }

    @After fun tearDown() {
        persistence.close()
        preferences.edit().clear().commit()
        context.deleteDatabase("rabietv2_library.db")
    }

    @Test fun domainRecordIsPersistedNewestFirstAndRestoredByDataAdapter() {
        val policy = WatchHistory191(::ChannelRecord, { persistence.save(policyItems) }, now = { 42L })
        policyItems = policy.items

        policy.record(ChannelRecord().apply { n = "First"; u = "url:first" })
        policy.record(ChannelRecord().apply { n = "Second"; u = "url:second" })
        policy.record(ChannelRecord().apply { n = "First refreshed"; u = "url:first" })

        assertEquals(listOf("First refreshed", "Second"), persistence.load().map { it.n })
        assertEquals(listOf(42L, 42L), persistence.load().map { it.watchedAt })
    }

    private var policyItems: MutableList<ChannelRecord> = ArrayList()
}
