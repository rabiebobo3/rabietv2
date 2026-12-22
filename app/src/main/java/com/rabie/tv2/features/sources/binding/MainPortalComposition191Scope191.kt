package com.rabie.tv2.features.sources.binding
import com.rabie.tv2.core.common.ui.tasks.MainUiTasks191

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.features.cast.ui.*
import com.rabie.tv2.features.dlna.live.*
import com.rabie.tv2.features.dlna.movie.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.domain.catalogue.CatalogueRefreshState191
import com.rabie.tv2.domain.sources.StalkerSessionState191
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.portal.SessionKey

/** Narrow screen and receiver ports for the Sources-owned portal host adapter. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainPortalComposition191Scope191Actions {
    fun dlnaMovie174(ctrl: kotlin.String, source: kotlin.String, title: kotlin.String): kotlin.Unit
    fun dlnaMovie174(ctrl: kotlin.String, source: kotlin.String, title: kotlin.String, prepared187: kotlin.Boolean): kotlin.Unit
    fun dlnaSend(ctrl: kotlin.String, url: kotlin.String, title: kotlin.String): kotlin.Unit
    fun dlnaSend(ctrl: kotlin.String, url: kotlin.String, title: kotlin.String, prepared187: kotlin.Boolean): kotlin.Unit
    fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean): kotlin.Unit
    fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean, resolvedLive160: kotlin.String): kotlin.Unit
    fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean, prepared187: kotlin.Boolean): kotlin.Unit
    fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean, resolvedLive160: kotlin.String, prepared187: kotlin.Boolean): kotlin.Unit
    fun renewStalkerLive186(valid: () -> kotlin.Boolean, done: (kotlin.Boolean) -> kotlin.Unit): kotlin.Unit
    fun ultimate187Key(): com.rabie.tv2.portal.SessionKey
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainPortalComposition191Scope191(
    host: AndroidScreenHost191,
    private val provide_catalogueRefreshState191: () -> com.rabie.tv2.domain.catalogue.CatalogueRefreshState191,
    private val provide_stalkerSessionState: () -> com.rabie.tv2.domain.sources.StalkerSessionState191,
    private val provide_uiTasks191: () -> com.rabie.tv2.core.common.ui.tasks.MainUiTasks191,
    private val actions: MainPortalComposition191Scope191Actions
) : AndroidBindingContext191(host) {
    internal val catalogueRefreshState191: com.rabie.tv2.domain.catalogue.CatalogueRefreshState191 get() = provide_catalogueRefreshState191()
    internal val stalkerSessionState: com.rabie.tv2.domain.sources.StalkerSessionState191 get() = provide_stalkerSessionState()
    internal val uiTasks191: com.rabie.tv2.core.common.ui.tasks.MainUiTasks191 get() = provide_uiTasks191()
    internal fun dlnaMovie174(ctrl: kotlin.String, source: kotlin.String, title: kotlin.String): kotlin.Unit = actions.dlnaMovie174(ctrl = ctrl, source = source, title = title)
    internal fun dlnaMovie174(ctrl: kotlin.String, source: kotlin.String, title: kotlin.String, prepared187: kotlin.Boolean): kotlin.Unit = actions.dlnaMovie174(ctrl = ctrl, source = source, title = title, prepared187 = prepared187)
    internal fun dlnaSend(ctrl: kotlin.String, url: kotlin.String, title: kotlin.String): kotlin.Unit = actions.dlnaSend(ctrl = ctrl, url = url, title = title)
    internal fun dlnaSend(ctrl: kotlin.String, url: kotlin.String, title: kotlin.String, prepared187: kotlin.Boolean): kotlin.Unit = actions.dlnaSend(ctrl = ctrl, url = url, title = title, prepared187 = prepared187)
    internal fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean): kotlin.Unit = actions.playOnCast(streamUrl = streamUrl, title = title, logo = logo, isLive = isLive)
    internal fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean, resolvedLive160: kotlin.String): kotlin.Unit = actions.playOnCast(streamUrl = streamUrl, title = title, logo = logo, isLive = isLive, resolvedLive160 = resolvedLive160)
    internal fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean, prepared187: kotlin.Boolean): kotlin.Unit = actions.playOnCast(streamUrl = streamUrl, title = title, logo = logo, isLive = isLive, prepared187 = prepared187)
    internal fun playOnCast(streamUrl: kotlin.String, title: kotlin.String, logo: kotlin.String, isLive: kotlin.Boolean, resolvedLive160: kotlin.String, prepared187: kotlin.Boolean): kotlin.Unit = actions.playOnCast(streamUrl = streamUrl, title = title, logo = logo, isLive = isLive, resolvedLive160 = resolvedLive160, prepared187 = prepared187)
    internal fun renewStalkerLive186(valid: () -> kotlin.Boolean, done: (kotlin.Boolean) -> kotlin.Unit): kotlin.Unit = actions.renewStalkerLive186(valid = valid, done = done)
    internal fun ultimate187Key(): com.rabie.tv2.portal.SessionKey = actions.ultimate187Key()
}
