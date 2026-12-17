package com.rabie.tv2.features.playback.binding

import com.rabie.tv2.core.ui.AndroidBindingContext191
import com.rabie.tv2.core.ui.AndroidScreenHost191
import com.rabie.tv2.features.playback.session.MainPlaybackResources191
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.domain.sources.StalkerSessionState191

/** Only actions required by Media3PreparationAdapter191.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface Media3PreparationAdapter191Scope191Actions {
    fun isStalkerServer(): kotlin.Boolean
    fun stalkerApi9(): kotlin.String
    fun stalkerApi9(base: kotlin.String?): kotlin.String
    fun ultimate187Headers(url: kotlin.String): kotlin.collections.Map<kotlin.String, kotlin.String>?
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class Media3PreparationAdapter191Scope191(
    host: AndroidScreenHost191,
    private val provide_playbackResources191: () -> com.rabie.tv2.features.playback.session.MainPlaybackResources191,
    private val provide_stalkerSessionState: () -> com.rabie.tv2.domain.sources.StalkerSessionState191,
    private val actions: Media3PreparationAdapter191Scope191Actions
) : AndroidBindingContext191(host) {
    internal val playbackResources191: com.rabie.tv2.features.playback.session.MainPlaybackResources191 get() = provide_playbackResources191()
    internal val stalkerSessionState: com.rabie.tv2.domain.sources.StalkerSessionState191 get() = provide_stalkerSessionState()
    internal fun isStalkerServer(): kotlin.Boolean = actions.isStalkerServer()
    internal fun stalkerApi9(): kotlin.String = actions.stalkerApi9()
    internal fun stalkerApi9(base: kotlin.String?): kotlin.String = actions.stalkerApi9(base = base)
    internal fun ultimate187Headers(url: kotlin.String): kotlin.collections.Map<kotlin.String, kotlin.String>? = actions.ultimate187Headers(url = url)
}
