package com.rabie.tv2.features.main.binding
import com.rabie.tv2.presentation.screen.MainViewBindings191

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.domain.screen.LiveWatch191
import com.rabie.tv2.features.main.ui.MainUi.*

/** Only actions required by MainUiTaskBindings191.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainUiTaskBindings191Scope191Actions {
    fun showFloatingText(): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainUiTaskBindings191Scope191(
    host: AndroidScreenHost191,
    private val provide_recoveryWatch191: () -> com.rabie.tv2.domain.screen.LiveWatch191,
    private val provide_screenViews191: () -> com.rabie.tv2.presentation.screen.MainViewBindings191,
    private val actions: MainUiTaskBindings191Scope191Actions
) : AndroidBindingContext191(host) {
    internal val recoveryWatch191: com.rabie.tv2.domain.screen.LiveWatch191 get() = provide_recoveryWatch191()
    internal val screenViews191: com.rabie.tv2.presentation.screen.MainViewBindings191 get() = provide_screenViews191()
    internal fun showFloatingText(): kotlin.Unit = actions.showFloatingText()
}
