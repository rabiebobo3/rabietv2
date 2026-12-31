package com.rabie.tv2.data.sources.stalker

import com.rabie.tv2.domain.model.ChannelRecord;

/** Legacy season identity/defaults, independent from catalogue storage and Activity. */
class StalkerSeasonFolderMapper<T : ChannelRecord>(private val createEntry: () -> T) {
    fun resolve(seriesId: String, parentId: String, genre: String, cover: String,
                itemId: String, name: String, seasonNumber: String, explicitSeasonId: String,
                index: Int, find: (String) -> T?, nextOrder: () -> Int, emit: (T) -> Unit): T {
        val group = genre.ifEmpty { "عام" }
        val key = itemId.ifEmpty { seasonNumber.ifEmpty { name.ifEmpty { index.toString() } } }
        val folderId = "season_" + seriesId + "_" + key
        val existing = find(folderId)
        if (existing != null) return existing
        val streamId = explicitSeasonId.ifEmpty { itemId.ifEmpty { seasonNumber.ifEmpty { key } } }
        val folder = createEntry()
        folder.n = name.ifEmpty { "موسم " + seasonNumber.ifEmpty { key } }
        folder.u = ""
        folder.g = group
        folder.l = cover
        folder.id = folderId
        folder.pid = parentId
        folder.isF = "1"
        folder.streamType = "season"
        folder.streamId = streamId
        folder.movieId = seriesId
        folder.seasonId = streamId
        folder.order = nextOrder()
        emit(folder)
        return folder
    }
}
