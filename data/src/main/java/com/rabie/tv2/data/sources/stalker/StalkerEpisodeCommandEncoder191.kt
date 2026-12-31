package com.rabie.tv2.data.sources.stalker

import org.json.JSONObject
import android.util.Base64

/** Builds the legacy Base64 JSON command sent to Stalker create_link requests. */
object StalkerEpisodeCommandEncoder191 {
    fun encode(seriesId: String, seasonNumber: String): String {
        val command = JSONObject()
        try { command.put("series_id", Integer.parseInt(seriesId)) }
        catch (_: Exception) { command.put("series_id", seriesId) }
        try { command.put("season_num", Integer.parseInt(seasonNumber)) }
        catch (_: Exception) { command.put("season_num", seasonNumber) }
        command.put("type", "series")
        return Base64.encodeToString(command.toString().toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
    }
}
