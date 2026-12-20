package com.rabie.tv2.data.sources.stalker

import com.rabie.tv2.domain.model.ChannelRecord;
import java.util.concurrent.atomic.AtomicInteger;
import org.json.JSONArray;
import org.json.JSONObject;

/** Provider tree classification with explicit folder/episode/request ports. No UI or storage ownership. */
class StalkerSeriesProcessor<T : ChannelRecord>(
    private val resolveFolder: (String, String, String, String, Int) -> T,
    private val addNested: (JSONArray, T) -> Int,
    private val addEpisode: (JSONObject, String, Int) -> Boolean,
    private val fetchSeason: (T, () -> Unit) -> Unit
) {
    fun process(items: JSONArray, onDone: () -> Unit): Int { var created: Int = 0; var seasonsToFetch: MutableList<T> = ArrayList(); for (i in 0 until items!!.length()) { try { var item: JSONObject = items!!.optJSONObject(i); if (item == null) continue; var id: String = item.optString(      "id"      ,       ""      ); var name: String = item.optString(      "name"      ,       ""      ); var cmd: String = item.optString(      "cmd"      ,       ""      ); var explicitSeasonId: String = item.optString(      "season_id"      ,       ""      ); var seasonNumber: String = item.optString(      "season_number"      , item.optString(      "season_num"      ,       ""      )); var episodeNumber: String = item.optString(      "episode_number"      , item.optString(      "series_number"      ,       ""      )); var nested: JSONArray = item.optJSONArray(      "series"      ); if (nested == null) nested = item.optJSONArray(      "episodes"      ); if (nested == null) nested = item.optJSONArray(      "seasons"      ); var isSeasonStr: String = item.optString(      "is_season"      ,       ""      ); var hasEpisodeMarkers: Boolean = !episodeNumber.isEmpty() || item.has(      "episode_id"      ) || item.has(      "series_number"      ) || item.has(      "episode_number"      ); var isSeason: Boolean = !hasEpisodeMarkers && (item.optBoolean(      "is_season"      , false) || isSeasonStr.equals(      "1"      ) || isSeasonStr.equals(      "true"      , ignoreCase = true) || !explicitSeasonId.isEmpty() || !seasonNumber.isEmpty() || nested != null || (cmd.isEmpty() && (name!!.contains(      "موسم"      ) || name!!.toLowerCase()!!.contains(      "season"      )))); if (nested != null && nested.length() > 0) { var seasonFolder: T = resolveFolder(id, name, seasonNumber, explicitSeasonId, i); created++; created += addNested(nested, seasonFolder); } else if (isSeason) { var seasonFolder: T = resolveFolder(id, name, seasonNumber, explicitSeasonId, i); created++; seasonsToFetch.add(seasonFolder); } else if (!cmd.isEmpty()) { var seasonIdForEpisode: String = (if (!explicitSeasonId.isEmpty()) explicitSeasonId else seasonNumber); if (addEpisode(item, seasonIdForEpisode, i)) created++; } } catch (e: Exception) {} }; if (!seasonsToFetch.isEmpty()) { var remaining: AtomicInteger = AtomicInteger(seasonsToFetch.size); for (season in seasonsToFetch) fetchSeason(season) { if (remaining.decrementAndGet() == 0) onDone() }; } else onDone(); return created; }

    companion object {
        fun addEpisodes(items: JSONArray?, addEpisode: (JSONObject, Int) -> Boolean): Int {
            if (items == null) return 0
            var count = 0
            for (index in 0 until items.length()) {
                try {
                    val item = items.optJSONObject(index) ?: continue
                    if (addEpisode(item, index)) count++
                } catch (_: Exception) {}
            }
            return count
        }
    }
}
