package com.rabie.tv2.domain.catalogue

import com.rabie.tv2.domain.model.ChannelRecord

/** Pure legacy expansion rule used by the side panel for direct and nested episodes. */
object CatalogueSideEpisodePolicy191 {
    fun isExpandableSideRow(channel: ChannelRecord): Boolean =
        channel.isF == "1" || channel.streamType == "series" || channel.streamType == "season"

    fun collect(rootId: String, channels: List<ChannelRecord>): List<ChannelRecord> {
        if (rootId.isEmpty()) return emptyList()
        val result = ArrayList<ChannelRecord>()
        for (channel in channels) {
            if (channel.isDeleted || rootId == channel.id) continue
            if (rootId == channel.pid && channel.streamType == "episode") {
                result.add(channel)
            } else if (rootId == channel.pid && channel.isF == "1") {
                for (episode in channels) {
                    if (!episode.isDeleted && channel.id == episode.pid && episode.streamType == "episode") {
                        result.add(episode)
                    }
                }
            }
        }
        return result
    }
}
