package com.rabie.tv2.features.main.runtime
import com.rabie.tv2.core.common.ui.tasks.MainUiTasks191

import com.rabie.tv2.features.main.binding.MainUiTaskBindings191Scope191
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.features.main.ui.MainUi.*

internal fun MainUiTaskBindings191Scope191.createUiTasks191() = MainUiTasks191(
    hideFloating = {
        if (screenViews191.ready_floatingText) screenViews191.floatingText.animate()
            .alpha(0f).scaleX(0.8f).scaleY(0.8f).setDuration(600)
            .withEndAction { screenViews191.floatingText.visibility = android.view.View.GONE }.start()
    },
    showFloating = { showFloatingText() },
    hideZap = {
        try { screenViews191.zapCard116?.visibility = android.view.View.GONE }
        catch (error: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(error) }
    },
    hideOverlay = { if (screenViews191.ready_overlay) screenViews191.overlay.visibility = android.view.View.GONE },
    watchPlayback = { recoveryWatch191.tick() }
)
