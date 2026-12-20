package com.rabie.tv2.features.sources.binding

import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.sources.XtreamSessionState191

/** Series episode mapping workflow, isolated from HTTP and category loading. */
internal interface XtreamEpisodePort191 {
    fun readEpisodes(response: String?, session: XtreamSessionState191, seriesId: String,
        genreName: String, coverImage: String, encode: (String) -> String,
        seasonFolderId: (String) -> String, exists: (String) -> Boolean,
        nextOrder: () -> Int, allow: (ChannelRecord) -> Boolean,
        emit: (ChannelRecord) -> Unit)
}
