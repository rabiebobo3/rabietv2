package com.rabie.tv2.domain.catalogue

import com.rabie.tv2.domain.model.ChannelRecord

/** Provider-specific side-panel group projection; preserves its legacy Kids-mode vocabulary. */
object CatalogueSidePanelGroupPolicy191 {
    fun <T : ChannelRecord> groups(
        isStalker: Boolean,
        mode: String,
        kidsMode: Boolean,
        deletedGroups: Set<String>,
        stalkerMovieCategories: () -> Collection<String>,
        stalkerSeriesCategories: () -> Collection<String>,
        movieMap: () -> MutableMap<String, MutableList<T>>,
        seriesMap: () -> MutableMap<String, MutableList<T>>,
        liveMap: () -> MutableMap<String, MutableList<T>>,
        snapshotKeys: (Map<String, MutableList<T>>) -> Collection<String>
    ): MutableList<String> {
        val groups = ArrayList<String>()
        fun append(values: Iterable<String>) {
            for (value in values) if (!deletedGroups.contains(value)) groups.add(value)
        }
        if (isStalker) {
            when (mode) {
                "movie" -> append(stalkerMovieCategories())
                "series" -> append(stalkerSeriesCategories())
                else -> append(snapshotKeys(liveMap()))
            }
        } else {
            val target = when (mode) {
                "movie" -> movieMap()
                "series" -> seriesMap()
                else -> liveMap()
            }
            append(snapshotKeys(target))
        }
        if (kidsMode) {
            val safe = ArrayList<String>()
            for (group in groups) {
                if (!CatalogueContentSafetyPolicy191.isAdultGroupName(group, includeArabicKeyword = false)) safe.add(group)
            }
            return safe
        }
        return groups
    }
}
