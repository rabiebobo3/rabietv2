package com.rabie.tv2.features.cast.binding
import com.rabie.tv2.core.common.ui.tasks.MainUiTasks191
import com.rabie.tv2.playback.session.NovaSessionAccess191
import com.rabie.tv2.playback.session.RecoverySessionAccess191

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.features.cast.ui.CastSessionOwner191
import com.rabie.tv2.playback.session.PlaybackResourcesAccess191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.domain.sources.StalkerSessionState191
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

/** Only actions required by MainCast.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainCastScope191Actions {
    fun addDebug(msg: kotlin.String): kotlin.Unit
    fun freezeStop9(): kotlin.Unit
    fun isStalkerServer(): kotlin.Boolean
    fun novaStopGuard9(): kotlin.Unit
    fun stopHeartbeat(): kotlin.Unit
    fun ultimate187Headers(url: kotlin.String): kotlin.collections.Map<kotlin.String, kotlin.String>?
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainCastScope191(
    host: AndroidScreenHost191,
    private val provide_castOwner191: () -> com.rabie.tv2.features.cast.ui.CastSessionOwner191,
    private val provide_novaSession191: () -> com.rabie.tv2.playback.session.NovaSessionAccess191,
    private val provide_playbackResources191: () -> com.rabie.tv2.playback.session.PlaybackResourcesAccess191,
    private val provide_recoverySession191: () -> com.rabie.tv2.playback.session.RecoverySessionAccess191,
    private val provide_sourceRequests191: () -> com.rabie.tv2.features.sources.servers.SourceRequests191,
    private val provide_stalkerSessionState: () -> com.rabie.tv2.domain.sources.StalkerSessionState191,
    private val provide_uiTasks191: () -> com.rabie.tv2.core.common.ui.tasks.MainUiTasks191,
    private val actions: MainCastScope191Actions
) : AndroidBindingContext191(host) {
    internal val castOwner191: com.rabie.tv2.features.cast.ui.CastSessionOwner191 get() = provide_castOwner191()
    internal val novaSession191: com.rabie.tv2.playback.session.NovaSessionAccess191 get() = provide_novaSession191()
    internal val playbackResources191: com.rabie.tv2.playback.session.PlaybackResourcesAccess191 get() = provide_playbackResources191()
    internal val recoverySession191: com.rabie.tv2.playback.session.RecoverySessionAccess191 get() = provide_recoverySession191()
    internal val sourceRequests191: com.rabie.tv2.features.sources.servers.SourceRequests191 get() = provide_sourceRequests191()
    internal val stalkerSessionState: com.rabie.tv2.domain.sources.StalkerSessionState191 get() = provide_stalkerSessionState()
    internal val uiTasks191: com.rabie.tv2.core.common.ui.tasks.MainUiTasks191 get() = provide_uiTasks191()
    internal fun addDebug(msg: kotlin.String): kotlin.Unit = actions.addDebug(msg = msg)
    internal fun freezeStop9(): kotlin.Unit = actions.freezeStop9()
    internal fun isStalkerServer(): kotlin.Boolean = actions.isStalkerServer()
    internal fun novaStopGuard9(): kotlin.Unit = actions.novaStopGuard9()
    internal fun stopHeartbeat(): kotlin.Unit = actions.stopHeartbeat()
    internal fun ultimate187Headers(url: kotlin.String): kotlin.collections.Map<kotlin.String, kotlin.String>? = actions.ultimate187Headers(url = url)
}
