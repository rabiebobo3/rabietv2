package com.rabie.tv2.features.main.binding
import com.rabie.tv2.core.common.ui.tasks.MainUiTasks191
import com.rabie.tv2.presentation.screen.MainViewBindings191

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.playback.session.PlaybackResourcesAccess191
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState
import com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191
import com.rabie.tv2.features.catalogue.screen.saveCustomOrder
import com.rabie.tv2.features.catalogue.screen.saveGroupOrder
import com.rabie.tv2.features.main.navigation.moveListFocus
import com.rabie.tv2.features.main.ui.MainUi.hideSidePanelFull
import com.rabie.tv2.features.main.ui.MainUi.showSidePanelFull
import com.rabie.tv2.features.main.ui.showSettingsMenu
import com.rabie.tv2.features.main.ui.toggleFull
import com.rabie.tv2.features.player.player.MainPlayer.seek
import com.rabie.tv2.features.player.player.MainPlayer.showOverlay
import com.rabie.tv2.features.player.player.MainPlayer.togglePlay

/** Only actions required by MainRemote191.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainRemote191Scope191Actions {
    fun hideSidePanelFull(): kotlin.Unit
    fun moveListFocus(rv: androidx.recyclerview.widget.RecyclerView, dir: kotlin.Int): kotlin.Boolean
    fun saveCustomOrder(): kotlin.Unit
    fun saveGroupOrder(groups: kotlin.collections.MutableList<kotlin.String>): kotlin.Unit
    fun seek(ms: kotlin.Long): kotlin.Unit
    fun showOverlay(): kotlin.Unit
    fun showSettingsMenu(): kotlin.Unit
    fun showSidePanelFull(): kotlin.Unit
    fun toggleFull(full: kotlin.Boolean): kotlin.Unit
    fun togglePlay(): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainRemote191Scope191(
    host: AndroidScreenHost191,
    private val provide_catalogueScreenState: () -> com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_navigationState191: () -> com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191,
    private val provide_playbackResources191: () -> com.rabie.tv2.playback.session.PlaybackResourcesAccess191,
    private val provide_screenViews191: () -> com.rabie.tv2.presentation.screen.MainViewBindings191,
    private val provide_uiTasks191: () -> com.rabie.tv2.core.common.ui.tasks.MainUiTasks191,
    private val actions: MainRemote191Scope191Actions
) : AndroidBindingContext191(host) {
    internal val catalogueScreenState: com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueScreenState()
    internal val navigationState191: com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191 get() = provide_navigationState191()
    internal val playbackResources191: com.rabie.tv2.playback.session.PlaybackResourcesAccess191 get() = provide_playbackResources191()
    internal val screenViews191: com.rabie.tv2.presentation.screen.MainViewBindings191 get() = provide_screenViews191()
    internal val uiTasks191: com.rabie.tv2.core.common.ui.tasks.MainUiTasks191 get() = provide_uiTasks191()
    internal fun hideSidePanelFull(): kotlin.Unit = actions.hideSidePanelFull()
    internal fun moveListFocus(rv: androidx.recyclerview.widget.RecyclerView, dir: kotlin.Int): kotlin.Boolean = actions.moveListFocus(rv = rv, dir = dir)
    internal fun saveCustomOrder(): kotlin.Unit = actions.saveCustomOrder()
    internal fun saveGroupOrder(groups: kotlin.collections.MutableList<kotlin.String>): kotlin.Unit = actions.saveGroupOrder(groups = groups)
    internal fun seek(ms: kotlin.Long): kotlin.Unit = actions.seek(ms = ms)
    internal fun showOverlay(): kotlin.Unit = actions.showOverlay()
    internal fun showSettingsMenu(): kotlin.Unit = actions.showSettingsMenu()
    internal fun showSidePanelFull(): kotlin.Unit = actions.showSidePanelFull()
    internal fun toggleFull(full: kotlin.Boolean): kotlin.Unit = actions.toggleFull(full = full)
    internal fun togglePlay(): kotlin.Unit = actions.togglePlay()
}
