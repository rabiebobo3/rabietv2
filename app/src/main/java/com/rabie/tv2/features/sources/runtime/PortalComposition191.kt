package com.rabie.tv2.features.sources.runtime

import com.rabie.tv2.features.sources.binding.MainPortalComposition191Scope191

import com.rabie.tv2.portal.*
import java.lang.ref.WeakReference
import com.rabie.tv2.features.sources.stalker.PortalScreenPort191
import com.rabie.tv2.features.sources.stalker.PortalScreenSnapshot191
import com.rabie.tv2.features.cast.ui.*
import com.rabie.tv2.features.dlna.live.*
import com.rabie.tv2.features.dlna.movie.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.features.sources.stalker.Ultimate187Host

internal fun MainPortalComposition191Scope191.ultimate187Snapshot191() = PortalScreenSnapshot191(
    ultimate187Key(), stalkerSessionState.token, catalogueRefreshState191.generation)

/** The sole portal-to-Android/receiver binding; session code only sees the narrow port. */
internal fun MainPortalComposition191Scope191.createUltimate187Host191(): Ultimate187Host {
    val owner = WeakReference(this)
    return Ultimate187Host(object : PortalScreenPort191 {
        override fun snapshot(): PortalScreenSnapshot191? = owner.get()?.let {
            if (it.isFinishing || it.isDestroyed) null else it.ultimate187Snapshot191()
        }
        override fun post(action: () -> Unit) { owner.get()?.uiTasks191?.handler?.post { action() } }
        override fun renew(valid: () -> Boolean, done: (Boolean) -> Unit) {
            val screen = owner.get()
            if (screen == null || screen.isFinishing || screen.isDestroyed) done(false)
            else screen.renewStalkerLive186(valid, done)
        }
        override fun deliver(destination: PlaybackDestination, control: String, media: ResolvedMedia,
                             title: String, logo: String, kind: PortalMediaKind) {
            val screen = owner.get() ?: return
            when (destination) {
                PlaybackDestination.LOCAL -> error("Local delivery is owned by the selection callback")
                PlaybackDestination.CAST -> screen.playOnCast(media.url, title, logo, kind == PortalMediaKind.LIVE,
                    if (kind == PortalMediaKind.LIVE) media.url else "", prepared187 = true)
                PlaybackDestination.DLNA -> if (kind == PortalMediaKind.LIVE)
                    screen.dlnaSend(control, media.url, title, prepared187 = true)
                else screen.dlnaMovie174(control, media.url, title, prepared187 = true)
            }
        }
    }, PortalMediaResolverFactory191 { sessions, recovery, worker ->
        UltimateMediaResolver(
            JvmPortalHttp(worker),
            { sessions.current() },
            System::currentTimeMillis,
            { 120000L },
            recovery::recover
        )
    })
}
