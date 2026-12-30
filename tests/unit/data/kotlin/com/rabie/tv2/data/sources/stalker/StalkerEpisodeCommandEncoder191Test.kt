package com.rabie.tv2.data.sources.stalker

import android.util.Base64
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class StalkerEpisodeCommandEncoder191Test {
    private fun decode(encoded: String): JSONObject = JSONObject(
        String(Base64.decode(encoded, Base64.DEFAULT), Charsets.UTF_8)
    )

    @Test fun numericSeriesAndSeasonStayNumbers() {
        val command = decode(StalkerEpisodeCommandEncoder191.encode("123", "4"))
        assertEquals(123, command.getInt("series_id"))
        assertEquals(4, command.getInt("season_num"))
        assertEquals("series", command.getString("type"))
    }

    @Test fun nonNumericIdentifiersStayStrings() {
        val command = decode(StalkerEpisodeCommandEncoder191.encode("series_abc", "S-2"))
        assertEquals("series_abc", command.getString("series_id"))
        assertEquals("S-2", command.getString("season_num"))
        assertEquals("series", command.getString("type"))
    }
}
