package com.rabie.tv2.features.sources.stalker

import com.rabie.tv2.portal.*
import java.util.concurrent.Executors
import com.rabie.tv2.core.common.contracts.PortalScreenPort191
import com.rabie.tv2.core.common.contracts.PortalScreenSnapshot191
import com.rabie.tv2.features.login.*
import com.rabie.tv2.domain.account.*
import com.rabie.tv2.domain.sources.StalkerApiUrl
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

private object Ultimate187Workers {
    val executor = Executors.newFixedThreadPool(2) { job -> Thread(job, "portal187").apply { isDaemon = true } }
}

/** Port-driven playback session and destination-neutral prepared media owner.
 * MAC catalogue retrieval is the148 Volley path, not this playback runtime. */
internal class Ultimate187Host(private val port: PortalScreenPort191) {
    val sessions = PortalSessionStore()
    private val http = JvmPortalHttp(Ultimate187Workers.executor)
    private var token = ""
    private var generation = Int.MIN_VALUE
    private val recovery: PortalRecoveryGate = PortalRecoveryGate(sessions, ::renewSession) { }
    private data class Selection(val title: String, val logo: String, val kind: PortalMediaKind,
        val provider: (SessionContext) -> PortalItem, val valid: () -> Boolean,
        val local: (ResolvedMedia) -> Unit, val failed: (String) -> Unit)
    private var preparation = 0L
    private var selection: Selection? = null
    private var prepared: ResolvedMedia? = null
    private var dlnaControl = ""
    private val knownUrls = LinkedHashSet<String>()
    private val playback = PortalPlaybackRuntime(sessions,
        UltimateMediaResolver(http, { sessions.current() }, System::currentTimeMillis, { 120000L }, recovery::recover),
        PlaybackDestination.values().associateWith { destination -> PlaybackSink { media -> dispatch(destination, media) } },
        System::currentTimeMillis)

    private fun renewSession(previous: SessionContext, done: (SessionContext?) -> Unit) {
        if (port.snapshot() == null) done(null) else port.post {
            val valid = { port.snapshot()?.key == previous.lease.key && sessions.current()?.lease == previous.lease }
            if (!valid()) done(null)
            else port.renew(valid) { accepted ->
                val snapshot = port.snapshot()
                if (!accepted || !valid() || snapshot == null) done(null)
                else {
                    val next = synchronized(this) {
                        sessions.renew(previous.lease, snapshot.token)?.also { token = snapshot.token }
                    }
                    done(next)
                }
            }
        }
    }

    fun prepareLive(item: PortalItem, title: String, logo: String, valid: () -> Boolean,
                    local: (ResolvedMedia) -> Unit, failed: (String) -> Unit) {
        begin(Selection(title, logo, PortalMediaKind.LIVE, { item }, valid, local, failed), PlaybackDestination.LOCAL)
    }
    fun prepareMovie(item: PortalItem, title: String, logo: String, valid: () -> Boolean,
                     local: (ResolvedMedia) -> Unit, failed: (String) -> Unit) {
        begin(Selection(title, logo, PortalMediaKind.MOVIE, { item }, valid, local, failed), PlaybackDestination.LOCAL)
    }
    private fun begin(value: Selection, destination: PlaybackDestination) {
        val ticket = synchronized(this) {
            selection = value; prepared = null; playback.clear(); ++preparation
        }
        Ultimate187Workers.executor.execute {
            if (!active(ticket, value)) return@execute
            val item = try {
                value.provider(sessions.current() ?: error("Missing portal session"))
            } catch (_: Exception) {
                fail(ticket, value, "Reopen the catalogue to load the original playback command")
                return@execute
            }
            if (!active(ticket, value)) return@execute
            playback.prepare(item, ready = { media ->
                synchronized(this) {
                    if (!active(ticket, value)) return@prepare
                    prepared = media; knownUrls.add(media.url)
                    while (knownUrls.size > 16) knownUrls.remove(knownUrls.first())
                }
                if (!playback.handoff(destination)) fail(ticket, value, "Prepared media was superseded")
            }, failed = { error -> fail(ticket, value, error) })
        }
    }
    @Synchronized private fun active(ticket: Long, value: Selection) = preparation == ticket && selection === value && value.valid()
    private fun fail(ticket: Long, value: Selection, message: String) {
        port.post { if (active(ticket, value)) value.failed(message) }
    }
    private fun dispatch(destination: PlaybackDestination, media: ResolvedMedia) {
        val value: Selection
        val control: String
        synchronized(this) {
            if (prepared !== media) return
            value = selection ?: return
            control = dlnaControl
        }
        if (port.snapshot() == null) return
        port.post {
            val valid = synchronized(this) { prepared === media && value.valid() && sessions.current()?.lease == media.lease }
            if (valid) when (destination) {
                PlaybackDestination.LOCAL -> value.local(media)
                PlaybackDestination.CAST, PlaybackDestination.DLNA ->
                    port.deliver(destination, control, media, value.title, value.logo, value.kind)
            }
        }
    }

    /** True means this URL is owned by the new path, including stale results. It must
     * never fall back to reconstructed receiver headers/catalogue IDs. */
    fun handoffKnown(url: String, destination: PlaybackDestination, control: String = ""): Boolean {
        val value: Selection
        val media: ResolvedMedia
        synchronized(this) {
            if (url !in knownUrls) return false
            val selected = selection
            val current = prepared
            if (selected == null || current == null || current.url != url || !selected.valid()) return true
            value = selected; media = current
            if (destination == PlaybackDestination.DLNA) dlnaControl = control
        }
        if (media.lease == sessions.current()?.lease && System.currentTimeMillis() < media.expiresAt && playback.handoff(destination)) return true
        // Renew/re-resolve the original item, not the URL or a receiver-specific guess.
        begin(value, destination)
        return true
    }
    @Synchronized fun headersFor(url: String): Map<String, String>? {
        if (url !in knownUrls) return null
        val media = prepared
        return if (media != null && media.url == url && selection?.valid?.invoke() == true && media.lease == sessions.current()?.lease)
            media.headers else emptyMap()
    }

    fun sync(snapshot: PortalScreenSnapshot191) {
        synchronized(this) {
            val key = snapshot.key
            val old = sessions.current()
            val changedOwner = old?.lease?.key != key || generation != snapshot.generation
            if (changedOwner) {
                recovery.cancel(); playback.clear(); preparation++; selection = null; prepared = null
            }
            if (changedOwner || token != snapshot.token) {
                sessions.activate(PortalOptions(key,
                    com.rabie.tv2.domain.sources.StalkerApiUrl.portalRoot(key.api),
                    java.util.TimeZone.getDefault().id, true), snapshot.token)
                token = snapshot.token; generation = snapshot.generation
            }
        }
    }
    @Synchronized fun cancel() {
        recovery.cancel(); playback.clear(); preparation++; selection = null; prepared = null; sessions.invalidate()
    }
}
