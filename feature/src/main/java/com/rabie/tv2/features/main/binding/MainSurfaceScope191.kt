package com.rabie.tv2.features.main.binding
import com.rabie.tv2.presentation.screen.MainViewBindings191

import com.rabie.tv2.core.common.ui.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.domain.playback.SurfaceCoordinator191
import com.rabie.tv2.features.player.player.MainPlayer.*

/** Only actions required by MainSurface.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainSurfaceScope191Actions {
    fun aspectMode(): kotlin.Int
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainSurfaceScope191(
    host: AndroidScreenHost191,
    private val provide_screenViews191: () -> com.rabie.tv2.presentation.screen.MainViewBindings191,
    private val provide_surfaceCoordinator191: () -> com.rabie.tv2.domain.playback.SurfaceCoordinator191<androidx.media3.exoplayer.ExoPlayer>,
    private val actions: MainSurfaceScope191Actions
) : AndroidBindingContext191(host) {
    internal val screenViews191: com.rabie.tv2.presentation.screen.MainViewBindings191 get() = provide_screenViews191()
    internal val surfaceCoordinator191: com.rabie.tv2.domain.playback.SurfaceCoordinator191<androidx.media3.exoplayer.ExoPlayer> get() = provide_surfaceCoordinator191()
    internal fun aspectMode(): kotlin.Int = actions.aspectMode()
}
