package com.rabie.tv2.domain.playback

/** Selection/start sequencing only. Media3, widgets, persistence and network are explicit effects. */
class PlaybackStartCoordinator191<C>(private val port: Port<C>) {
    interface Port<C> {
        fun resetNova()
        fun inspectOrigin(channel: C)
        fun loading()
        fun quieten()
        fun freeze()
        fun deferFailover()
        fun savePrevious()
        fun assign(channel: C)
        fun history(channel: C)
        fun floating()
        fun info(channel: C)
        fun logo(channel: C)
        fun favoriteIcons()
        fun isLive(channel: C): Boolean
        fun needsMetadata(channel: C): Boolean
        fun metadata(channel: C)
        fun epgAvailable(): Boolean
        fun epg(channel: C)
        fun savedPosition(channel: C): Long
        fun resumeBadges(position: Long, live: Boolean)
        fun hasPlayer(): Boolean
        fun alignSurface(doubleClick: Boolean)
        fun seekPolicy(live: Boolean)
        fun prepare(channel: C, position: Long)
        fun bindSurface(doubleClick: Boolean)
        fun hasCast(): Boolean
        fun cast()
        fun play()
        fun heartbeat()
        fun hud()
        fun stayFull(): Boolean
        fun fullscreen()
        fun error(error: Exception)
    }
    private fun guarded(action: () -> Unit) { try { action() } catch (error: Exception) { port.error(error) } }
    fun start(channel: C, doubleClick: Boolean, forcedPosition: Long) {
        guarded { port.resetNova() }
        guarded { port.inspectOrigin(channel) }
        guarded { port.loading() }
        guarded { port.quieten() }
        port.freeze(); port.deferFailover(); port.savePrevious(); port.assign(channel)
        port.history(channel); port.floating(); port.info(channel); port.logo(channel); port.favoriteIcons()
        // Optional movie/episode info must never prevent playback; the adapter logs its own failure.
        if (!port.isLive(channel)) try { if (port.needsMetadata(channel)) port.metadata(channel) } catch (ignored: Exception) { }
        val live = port.isLive(channel)
        if (live && port.epgAvailable()) port.epg(channel)
        val resume = if (forcedPosition > 0) forcedPosition else port.savedPosition(channel)
        port.resumeBadges(resume, live)
        guarded {
            if (port.hasPlayer()) {
                port.alignSurface(doubleClick)
                guarded { port.seekPolicy(live) }
                port.prepare(channel, if (resume > 0 && !live) resume else 0)
                guarded { port.bindSurface(doubleClick) }
                if (port.hasCast()) port.cast() else port.play()
            }
        }
        port.heartbeat()
        guarded { port.hud() }
        if (doubleClick || !live || port.stayFull()) port.fullscreen()
    }
}

/** Preserves the original near-end resume decision, without owning a dialog or player. */
object PlaybackResumePolicy191 {
    fun offer(live: Boolean, saved: Long, duration: Long): Long? {
        if (live || saved <= 10000) return null
        if (duration > 0 && saved > duration - 15000) return null
        return saved
    }
}
