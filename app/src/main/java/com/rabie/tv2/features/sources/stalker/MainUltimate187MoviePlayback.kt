package com.rabie.tv2.features.sources.stalker

import com.rabie.tv2.features.sources.binding.MainUltimate187MoviePlaybackScope191

import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import com.rabie.tv2.portal.*;
import com.rabie.tv2.application.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.playback.player.MainPlayer.*

/** Clone the existing persisted model rather than dropping metadata/favourites/resume fields.
 * The catalogue command is retained; only this playback copy receives the resolved URL. */
internal fun portalPlaybackCopy187(source: Ch, url: String): Ch {
    val gson = com.google.gson.Gson()
    return gson.fromJson(gson.toJson(source), Ch::class.java).also { it.u = url }
}

internal fun MainUltimate187MoviePlaybackScope191.playUltimateMovie187(channel: Ch, position: Int, doubleClick: Boolean) {
    val playbackTicket = playbackCommands191.beginSwitch(channel.id)
    if (deferPortalPlayback { if (playbackCommands191.isCurrent(playbackTicket)) playUltimateMovie187(channel, position, doubleClick) }) return
    val selected = sourceRequests191.generations.issuePortalPlayback()
    val source = sourceActivationLease(sourceRuntime191.activeServerId)
    val host = sourceRequests191.ultimate187Host ?: createUltimate187Host191().also { sourceRequests191.ultimate187Host = it }
    host.sync(ultimate187Snapshot191())
    val key = ultimate187Key()
    val valid = { source() && sourceRequests191.generations.isPortalPlaybackCurrent(selected) && ultimate187Key() == key }
    val command = channel.cmd.ifBlank { channel.u }
    playbackLinkCache191.linkCacheUsed = false
    showLoading(true)
    host.prepareMovie(PortalItem(channel.id, PortalMediaKind.MOVIE, command, movieId = channel.movieId.ifBlank { channel.id }),
        channel.n, channel.l, valid,
        local = { media ->
            if (valid() && playbackCommands191.isCurrent(playbackTicket)) {
                showLoading(false)
                // Keep the accepted portal selection current for receiver handoff and headers.
                playResolvedChannel(portalPlaybackCopy187(channel, media.url), position, doubleClick, selected)
            }
        }, failed = {
            if (valid() && playbackCommands191.isCurrent(playbackTicket)) {
                showLoading(false)
                android.widget.Toast.makeText(this, "تعذر حل رابط الفيلم", android.widget.Toast.LENGTH_SHORT).show()
            }
        })
}
