package com.rabie.tv2.features.cast.binding
import com.rabie.tv2.core.ui.tasks.MainUiTasks191
import com.rabie.tv2.core.playback.NovaSessionAccess191
import com.rabie.tv2.core.playback.RecoverySessionAccess191

import com.rabie.tv2.core.ui.AndroidBindingContext191
import com.rabie.tv2.core.ui.AndroidScreenHost191
import com.rabie.tv2.features.cast.ui.CastSessionOwner191
import com.rabie.tv2.core.playback.PlaybackResourcesAccess191
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.domain.sources.StalkerSessionState191
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.playback.player.*
import com.rabie.tv2.features.playback.recovery.*

/** Only actions required by MainCast.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainCastScope191Actions {
    fun addDebug(msg: kotlin.String): kotlin.Unit
    fun handoffKnownCast(url: kotlin.String): kotlin.Boolean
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
    private val provide_novaSession191: () -> com.rabie.tv2.core.playback.NovaSessionAccess191,
    private val provide_playbackResources191: () -> com.rabie.tv2.core.playback.PlaybackResourcesAccess191,
    private val provide_recoverySession191: () -> com.rabie.tv2.core.playback.RecoverySessionAccess191,
    private val provide_castGenerations191: () -> com.rabie.tv2.domain.sources.RequestGenerations191,
    private val provide_stalkerSessionState: () -> com.rabie.tv2.domain.sources.StalkerSessionState191,
    private val provide_uiTasks191: () -> com.rabie.tv2.core.ui.tasks.MainUiTasks191,
    private val actions: MainCastScope191Actions
) : AndroidBindingContext191(host) {
    internal val castOwner191: com.rabie.tv2.features.cast.ui.CastSessionOwner191 get() = provide_castOwner191()
    internal val novaSession191: com.rabie.tv2.core.playback.NovaSessionAccess191 get() = provide_novaSession191()
    internal val playbackResources191: com.rabie.tv2.core.playback.PlaybackResourcesAccess191 get() = provide_playbackResources191()
    internal val recoverySession191: com.rabie.tv2.core.playback.RecoverySessionAccess191 get() = provide_recoverySession191()
    internal val castGenerations191: com.rabie.tv2.domain.sources.RequestGenerations191 get() = provide_castGenerations191()
    internal val stalkerSessionState: com.rabie.tv2.domain.sources.StalkerSessionState191 get() = provide_stalkerSessionState()
    internal val uiTasks191: com.rabie.tv2.core.ui.tasks.MainUiTasks191 get() = provide_uiTasks191()
    internal fun addDebug(msg: kotlin.String): kotlin.Unit = actions.addDebug(msg = msg)
    internal fun handoffKnownCast(url: kotlin.String): kotlin.Boolean = actions.handoffKnownCast(url = url)
    internal fun freezeStop9(): kotlin.Unit = actions.freezeStop9()
    internal fun isStalkerServer(): kotlin.Boolean = actions.isStalkerServer()
    internal fun novaStopGuard9(): kotlin.Unit = actions.novaStopGuard9()
    internal fun stopHeartbeat(): kotlin.Unit = actions.stopHeartbeat()
    internal fun ultimate187Headers(url: kotlin.String): kotlin.collections.Map<kotlin.String, kotlin.String>? = actions.ultimate187Headers(url = url)
}
