package com.rabie.tv2.features.catalogue.binding
import com.rabie.tv2.core.common.ui.tasks.MainUiTasks191
import com.rabie.tv2.presentation.screen.MainViewBindings191

import com.rabie.tv2.core.lifecycle.AndroidBindingContext191
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.playback.session.PlaybackResourcesAccess191
import com.rabie.tv2.features.sources.servers.SourceRequests191
import com.rabie.tv2.application.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.core.storage.ScreenPreferences191
import com.rabie.tv2.domain.catalogue.CatalogueRefreshState191
import com.rabie.tv2.domain.catalogue.CatalogueStore191
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.domain.playback.SmartPlaybackState191
import com.rabie.tv2.domain.sources.SourceRuntime191
import com.rabie.tv2.domain.sources.StalkerSessionState191
import com.rabie.tv2.domain.sources.XtreamSessionState191
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.main.util.*
import com.rabie.tv2.features.sources.m3u.*
import com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState
import com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191
import com.rabie.tv2.presentation.dialogs.ScreenNavigationDialogs191

/** Only actions required by MainRefresh.kt. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal interface MainRefreshScope191Actions {
    fun cancelSourceRequests(): kotlin.Unit
    fun catalogueSnapshot136(map: kotlin.collections.Map<kotlin.String, kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>>): kotlin.collections.Map<kotlin.String, kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>>
    fun cleanAllNames(): kotlin.Unit
    fun clearLinkCache(): kotlin.Unit
    fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>
    fun exportHomeSummary(): kotlin.Unit
    fun getServersList(): kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord>
    fun isNetworkAvailable(): kotlin.Boolean
    fun isStalkerServer(): kotlin.Boolean
    fun loadData(): kotlin.Unit
    fun loadSmartCache(): kotlin.Boolean
    fun renderGallery(pid: kotlin.String): kotlin.Unit
    fun saveServersList(list: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord>): kotlin.Unit
    fun saveSmartCache(): kotlin.Unit
    fun setMode(m: kotlin.String): kotlin.Unit
    fun showLoading(show: kotlin.Boolean): kotlin.Unit
}

/** Explicit per-binding dependencies; no Activity, composition root or whole-screen facade. */
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal class MainRefreshScope191(
    host: AndroidScreenHost191,
    internal val assignedPanelServerRepository191: com.rabie.tv2.domain.sources.AssignedPanelServerRepository191,
    private val provide_catalogueRefreshState191: () -> com.rabie.tv2.domain.catalogue.CatalogueRefreshState191,
    private val provide_catalogueScreenState: () -> com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_catalogueStore191: () -> com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord>,
    private val provide_navigationDialogs191: () -> com.rabie.tv2.presentation.dialogs.ScreenNavigationDialogs191,
    private val provide_navigationState191: () -> com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191,
    private val provide_playbackResources191: () -> com.rabie.tv2.playback.session.PlaybackResourcesAccess191,
    private val provide_screenPreferences191: () -> com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_screenViews191: () -> com.rabie.tv2.presentation.screen.MainViewBindings191,
    private val provide_smartPlayback191: () -> com.rabie.tv2.domain.playback.SmartPlaybackState191,
    private val provide_sourceRequests191: () -> com.rabie.tv2.features.sources.servers.SourceRequests191,
    private val provide_sourceRuntime191: () -> com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord>,
    private val provide_stalkerSessionState: () -> com.rabie.tv2.domain.sources.StalkerSessionState191,
    private val provide_uiTasks191: () -> com.rabie.tv2.core.common.ui.tasks.MainUiTasks191,
    private val provide_xtreamSessionState191: () -> com.rabie.tv2.domain.sources.XtreamSessionState191,
    private val actions: MainRefreshScope191Actions
) : AndroidBindingContext191(host) {
    internal val catalogueRefreshState191: com.rabie.tv2.domain.catalogue.CatalogueRefreshState191 get() = provide_catalogueRefreshState191()
    internal val catalogueScreenState: com.rabie.tv2.features.catalogue.presentation.CatalogueScreenState<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueScreenState()
    internal val catalogueStore191: com.rabie.tv2.domain.catalogue.CatalogueStore191<com.rabie.tv2.domain.model.ChannelRecord> get() = provide_catalogueStore191()
    internal val navigationDialogs191: com.rabie.tv2.presentation.dialogs.ScreenNavigationDialogs191 get() = provide_navigationDialogs191()
    internal val navigationState191: com.rabie.tv2.features.catalogue.presentation.ScreenNavigationState191 get() = provide_navigationState191()
    internal val playbackResources191: com.rabie.tv2.playback.session.PlaybackResourcesAccess191 get() = provide_playbackResources191()
    internal val screenPreferences191: com.rabie.tv2.core.storage.ScreenPreferences191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_screenPreferences191()
    internal val screenViews191: com.rabie.tv2.presentation.screen.MainViewBindings191 get() = provide_screenViews191()
    internal val smartPlayback191: com.rabie.tv2.domain.playback.SmartPlaybackState191 get() = provide_smartPlayback191()
    internal val sourceRequests191: com.rabie.tv2.features.sources.servers.SourceRequests191 get() = provide_sourceRequests191()
    internal val sourceRuntime191: com.rabie.tv2.domain.sources.SourceRuntime191<com.rabie.tv2.domain.model.ServerRecord> get() = provide_sourceRuntime191()
    internal val stalkerSessionState: com.rabie.tv2.domain.sources.StalkerSessionState191 get() = provide_stalkerSessionState()
    internal val uiTasks191: com.rabie.tv2.core.common.ui.tasks.MainUiTasks191 get() = provide_uiTasks191()
    internal val xtreamSessionState191: com.rabie.tv2.domain.sources.XtreamSessionState191 get() = provide_xtreamSessionState191()
    internal fun cancelSourceRequests(): kotlin.Unit = actions.cancelSourceRequests()
    internal fun catalogueSnapshot136(map: kotlin.collections.Map<kotlin.String, kotlin.collections.MutableList<com.rabie.tv2.domain.model.ChannelRecord>>): kotlin.collections.Map<kotlin.String, kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord>> = actions.catalogueSnapshot136(map = map)
    internal fun cleanAllNames(): kotlin.Unit = actions.cleanAllNames()
    internal fun clearLinkCache(): kotlin.Unit = actions.clearLinkCache()
    internal fun databaseSnapshot136(): kotlin.collections.List<com.rabie.tv2.domain.model.ChannelRecord> = actions.databaseSnapshot136()
    internal fun exportHomeSummary(): kotlin.Unit = actions.exportHomeSummary()
    internal fun getServersList(): kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord> = actions.getServersList()
    internal fun isNetworkAvailable(): kotlin.Boolean = actions.isNetworkAvailable()
    internal fun isStalkerServer(): kotlin.Boolean = actions.isStalkerServer()
    internal fun loadData(): kotlin.Unit = actions.loadData()
    internal fun loadSmartCache(): kotlin.Boolean = actions.loadSmartCache()
    internal fun renderGallery(pid: kotlin.String): kotlin.Unit = actions.renderGallery(pid = pid)
    internal fun saveServersList(list: kotlin.collections.MutableList<com.rabie.tv2.domain.model.ServerRecord>): kotlin.Unit = actions.saveServersList(list = list)
    internal fun saveSmartCache(): kotlin.Unit = actions.saveSmartCache()
    internal fun setMode(m: kotlin.String): kotlin.Unit = actions.setMode(m = m)
    internal fun showLoading(show: kotlin.Boolean): kotlin.Unit = actions.showLoading(show = show)
}
