package com.rabie.tv2.domain.catalogue

import com.rabie.tv2.domain.model.ChannelRecord
import java.util.Collections

/** Selects and filters the full side-panel catalogue projection without Android views. */
data class CatalogueSidePanelResult191<T : ChannelRecord>(
    val items: List<T>,
    val clearExpandedId: Boolean = false,
    val deletedCategory: Boolean = false
)

object CatalogueSidePanelProjection191 {
    fun <T : ChannelRecord> project(
        channelReady: Boolean,
        currentType: String,
        currentGroup: String?,
        currentMovieId: String?,
        expandedId: String?,
        mode: String,
        category: String,
        parentId: String,
        kidsMode: Boolean,
        deletedGroups: Set<String>,
        movieMap: () -> Map<String, MutableList<T>>,
        seriesMap: () -> Map<String, MutableList<T>>,
        liveMap: () -> Map<String, MutableList<T>>,
        databaseSnapshot: () -> List<T>,
        expandedEpisodes: (String) -> List<T>,
        snapshotGroup: (MutableList<T>) -> List<T>,
        getType: (T) -> String,
        isAdultContent: (T) -> Boolean
    ): CatalogueSidePanelResult191<T> {
        val result = ArrayList<T>()
        var clearExpandedId = false
        fun allowed(channel: T): Boolean = !kidsMode || !isAdultContent(channel)

        val videoSide = channelReady && (currentType == "movie" || currentType == "episode" || currentType == "series")
        if (videoSide) {
            if (expandedId != null) {
                val expanded = expandedEpisodes(expandedId)
                if (expanded.isNotEmpty()) result.addAll(expanded) else clearExpandedId = true
            }
            if (result.isEmpty() && currentType == "episode" && !currentMovieId.isNullOrEmpty()) {
                for (channel in databaseSnapshot()) {
                    if (channel.streamType == "episode" && channel.movieId == currentMovieId &&
                        !channel.isDeleted && allowed(channel)) result.add(channel)
                }
            }
            if (result.isEmpty()) {
                val source = if (currentType == "movie") currentGroup?.let { movieMap()[it] } else currentGroup?.let { seriesMap()[it] }
                if (source != null) {
                    for (channel in snapshotGroup(source)) if (!channel.isDeleted && allowed(channel)) result.add(channel)
                }
                if (result.isEmpty()) {
                    for (channel in databaseSnapshot()) {
                        val expectedType = if (currentType == "movie") "movie" else "series"
                        if (channel.groupMatches(currentGroup) && !channel.isDeleted &&
                            channel.streamType == expectedType && allowed(channel)) result.add(channel)
                    }
                }
            }
        } else if (parentId != "root") {
            for (channel in databaseSnapshot()) {
                if (channel.parentMatches(parentId) && !channel.isDeleted && allowed(channel)) result.add(channel)
            }
        } else {
            if (category in deletedGroups) return CatalogueSidePanelResult191(emptyList(), clearExpandedId, deletedCategory = true)
            val source = when (mode) {
                "movie" -> movieMap()[category]
                "series" -> seriesMap()[category]
                else -> liveMap()[category]
            }
            if (source != null) for (channel in source) if (allowed(channel)) result.add(channel)
            if (result.isEmpty()) {
                for (channel in databaseSnapshot()) {
                    if (channel.groupMatches(category) && channel.parentMatches("root") && !channel.isDeleted &&
                        getType(channel) == mode && allowed(channel)) result.add(channel)
                }
            }
        }
        Collections.sort(result, Comparator { left, right -> Integer.compare(left.order, right.order) })
        return CatalogueSidePanelResult191(result, clearExpandedId)
    }

    private fun ChannelRecord.groupMatches(group: String?): Boolean = g != null && g == group
    private fun ChannelRecord.parentMatches(parent: String): Boolean = pid == parent
}
