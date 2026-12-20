package com.rabie.tv2.features.downloads.core

import android.app.Application
import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class OfflineRecordStore148Test {
    private val context: Context = RuntimeEnvironment.getApplication<Application>()
    private val store = OfflineRecordStore148()

    @Test fun roundTripsPersistedRowsAndLegacyFieldNames() {
        val rows = listOf(
            OfflineDownloadRecord148(11L, "key-a", "عنوان", "a.mp4", "movie"),
            OfflineDownloadRecord148(12L, "key-b", "Series", "b.mkv", "episode")
        )

        store.write(context, rows)

        assertEquals(rows, store.read(context))
    }

    @Test fun malformedPreferencePayloadFallsBackToEmptyLibrary() {
        context.getSharedPreferences("offline148", Context.MODE_PRIVATE)
            .edit().putString("items", "{invalid json").commit()

        assertTrue(store.read(context).isEmpty())
    }

    @Test fun clearingResumePositionDoesNotEraseOfflineLibraryRows() {
        val rows = listOf(OfflineDownloadRecord148(42L, "key", "Movie", "movie.mp4", "movie"))
        store.write(context, rows)
        context.getSharedPreferences("offline148", Context.MODE_PRIVATE)
            .edit().putLong("pos_42", 99L).commit()

        store.clearPosition(context, 42L)

        val preferences = context.getSharedPreferences("offline148", Context.MODE_PRIVATE)
        assertEquals(rows, store.read(context))
        assertTrue(!preferences.contains("pos_42"))
    }
}
