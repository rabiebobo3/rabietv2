package com.rabie.tv2.domain.catalogue

/** Protocol-specific next step after a catalogue folder has been opened. */
sealed class CatalogueFolderPlaybackAction191 {
    object None : CatalogueFolderPlaybackAction191()
    data class XtreamSeriesInfo(val seriesId: String, val parentId: String) : CatalogueFolderPlaybackAction191()
    data class StalkerEpisodes(val seriesId: String, val seasonId: String) : CatalogueFolderPlaybackAction191()
    data class StalkerSeriesTree(val seriesId: String) : CatalogueFolderPlaybackAction191()
}

/** Selects the legacy folder-fetch route without depending on Android, UI, or protocol adapters. */
object CatalogueFolderPlaybackPolicy191 {
    fun decide(
        serverType: String?,
        xtreamType: String,
        stalkerType: String,
        stalkerSessionReady: Boolean,
        seriesId: String,
        channelId: String,
        parentId: String?,
        streamType: String?,
        streamId: String?
    ): CatalogueFolderPlaybackAction191 {
        if (seriesId.isEmpty()) return CatalogueFolderPlaybackAction191.None
        return when (serverType) {
            xtreamType -> CatalogueFolderPlaybackAction191.XtreamSeriesInfo(
                seriesId = seriesId,
                parentId = if (streamType == "season") parentId ?: channelId else channelId
            )
            stalkerType -> {
                if (!stalkerSessionReady) return CatalogueFolderPlaybackAction191.None
                if (streamType == "season") {
                    CatalogueFolderPlaybackAction191.StalkerEpisodes(
                        seriesId = seriesId,
                        seasonId = if (!streamId.isNullOrEmpty()) streamId else channelId
                    )
                } else {
                    CatalogueFolderPlaybackAction191.StalkerSeriesTree(seriesId)
                }
            }
            else -> CatalogueFolderPlaybackAction191.None
        }
    }
}
