package com.rabie.tv2.features.playback.binding
import com.rabie.tv2.features.playback.session.MainNovaSession191
import com.rabie.tv2.features.playback.session.MainRecoverySession191

import com.rabie.tv2.core.ui.AndroidBindingContext191
import com.rabie.tv2.core.ui.AndroidScreenHost191
import com.rabie.tv2.features.playback.session.MainPlaybackResources191
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.features.playback.player.MainPlayer.*
import com.rabie.tv2.features.playback.recovery.*

/** Only actions required by MainFreezeGuard191.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainFreezeGuard191Scope191Actions {
    fun primaryLive151(): kotlin.Boolean
    fun rebindN(why: kotlin.String): kotlin.Boolean
    fun reprepareCurrent(): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainFreezeGuard191Scope191(
    host: AndroidScreenHost191,
    private val provide_novaSession191: () -> com.rabie.tv2.features.playback.session.MainNovaSession191,
    private val provide_playbackResources191: () -> com.rabie.tv2.features.playback.session.MainPlaybackResources191,
    private val provide_recoverySession191: () -> com.rabie.tv2.features.playback.session.MainRecoverySession191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val actions: MainFreezeGuard191Scope191Actions
) : AndroidBindingContext191(host) {
    internal val novaSession191: com.rabie.tv2.features.playback.session.MainNovaSession191 get() = provide_novaSession191()
    internal val playbackResources191: com.rabie.tv2.features.playback.session.MainPlaybackResources191 get() = provide_playbackResources191()
    internal val recoverySession191: com.rabie.tv2.features.playback.session.MainRecoverySession191 get() = provide_recoverySession191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal fun primaryLive151(): kotlin.Boolean = actions.primaryLive151()
    internal fun rebindN(why: kotlin.String): kotlin.Boolean = actions.rebindN(why = why)
    internal fun reprepareCurrent(): kotlin.Unit = actions.reprepareCurrent()
}
