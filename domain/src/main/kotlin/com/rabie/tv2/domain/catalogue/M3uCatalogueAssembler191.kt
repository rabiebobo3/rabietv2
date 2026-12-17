package com.rabie.tv2.domain.catalogue

import com.rabie.tv2.domain.model.ChannelKind191
import com.rabie.tv2.domain.model.ChannelRecord
import java.util.Collections
import java.util.UUID

/**
 * Owns the M3U-to-catalogue projection policy. It is deliberately independent from
 * Android, Activity, networking and presentation. The supplied store remains the shared
 * mutable catalogue instance used by the legacy UI and playback adapters.
 */
class M3uCatalogueAssembler191(
    private val store: CatalogueStore191<ChannelRecord>,
    private val isKidsMode: () -> Boolean,
    private val isAdultContent: (ChannelRecord) -> Boolean
) {
    // Match the existing M3U reader: do not clear the Stalker category maps.
    fun clearForLoad() {
        store.database.clear(); store.live.clear(); store.movie.clear(); store.series.clear()
        store.m3uSeriesFolders.clear(); store.m3uSeasonFolders.clear()
    }

    fun add(record: ChannelRecord) {
        val c = record
        if (isKidsMode() && isAdultContent(c)) return
        if (c.id.isEmpty()) c.id = "m3u_" + UUID.randomUUID().toString()
        if (c.g.isEmpty()) c.g = "عام"
        if (c.pid.isEmpty()) c.pid = "root"

        var type = c.streamType.toLowerCase()
        if (c.isF == "1" || type == "series" || type == "season") {
            if (type.isEmpty()) c.streamType = if (c.pid != "root") "season" else "series"
            if (c.streamId.isEmpty()) c.streamId = c.id
            if (c.streamType == "season" && c.movieId.isEmpty() && c.pid != "root") c.movieId = c.pid
            synchronized(store.database) { store.database.add(c) }
            if (ChannelKind191.classify(c) == "series") {
                store.series.getOrPut(c.g) { Collections.synchronizedList(ArrayList<ChannelRecord>()) }.add(c)
            }
            return
        }

        if (type != "movie" && type != "live") {
            val episode = M3uEpisodeClassifier191.classify(c.n, c.g)
            if (episode != null) {
                val seriesFolder = getOrCreateSeries(c.g, episode.seriesName, c.l)
                val seasonFolder = getOrCreateSeason(seriesFolder, episode.seasonNumber, c.l)
                c.pid = seasonFolder.id
                c.streamType = "episode"
                c.movieId = seriesFolder.streamId
                c.seasonId = episode.seasonNumber.toString()
                if (seriesFolder.l.isEmpty()) seriesFolder.l = c.l
                if (seasonFolder.l.isEmpty()) seasonFolder.l = c.l
            }
        }

        synchronized(store.database) { store.database.add(c) }
        val kind = ChannelKind191.classify(c)
        val target = when (kind) {
            "movie" -> store.movie
            "series" -> store.series
            else -> store.live
        }
        target.getOrPut(c.g) { ArrayList<ChannelRecord>() }.add(c)
    }

    private fun getOrCreateSeries(groupValue: String, nameValue: String, logoValue: String): ChannelRecord {
        val group = groupValue.ifEmpty { "عام" }
        val name = nameValue.ifEmpty { group }
        val key = "$group|$name"
        val existing = store.m3uSeriesFolders[key]
        if (existing != null) {
            if (existing.l.isEmpty() && logoValue.isNotEmpty()) existing.l = logoValue
            return existing
        }
        val folder = ChannelRecord().apply {
            n = name; u = ""; g = group; l = logoValue
            id = "m3u_series_" + Integer.toHexString(key.hashCode())
            pid = "root"; isF = "1"; streamType = "series"; streamId = id
            order = store.database.size
        }
        synchronized(store.database) { store.database.add(folder) }
        store.series.getOrPut(group) { Collections.synchronizedList(ArrayList<ChannelRecord>()) }.add(folder)
        store.m3uSeriesFolders[key] = folder
        return folder
    }

    private fun getOrCreateSeason(seriesFolder: ChannelRecord, seasonNumber: Int, logoValue: String): ChannelRecord {
        val key = "${seriesFolder.id}|$seasonNumber"
        val existing = store.m3uSeasonFolders[key]
        if (existing != null) {
            if (existing.l.isEmpty() && logoValue.isNotEmpty()) existing.l = logoValue
            return existing
        }
        val folder = ChannelRecord().apply {
            n = "الموسم $seasonNumber"; u = ""; g = seriesFolder.g; l = logoValue
            id = "m3u_season_${seriesFolder.id}_$seasonNumber"
            pid = seriesFolder.id; isF = "1"; streamType = "season"
            streamId = seasonNumber.toString(); movieId = seriesFolder.streamId
            seasonId = seasonNumber.toString(); order = store.database.size
        }
        synchronized(store.database) { store.database.add(folder) }
        store.m3uSeasonFolders[key] = folder
        return folder
    }
}
