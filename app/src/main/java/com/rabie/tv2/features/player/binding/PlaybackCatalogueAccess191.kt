package com.rabie.tv2.features.player.binding

import com.rabie.tv2.domain.model.ChannelRecord

/** Playback-facing read/write surface for the currently visible Catalogue screen. */
internal interface PlaybackCatalogueAccess191 {
    val items: MutableList<ChannelRecord>
    var mode: String
    var isKidsMode: Boolean
    val epgNowCache: MutableMap<String, String>
    var sideExpandId: String?
    var loadedThisSession: Boolean
}
